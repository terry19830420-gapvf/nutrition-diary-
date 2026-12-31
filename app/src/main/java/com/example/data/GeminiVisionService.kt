package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiVisionService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests",
    "deadline exceeded", "internal error", "bad gateway", "connection reset",
    "socket", "timeout", "eof", "something unexpected happened"
)

class GeminiVisionService {

    private val nutrientsSchema: Schema = Schema.obj(
        properties = mapOf(
            "caloriesKcal" to Schema.double("熱量 kcal"),
            "proteinG" to Schema.double("蛋白質 g"),
            "carbsG" to Schema.double("碳水化合物 g"),
            "fatG" to Schema.double("脂肪 g"),
            "vitaminAMcg" to Schema.double("維生素 A mcg"),
            "vitaminB12Mcg" to Schema.double("維生素 B12 mcg"),
            "folateMcg" to Schema.double("葉酸 mcg"),
            "vitaminCMg" to Schema.double("維生素 C mg"),
            "vitaminDMcg" to Schema.double("維生素 D mcg"),
            "vitaminEMg" to Schema.double("維生素 E mg"),
            "vitaminKMcg" to Schema.double("維生素 K mcg"),
            "calciumMg" to Schema.double("鈣 mg"),
            "ironMg" to Schema.double("鐵 mg"),
            "magnesiumMg" to Schema.double("鎂 mg"),
            "potassiumMg" to Schema.double("鉀 mg"),
            "sodiumMg" to Schema.double("鈉 mg"),
            "zincMg" to Schema.double("鋅 mg"),
            "iodineMcg" to Schema.double("碘 mcg（海帶/海鮮/蛋奶較高）"),
            "copperMg" to Schema.double("銅 mg（堅果/內臟/全穀/海鮮）"),
            "arsenicMcg" to Schema.double("無機砷參考估計值 mcg（白飯/海鮮可能含有微量，多數餐點接近 0–5）"),
            "omega3G" to Schema.double("Omega-3 g"),
            "omega6G" to Schema.double("Omega-6 g"),
            "omega9G" to Schema.double("Omega-9 g")
        )
    )

    private val mealSchema: Schema = Schema.obj(
        properties = mapOf(
            "mealTitle" to Schema.string("繁體中文餐點總稱"),
            "detectedLanguage" to Schema.string("偵測到的文字語言（無文字可填「無文字」）"),
            "originalName" to Schema.string("餐點原文名稱（若有）"),
            "confidence" to Schema.enumeration(listOf("高", "中", "低"), "辨識信心度"),
            "notes" to Schema.string("辨識備註：說明醬料、烹調用油、湯頭或隱藏熱量估計依據"),
            "restrictionAlerts" to Schema.array(
                Schema.string("命中的飲食禁忌或潛在過敏原警示"),
                description = "命中用戶飲食禁忌的警示清單"
            ),
            "items" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string("繁體中文食物項目名稱"),
                        "portion" to Schema.string("預估份量（如 1 碗、半盤、1 片）"),
                        "estimatedWeightG" to Schema.double("預估可食重量（公克 g，必須大於 0；熟食依實際熟重估算）"),
                        "nutrients" to nutrientsSchema
                    )
                ),
                description = "辨識出的個別食物項目、預估重量（g）與估算營養素"
            )
        )
    )

    private val menuSchema: Schema = Schema.obj(
        properties = mapOf(
            "detectedLanguagesSummary" to Schema.string("偵測到的菜單主要語言說明（繁體中文）"),
            "dishes" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "detectedLanguage" to Schema.string("該道菜的原文語言"),
                        "originalName" to Schema.string("菜單上實際印製的原文菜名（若印有錯字請照實保留原文，方便對照點餐）"),
                        "translatedName" to Schema.string("繁體中文譯名（若原文疑有錯字／拼寫錯誤，請填寫推測的正確菜名；無法判斷則保留原意）"),
                        "description" to Schema.string("簡短食材與料理方式說明（若原文疑有錯字，請註記「菜單疑印錯字，依原文『...』推測」；模糊字請誠實註記）"),
                        "estimatedWeightG" to Schema.double("預估整份餐點可食重量（公克 g，必須大於 0）"),
                        "estimatedCaloriesMin" to Schema.integer("預估熱量下限 kcal"),
                        "estimatedCaloriesMax" to Schema.integer("預估熱量上限 kcal"),
                        "estimatedNutrients" to nutrientsSchema,
                        "highlights" to Schema.array(Schema.string("營養亮點，例如高蛋白、含 Omega-3")),
                        "allergenOrRestrictionAlert" to Schema.string("命中飲食禁忌或傳統做法常見隱形過敏原／醬料提醒與向店員確認建議；若無可填空字串"),
                        "confidence" to Schema.enumeration(listOf("高", "中", "低"), "辨識信心度（模糊、手寫糊字或無法確定的錯字須標低；明顯錯字已合理推測標中）"),
                        "recommendedRank" to Schema.integer("推薦順位 1..3（非推薦填 0）"),
                        "recommendationReason" to Schema.string("推薦理由（結合今日剩餘熱量與營養缺口；非推薦填空字串）")
                    )
                ),
                description = "辨識出的菜單菜色列表"
            )
        )
    )

    private val weightEstimateSchema: Schema = Schema.obj(
        properties = mapOf(
            "weightsG" to Schema.array(
                Schema.double("對應順序食材的預估可食重量（公克 g，必須大於 0，熟重）"),
                description = "與輸入食材清單順序一一對應的重量陣列"
            )
        )
    )

    private val weightSystemInstruction = content {
        text(
            "你是一位熟悉台灣與各國餐點份量的營養師助手。" +
                "請根據餐點總稱、每個食材項目名稱、份量描述與熱量，估算每個食材的實際可食重量（公克 g，熟重，必須大於 0）。" +
                "回傳的 weightsG 陣列長度必須與輸入食材數完全一致且順序對應。"
        )
    }

    private fun weightConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = weightEstimateSchema
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryWeightModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = weightConfig(ThinkingLevel.LOW),
            systemInstruction = weightSystemInstruction
        )
    }

    private val fallbackWeightModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = weightConfig(ThinkingLevel.MINIMAL),
            systemInstruction = weightSystemInstruction
        )
    }

    private val mealSystemInstruction = content {
        text(
            "你是一位專業的台灣註冊營養師風格飲食分析助手，必須全部使用「繁體中文」回覆。" +
                "請根據用戶提供的餐點照片或主餐名稱與文字補充，務實估算每樣食物的重量（estimatedWeightG，單位公克 g，必須大於 0，熟食以實際熟重估算）與對應營養素（熱量、巨量、維生素 A/B12/葉酸/C/D/E/K、礦物質鈣鐵鎂鉀鈉鋅碘銅與無機砷參考估計值、Omega-3/6/9）。" +
                "重要物理約束：每樣食物的 estimatedWeightG 必須大於等於其蛋白質＋碳水化合物＋脂肪的克數總和（含水分與膳食纖維，熟食重量通常更大）。" +
                "請確保各食物項目的營養數值與其 estimatedWeightG 一致，方便用戶之後直接調整克數並等比例重算。" +
                "切記主動提醒醬料、勾芡、烹調用油、湯頭等隱藏熱量與鈉含量。" +
                "若照片出現用戶設定的飲食禁忌或常見過敏原，務必填入 restrictionAlerts 醒目警示。" +
                "所有數值均為合理估算參考值，若畫面模糊或難辨識請將 confidence 設為「低」並在 notes 說明。"
        )
    }

    private val menuSystemInstruction = content {
        text(
            "你是一位精通多國料理與營養分析的外食翻譯助手。請自動偵測菜單照片中的任何語言文字（如越南文、英文、日文、韓文、泰文、法文、阿拉伯文、中文等），" +
                "不需用戶指定語言，所有介面說明一律使用「繁體中文」。" +
                "請照實保留菜單上實際印製的原文菜名 originalName（即使印有錯字也請保留，方便用戶對照現場點餐），並在 translatedName 提供準確或推測更正後的繁體中文菜名與簡短食材說明。" +
                "菜單品名錯字容錯：外食或手寫菜單常出現錯別字、同音字、形近字、漏字、機翻或外語拼寫錯誤（如中文「但阪燒」→「大阪燒」、「滷肉和」→「滷肉飯」、英文/羅馬拼音「beaf noodle」→「牛肉麵」、「takoyyakki」→「章魚燒」、省略重音的越南文「banh mi cha ca」→「越式魚餅法國麵包」）。遇到明顯錯字時請合理推測正確料理填入 translatedName，在 description 簡短註記原文疑有錯字並說明推測依據，且將 confidence 標為「中」。" +
                "若字跡模糊、反光遮擋或錯字過於歧義難以判斷，不可硬猜，必須將 confidence 設為「低」並在 description 誠實說明，避免虛構菜色或營養。" +
                "特別注意各國傳統做法中的隱形過敏原與醬料（如越式魚露/花生、泰式蝦醬、日式味噌/味霖/柴魚、西式奶油/起司/堅果、韓式辣醬），命中用戶禁忌時在 allergenOrRestrictionAlert 提供具體向店員確認的建議。" +
                "每道菜請同時估算整份餐點的可食重量 estimatedWeightG（公克 g，必須大於 0），並確保 estimatedNutrients 與該重量相符。" +
                "最後根據用戶的「今日剩餘熱量」與「尚未達標營養缺口」，從菜單中選出最適合的 1 至 3 道菜，分別標記 recommendedRank 為 1、2、3 並撰寫簡明推薦理由。"
        )
    }

    private fun mealConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = mealSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun menuConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = menuSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryMealModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = mealConfig(ThinkingLevel.LOW),
            systemInstruction = mealSystemInstruction
        )
    }

    private val fallbackMealModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = mealConfig(ThinkingLevel.MINIMAL),
            systemInstruction = mealSystemInstruction
        )
    }

    private val primaryMenuModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = menuConfig(ThinkingLevel.LOW),
            systemInstruction = menuSystemInstruction
        )
    }

    private val fallbackMenuModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = menuConfig(ThinkingLevel.MINIMAL),
            systemInstruction = menuSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is java.io.IOException) return true
        val msg = e.message.orEmpty().lowercase()
        val causeMsg = e.cause?.message.orEmpty().lowercase()
        val combined = "$msg $causeMsg"
        if ("app check" in combined || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(combined)) {
            return false
        }
        if (e is ServerException) {
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(combined) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in combined }
        }
        // Firebase AI Logic wraps some stream/network/5xx errors in UnknownException("Something unexpected happened.")
        val className = e.javaClass.simpleName
        if (className == "UnknownException" || className == "ResponseStoppedException" || className == "SerializationException") {
            return true
        }
        return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(combined) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { it in combined }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Primary model error (${e.javaClass.simpleName}): ${e.message}", e)
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Falling back to $FALLBACK_MODEL after transient error")
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeMealPhoto(
        bitmap: Bitmap,
        userNote: String,
        profile: UserProfile,
        thumbnailPath: String?
    ): MealAnalysisDraft {
        val restrictionsText = if (profile.restrictions.isEmpty()) "無特別禁忌" else profile.restrictions.joinToString("、")
        val prefsText = if (profile.preferences.isEmpty()) "無特別偏好" else profile.preferences.joinToString("、")
        val noteText = userNote.trim().ifBlank { "無額外文字補充" }

        val prompt = content {
            image(bitmap)
            text(
                "請分析這張餐點照片的營養成分。\n" +
                    "用戶飲食禁忌：$restrictionsText\n" +
                    "用戶飲食偏好：$prefsText\n" +
                    "用戶補充說明：$noteText\n" +
                    "請務必估算每樣食材的實際可食重量 estimatedWeightG（公克 g，大於 0），並依該重量計算對應營養素。\n" +
                    "請依 JSON Schema 嚴格回傳估計值，所有數字請填非負數。"
            )
        }

        val rawJson = runWithFallback(primaryMealModel, fallbackMealModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI 回傳空白內容，請重試或改用手動記錄。")
        }

        return parseMealDraftJson(rawJson, thumbnailPath)
    }

    suspend fun analyzeMealByName(
        dishName: String,
        profile: UserProfile
    ): MealAnalysisDraft {
        val normalizedDish = DishInputHelper.normalizeDishInput(dishName)
        require(DishInputHelper.isMeaningfulDishInput(normalizedDish)) { "請輸入有效的餐點名稱" }

        val prompt = content {
            text(buildMealByNamePrompt(normalizedDish, profile))
        }

        val rawJson = runWithFallback(primaryMealModel, fallbackMealModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI 回傳空白內容，請重試或先只存名稱。")
        }

        return parseMealDraftJson(rawJson, thumbnailPath = null, fallbackTitle = normalizedDish)
    }

    suspend fun estimateItemWeights(
        mealTitle: String,
        items: List<MealFoodItem>
    ): List<Double> {
        if (items.isEmpty()) return emptyList()
        val listText = items.mapIndexed { idx, item ->
            val n = item.baseNutrients ?: item.nutrients
            val minW = NutritionCalculator.physicalMinWeightG(n).toInt()
            "${idx + 1}. ${item.name}（份量：${item.portion}，熱量：${n.caloriesKcal.toInt()} kcal，蛋白 ${n.proteinG.toInt()}g／碳水 ${n.carbsG.toInt()}g／脂肪 ${n.fatG.toInt()}g，最低物理重量約 ${minW}g）"
        }.joinToString("\n")

        val prompt = content {
            text(
                "餐點名稱：$mealTitle\n" +
                    "請依順序估算下列 ${items.size} 項食材的合理可食重量（公克 g，熟食為熟重，含湯汁與水分）：\n" +
                    listText + "\n" +
                    "重要：每項重量必須 ≥ 其蛋白＋碳水＋脂肪克數總和，且符合實際餐飲份量。\n" +
                    "請嚴格回傳 JSON，weightsG 陣列必須恰好有 ${items.size} 個大於 0 的數字。"
            )
        }

        val rawJson = runWithFallback(primaryWeightModel, fallbackWeightModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI 未回傳重量估算結果，請重試。")
        }

        val arr = JSONObject(rawJson).optJSONArray("weightsG")
            ?: throw IllegalStateException("重量格式解析失敗，請重試。")

        return items.indices.map { i ->
            val n = items[i].baseNutrients ?: items[i].nutrients
            val minW = NutritionCalculator.physicalMinWeightG(n)
            val v = arr.optDouble(i, Double.NaN)
            val rawW = if (!v.isNaN() && v > 0.0) v else maxOf(minW, 100.0)
            maxOf(rawW, minW)
        }
    }

    internal fun parseMealDraftJson(
        rawJson: String,
        thumbnailPath: String?,
        fallbackTitle: String = "辨識餐點"
    ): MealAnalysisDraft {
        val json = JSONObject(rawJson)
        val itemsArr = json.optJSONArray("items")
        val items = mutableListOf<MealFoodItem>()
        val gramRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*(?:g|G|公克|克)")
        if (itemsArr != null) {
            for (i in 0 until itemsArr.length()) {
                val obj = itemsArr.getJSONObject(i)
                val portion = obj.optString("portion", "1 份")
                val rawWeight = obj.optDouble("estimatedWeightG", Double.NaN)
                val fallbackFromPortion = gramRegex.find(portion)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
                val nutrients = NutritionJsonCodec.nutrientsFromJson(obj.optJSONObject("nutrients"))
                val minPhysicalW = NutritionCalculator.physicalMinWeightG(nutrients)
                val rawParsedW = when {
                    !rawWeight.isNaN() && rawWeight > 0.0 -> rawWeight
                    fallbackFromPortion != null && fallbackFromPortion > 0.0 -> fallbackFromPortion
                    else -> maxOf(minPhysicalW, 100.0)
                }
                val weightG = maxOf(rawParsedW, minPhysicalW)
                items.add(
                    MealFoodItem(
                        name = obj.optString("name", "未命名食材"),
                        portion = portion,
                        weightG = weightG,
                        nutrients = nutrients,
                        baseWeightG = weightG,
                        baseNutrients = nutrients
                    )
                )
            }
        }
        val alerts = json.optJSONArray("restrictionAlerts")?.let { arr ->
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
        }.orEmpty()

        val resolvedFallback = fallbackTitle.ifBlank { "辨識餐點" }
        return MealAnalysisDraft(
            title = json.optString("mealTitle", resolvedFallback).ifBlank { resolvedFallback },
            items = items,
            confidence = ConfidenceLevel.fromRaw(json.optString("confidence")),
            notes = json.optString("notes", ""),
            restrictionAlerts = alerts,
            thumbnailPath = thumbnailPath,
            detectedLanguage = json.optString("detectedLanguage", ""),
            originalName = json.optString("originalName", "")
        )
    }

    suspend fun analyzeMenuPhoto(
        bitmap: Bitmap,
        userNote: String,
        profile: UserProfile,
        remainingKcal: Int,
        gapMetrics: List<NutrientMetric>,
        photoPath: String?
    ): MenuAnalysisResult {
        val prompt = content {
            image(bitmap)
            text(buildMenuPhotoPrompt(userNote, profile, remainingKcal, gapMetrics))
        }

        val rawJson = runWithFallback(primaryMenuModel, fallbackMenuModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI 回傳空白內容，請確認菜單照片清晰後重試。")
        }

        return parseMenuResultJson(rawJson, photoPath)
    }

    internal fun parseMenuResultJson(
        rawJson: String,
        photoPath: String?
    ): MenuAnalysisResult {
        val json = JSONObject(rawJson)
        val dishesArr = json.optJSONArray("dishes")
        val dishes = mutableListOf<MenuDishSuggestion>()
        if (dishesArr != null) {
            for (i in 0 until dishesArr.length()) {
                val obj = dishesArr.getJSONObject(i)
                val rank = obj.optInt("recommendedRank", 0)
                val highlights = obj.optJSONArray("highlights")?.let { arr ->
                    (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
                }.orEmpty()
                val estN = NutritionJsonCodec.nutrientsFromJson(obj.optJSONObject("estimatedNutrients"))
                val minCal = obj.optInt("estimatedCaloriesMin", estN.caloriesKcal.toInt())
                val maxCal = obj.optInt("estimatedCaloriesMax", minCal).coerceAtLeast(minCal)
                val rawWeight = obj.optDouble("estimatedWeightG", Double.NaN)
                val resolvedN = if (estN.caloriesKcal <= 0.0 && maxCal > 0) {
                    estN.copy(caloriesKcal = ((minCal + maxCal) / 2.0))
                } else estN
                val minPhysicalW = NutritionCalculator.physicalMinWeightG(resolvedN)
                val estWeightG = if (!rawWeight.isNaN() && rawWeight > 0.0) maxOf(rawWeight, minPhysicalW) else minPhysicalW
                // Preserve printed original wording (including typos) while normalizing whitespace/zero-width chars
                val originalName = DishInputHelper.normalizeDishInput(obj.optString("originalName", ""))
                val translatedName = DishInputHelper.normalizeDishInput(obj.optString("translatedName", ""))
                    .ifBlank { originalName.ifBlank { "未命名菜色" } }
                dishes.add(
                    MenuDishSuggestion(
                        detectedLanguage = obj.optString("detectedLanguage", "自動偵測"),
                        originalName = originalName,
                        translatedName = translatedName,
                        description = obj.optString("description", "").trim(),
                        estimatedWeightG = estWeightG,
                        estimatedCaloriesMin = minCal,
                        estimatedCaloriesMax = maxCal,
                        estimatedNutrients = resolvedN,
                        highlights = highlights,
                        allergenOrRestrictionAlert = obj.optString("allergenOrRestrictionAlert", "").trim(),
                        confidence = ConfidenceLevel.fromRaw(obj.optString("confidence")),
                        recommendedRank = rank.takeIf { it in 1..3 },
                        recommendationReason = obj.optString("recommendationReason", "").trim()
                    )
                )
            }
        }

        val sorted = dishes.sortedWith(
            compareBy<MenuDishSuggestion> { it.recommendedRank ?: 99 }
                .thenBy { it.estimatedCaloriesMin }
        )

        return MenuAnalysisResult(
            detectedLanguagesSummary = json.optString("detectedLanguagesSummary", "已完成語言偵測"),
            dishes = sorted,
            photoPath = photoPath
        )
    }
}

internal fun buildMealByNamePrompt(dishName: String, profile: UserProfile): String {
    val normalized = DishInputHelper.normalizeDishInput(dishName)
    val restrictionsText = if (profile.restrictions.isEmpty()) "無特別禁忌" else profile.restrictions.joinToString("、")
    val prefsText = if (profile.preferences.isEmpty()) "無特別偏好" else profile.preferences.joinToString("、")

    return "用戶輸入了一道主餐名稱（可能為中文、越南文、英文、日文、韓文、泰文、無重音拼音，且可能包含錯別字、同音字、形近字、漏字、重複字母或多餘空白）：「$normalized」。\n" +
        "容錯與更正規則：\n" +
        "1. 若輸入明顯是某道料理但有錯字、同音字、形近字或拼音誤拼（例如：「但阪燒」→「大阪燒」、「滷肉和」→「滷肉飯」、「牛肉何粉」→「越南牛肉河粉」、「鹹蘇肌」→「鹽酥雞」、「takoyyakki」→「章魚燒（たこ焼き）」、「banh mi cha ca」→「越式魚餅法國麵包（Bánh mì chả cá）」），請自動推斷最合理的真實料理，`mealTitle` 填寫更正後的繁體中文名稱，`originalName` 填寫正確的原文菜名，並在 `notes` 簡短註記原輸入已推測為哪道菜；信心度可視確定程度標為「高」或「中」。\n" +
        "2. 若輸入完全無法辨識為任何食物或料理（例如無意義亂碼 `asdfghjk` 或純數字 `12345`），請勿硬猜或虛構餐點營養數值：將 `confidence` 設為「低」，`mealTitle` 保留原輸入「$normalized」，`items` 留空，並在 `notes` 誠實說明無法辨識、請用戶重新輸入。\n" +
        "3. 若可辨識，請將組成食材精簡歸納為 3 至 6 項主要項目（避免列出過多零碎配料），並估算每項可食重量 estimatedWeightG（公克 g，大於 0，熟重且 ≥ 蛋白＋碳水＋脂肪）與完整營養成分（熱量、巨量、維生素 A/B12/葉酸/C/D/E/K、礦物質鈣鐵鎂鉀鈉鋅碘銅、無機砷估算值、Omega-3/6/9）。\n" +
        "用戶飲食禁忌：$restrictionsText\n" +
        "用戶飲食偏好：$prefsText\n" +
        "請依 JSON Schema 嚴格回傳估計值，所有數字請填非負數。"
}

internal fun buildMenuPhotoPrompt(
    userNote: String,
    profile: UserProfile,
    remainingKcal: Int,
    gapMetrics: List<NutrientMetric>
): String {
    val restrictionsText = if (profile.restrictions.isEmpty()) "無特別禁忌" else profile.restrictions.joinToString("、")
    val prefsText = if (profile.preferences.isEmpty()) "無特別偏好" else profile.preferences.joinToString("、")
    val gapsText = if (gapMetrics.isEmpty()) {
        "今日微量營養素尚無明顯缺口"
    } else {
        gapMetrics.joinToString("、") { "${it.label}（目前達標 ${it.percent}%）" }
    }
    val noteText = DishInputHelper.normalizeDishInput(userNote).ifBlank { "無額外文字補充" }

    return "請自動偵測這張菜單照片中的語言並分析各道可見菜色（最多列出最清晰的 10 道菜）。\n" +
        "菜單錯字與拼寫容錯規則：\n" +
        "1. 菜單若印有錯別字、同音字、形近字、漏字、手寫誤寫、機翻或外語拼錯（如「但阪燒」→「大阪燒」、「滷肉和」→「滷肉飯」、「takoyyakki」→「章魚燒」、「beaf noodle」→「牛肉麵」、「banh mi cha ca」→「越式魚餅法國麵包」），`originalName` 請照實保留菜單印製的原文以利對照點餐，`translatedName` 填寫推測的正確繁體中文菜名，並在 `description` 簡短註記疑似印錯字與推測依據，信心度標為「中」。\n" +
        "2. 若字跡模糊、反光遮擋或難以確認是否為錯字，請勿硬猜或虛構菜色，將 `confidence` 設為「低」並在 `description` 誠實說明。\n" +
        "用戶飲食禁忌：$restrictionsText\n" +
        "用戶飲食偏好：$prefsText\n" +
        "用戶今日剩餘熱量：$remainingKcal kcal\n" +
        "用戶今日最缺營養素：$gapsText\n" +
        "用戶補充說明：$noteText\n" +
        "請依 JSON Schema 嚴格回傳繁體中文分析，並推薦 1–3 道最適合此用戶的菜色（recommendedRank = 1, 2, 3）。"
}
