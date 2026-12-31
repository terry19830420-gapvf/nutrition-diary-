package com.example

import com.example.data.ConfidenceLevel
import com.example.data.DishInputHelper
import com.example.data.GeminiVisionService
import com.example.data.MealAnalysisDraft
import com.example.data.MealFoodItem
import com.example.data.NutrientCategory
import com.example.data.NutrientMetric
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.data.NutritionJsonCodec
import com.example.data.UserProfile
import com.example.data.buildMealByNamePrompt
import com.example.data.buildMenuPhotoPrompt
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TypoInputHandlingTest {

    private data class TypoCase(
        val rawInput: String,
        val expectedNormalized: String,
        val correctedZhTitle: String,
        val correctedOriginalName: String,
        val expectCorrectionNote: Boolean = true,
        val expectedConfidence: ConfidenceLevel = ConfidenceLevel.MEDIUM,
        val weightG: Double = 250.0,
        val kcal: Double = 450.0,
        val proteinG: Double = 16.0,
        val carbsG: Double = 52.0,
        val fatG: Double = 18.0
    )

    private val typoCases = listOf(
        TypoCase("但阪燒", "但阪燒", "大阪燒", "お好み焼き", kcal = 480.0, weightG = 320.0, proteinG = 18.0, carbsG = 50.0, fatG = 22.0),
        TypoCase("滷肉和", "滷肉和", "滷肉飯", "滷肉飯", kcal = 510.0, weightG = 280.0, proteinG = 15.0, carbsG = 62.0, fatG = 21.0),
        TypoCase("takoyyakki ", "takoyyakki", "章魚燒", "たこ焼き", kcal = 410.0, weightG = 200.0, proteinG = 11.0, carbsG = 46.0, fatG = 20.0),
        TypoCase("  banh  mi   cha ca  ", "banh mi cha ca", "越式魚餅法國麵包", "Bánh mì chả cá", expectCorrectionNote = false, expectedConfidence = ConfidenceLevel.HIGH, kcal = 490.0, weightG = 230.0, proteinG = 22.0, carbsG = 56.0, fatG = 19.0),
        TypoCase("牛肉何粉", "牛肉何粉", "越南牛肉河粉", "Phở bò", kcal = 460.0, weightG = 580.0, proteinG = 28.0, carbsG = 58.0, fatG = 12.0),
        TypoCase("鹹蘇肌", "鹹蘇肌", "鹽酥雞", "鹽酥雞", kcal = 520.0, weightG = 180.0, proteinG = 26.0, carbsG = 24.0, fatG = 35.0),
        TypoCase("拉面 ", "拉面", "豚骨拉麵", "豚骨ラーメン", kcal = 650.0, weightG = 560.0, proteinG = 28.0, carbsG = 68.0, fatG = 28.0),
        TypoCase("水校", "水校", "高麗菜豬肉水餃", "水餃", kcal = 480.0, weightG = 240.0, proteinG = 18.0, carbsG = 54.0, fatG = 20.0),
        TypoCase("漢保", "漢保", "牛肉起司漢堡", "Cheeseburger", kcal = 540.0, weightG = 210.0, proteinG = 27.0, carbsG = 44.0, fatG = 28.0),
        TypoCase("珍耐", "珍耐", "珍珠奶茶", "珍珠奶茶", kcal = 460.0, weightG = 650.0, proteinG = 4.0, carbsG = 74.0, fatG = 16.0),
        TypoCase("泡財鍋", "泡財鍋", "韓式泡菜鍋", "김치찌개", kcal = 430.0, weightG = 520.0, proteinG = 25.0, carbsG = 22.0, fatG = 26.0),
        TypoCase("  tomyum  goong  ", "tomyum goong", "泰式酸辣蝦湯", "ต้มยำกุ้ง", kcal = 220.0, weightG = 380.0, proteinG = 18.0, carbsG = 14.0, fatG = 10.0),
        TypoCase("pho bo tai ", "pho bo tai", "半生熟牛肉河粉", "Phở bò tái", expectCorrectionNote = false, expectedConfidence = ConfidenceLevel.HIGH, kcal = 450.0, weightG = 600.0, proteinG = 29.0, carbsG = 54.0, fatG = 12.0),
        TypoCase("kimchii jjigae", "kimchii jjigae", "韓式泡菜鍋", "김치찌개", kcal = 420.0, weightG = 500.0, proteinG = 24.0, carbsG = 20.0, fatG = 26.0),
        TypoCase("okonomiyakki", "okonomiyakki", "大阪燒", "お好み焼き", kcal = 490.0, weightG = 320.0, proteinG = 18.0, carbsG = 52.0, fatG = 23.0),
        TypoCase("　但阪燒　", "但阪燒", "大阪燒", "お好み焼き", kcal = 480.0, weightG = 320.0, proteinG = 18.0, carbsG = 50.0, fatG = 22.0),
        TypoCase("\u200B滷肉和\uFEFF", "滷肉和", "滷肉飯", "滷肉飯", kcal = 510.0, weightG = 280.0, proteinG = 15.0, carbsG = 62.0, fatG = 21.0),
        TypoCase("takoyyakki\t \n", "takoyyakki", "章魚燒", "たこ焼き", kcal = 410.0, weightG = 200.0, proteinG = 11.0, carbsG = 46.0, fatG = 20.0)
    )

    @Test
    fun `normalization collapses messy whitespace, full-width spaces, and zero-width chars`() {
        typoCases.forEach { tc ->
            assertEquals(
                "Normalization mismatch for '${tc.rawInput}'",
                tc.expectedNormalized,
                DishInputHelper.normalizeDishInput(tc.rawInput)
            )
            assertTrue(
                "Valid typo dish '${tc.rawInput}' should be accepted for AI estimation",
                DishInputHelper.isMeaningfulDishInput(tc.rawInput)
            )
        }
    }

    @Test
    fun `blank and punctuation-only inputs are rejected while gibberish reaches AI honestly`() {
        val rejected = listOf("", "   ", "　", "\t\n", "!!!", "???", "...", "—", "\u200B\uFEFF", "！？。")
        rejected.forEach { bad ->
            assertFalse("Expected '$bad' to be rejected", DishInputHelper.isMeaningfulDishInput(bad))
        }

        val gibberish = listOf("asdfghjk", "12345")
        gibberish.forEach { raw ->
            assertTrue(
                "Expected '$raw' to pass through so AI can return low-confidence feedback",
                DishInputHelper.isMeaningfulDishInput(raw)
            )
        }
    }

    @Test
    fun `prompt includes normalized input, typo tolerance rules, gibberish honesty, and user profile`() {
        val profile = UserProfile(
            restrictions = listOf("花生", "蝦"),
            preferences = listOf("高蛋白")
        )

        val prompt1 = buildMealByNamePrompt("  banh  mi   cha ca  ", profile)
        assertTrue(prompt1.contains("「banh mi cha ca」"))
        assertFalse(prompt1.contains("  banh  mi"))
        assertTrue(prompt1.contains("但阪燒"))
        assertTrue(prompt1.contains("滷肉和"))
        assertTrue(prompt1.contains("takoyyakki"))
        assertTrue(prompt1.contains("信心度") && prompt1.contains("「低」"))
        assertTrue(prompt1.contains("花生、蝦"))
        assertTrue(prompt1.contains("高蛋白"))

        val prompt2 = buildMealByNamePrompt("takoyyakki\t ", profile)
        assertTrue(prompt2.contains("「takoyyakki」"))
        assertFalse(prompt2.contains("takoyyakki\t"))
    }

    @Test
    fun `resolveAnalyzedDishDraft preserves AI corrected titles and annotates typos transparently`() {
        typoCases.forEach { tc ->
            val rawDraft = MealAnalysisDraft(
                title = tc.correctedZhTitle,
                items = listOf(
                    MealFoodItem(
                        name = tc.correctedZhTitle,
                        portion = "1 份",
                        weightG = tc.weightG,
                        nutrients = Nutrients(
                            caloriesKcal = tc.kcal,
                            proteinG = tc.proteinG,
                            carbsG = tc.carbsG,
                            fatG = tc.fatG
                        ),
                        baseWeightG = tc.weightG,
                        baseNutrients = Nutrients(
                            caloriesKcal = tc.kcal,
                            proteinG = tc.proteinG,
                            carbsG = tc.carbsG,
                            fatG = tc.fatG
                        )
                    )
                ),
                confidence = tc.expectedConfidence,
                notes = "",
                restrictionAlerts = emptyList(),
                originalName = tc.correctedOriginalName
            )

            val resolvedZh = DishInputHelper.resolveAnalyzedDishDraft(tc.rawInput, rawDraft, isEnglish = false)
            assertEquals("Title must NOT be overwritten with raw typo '${tc.rawInput}'", tc.correctedZhTitle, resolvedZh.title)

            if (tc.expectCorrectionNote) {
                assertTrue(
                    "Expected ZH note to mention original input '${tc.expectedNormalized}', got: ${resolvedZh.notes}",
                    resolvedZh.notes.contains(tc.expectedNormalized)
                )
                assertTrue(
                    "Expected ZH note to mention corrected title '${tc.correctedZhTitle}', got: ${resolvedZh.notes}",
                    resolvedZh.notes.contains(tc.correctedZhTitle)
                )
                // Re-running should not duplicate the note
                val resolvedTwice = DishInputHelper.resolveAnalyzedDishDraft(tc.rawInput, resolvedZh, isEnglish = false)
                assertEquals("Note must not duplicate on re-resolution", resolvedZh.notes, resolvedTwice.notes)
            } else {
                assertTrue(
                    "Exact or accent-only match '${tc.expectedNormalized}' vs '${tc.correctedOriginalName}' should not emit false typo note, got: ${resolvedZh.notes}",
                    resolvedZh.notes.isBlank()
                )
            }

            // English mode wording
            val resolvedEn = DishInputHelper.resolveAnalyzedDishDraft(tc.rawInput, rawDraft, isEnglish = true)
            assertEquals(tc.correctedZhTitle, resolvedEn.title)
            if (tc.expectCorrectionNote) {
                assertTrue(resolvedEn.notes.contains("Interpreted \"${tc.expectedNormalized}\" as \"${tc.correctedZhTitle}\""))
            }
        }
    }

    @Test
    fun `exact match does not add correction note and gibberish keeps low confidence`() {
        val exactDraft = MealAnalysisDraft(
            title = "越南牛肉河粉",
            items = emptyList(),
            confidence = ConfidenceLevel.HIGH,
            notes = "湯頭鈉含量較高",
            restrictionAlerts = emptyList(),
            originalName = "越南牛肉河粉"
        )
        val resolvedExact = DishInputHelper.resolveAnalyzedDishDraft("越南牛肉河粉", exactDraft, isEnglish = false)
        assertEquals("越南牛肉河粉", resolvedExact.title)
        assertEquals("湯頭鈉含量較高", resolvedExact.notes)

        // Low-confidence gibberish stays honest
        listOf("asdfghjk", "12345").forEach { raw ->
            val gibberishDraft = MealAnalysisDraft(
                title = raw,
                items = emptyList(),
                confidence = ConfidenceLevel.LOW,
                notes = "無法辨識為已知食物，請重新輸入。",
                restrictionAlerts = emptyList()
            )
            val resolved = DishInputHelper.resolveAnalyzedDishDraft(raw, gibberishDraft, isEnglish = false)
            assertEquals(raw, resolved.title)
            assertEquals(ConfidenceLevel.LOW, resolved.confidence)
            assertEquals("無法辨識為已知食物，請重新輸入。", resolved.notes)
        }
    }

    @Test
    fun `parsed simulated AI JSON for typo inputs stays physically valid across slider scaling`() {
        val service = GeminiVisionService()
        val keyCases = typoCases
            .distinctBy { it.expectedNormalized }
            .filter { it.expectedNormalized in listOf("但阪燒", "滷肉和", "takoyyakki", "banh mi cha ca") }
        assertEquals(4, keyCases.size)

        keyCases.forEach { tc ->
            val json = JSONObject().apply {
                put("mealTitle", tc.correctedZhTitle)
                put("originalName", tc.correctedOriginalName)
                put("detectedLanguage", "自動偵測")
                put("confidence", tc.expectedConfidence.label)
                put("notes", "估算參考值")
                put("restrictionAlerts", JSONArray())
                put("items", JSONArray().apply {
                    put(JSONObject().apply {
                        put("name", tc.correctedZhTitle)
                        put("portion", "1 份")
                        put("estimatedWeightG", tc.weightG)
                        put("nutrients", NutritionJsonCodec.nutrientsToJson(
                            Nutrients(
                                caloriesKcal = tc.kcal,
                                proteinG = tc.proteinG,
                                carbsG = tc.carbsG,
                                fatG = tc.fatG
                            )
                        ))
                    })
                })
            }.toString()

            val parsed = service.parseMealDraftJson(json, thumbnailPath = null, fallbackTitle = tc.expectedNormalized)
            val resolved = DishInputHelper.resolveAnalyzedDishDraft(tc.rawInput, parsed, isEnglish = false)

            assertEquals(tc.correctedZhTitle, resolved.title)
            val (sanitized, wasInvalid) = NutritionCalculator.sanitizeDraftWeights(resolved)
            assertFalse("${tc.expectedNormalized} should not be flagged invalid", wasInvalid)

            val baseWeight = NutritionCalculator.sumItemBaseWeights(sanitized.items)
            assertEquals(tc.weightG, baseWeight, 0.01)

            listOf(0.5, 1.5).forEach { m ->
                val scaled = NutritionCalculator.scaleDraftToTotalWeight(sanitized, baseWeight * m)
                assertEquals(tc.kcal * m, NutritionCalculator.sumItems(scaled.items).caloriesKcal, 0.5)
                assertEquals(tc.weightG * m, NutritionCalculator.sumItemWeights(scaled.items), 0.1)
            }
        }
    }

    @Test
    fun `parseMealDraftJson falls back to normalized input when mealTitle is blank`() {
        val service = GeminiVisionService()
        val blankTitleJson = JSONObject().apply {
            put("mealTitle", "")
            put("confidence", "低")
            put("notes", "無法辨識為已知料理")
            put("items", JSONArray())
        }.toString()

        val parsed = service.parseMealDraftJson(blankTitleJson, thumbnailPath = null, fallbackTitle = "asdfghjk")
        assertEquals("asdfghjk", parsed.title)
        assertEquals(ConfidenceLevel.LOW, parsed.confidence)
    }

    @Test
    fun `menu photo prompt includes typo tolerance, printed originalName rule, and honesty guardrail`() {
        val profile = UserProfile(restrictions = listOf("海鮮"), preferences = listOf("低鈉"))
        val gaps = listOf(NutrientMetric("iron", "鐵", NutrientCategory.MINERAL, 3.0, 18.0, "mg"))

        val prompt = buildMenuPhotoPrompt("  不要香菜  ", profile, remainingKcal = 620, gapMetrics = gaps)
        assertTrue(prompt.contains("originalName"))
        assertTrue(prompt.contains("translatedName"))
        assertTrue(prompt.contains("但阪燒"))
        assertTrue(prompt.contains("滷肉和"))
        assertTrue(prompt.contains("takoyyakki"))
        assertTrue(prompt.contains("beaf noodle"))
        assertTrue(prompt.contains("信心度標為「中」"))
        assertTrue(prompt.contains("`confidence` 設為「低」"))
        assertTrue(prompt.contains("海鮮"))
        assertTrue(prompt.contains("低鈉"))
        assertTrue(prompt.contains("620 kcal"))
        assertTrue(prompt.contains("鐵"))
        assertTrue(prompt.contains("不要香菜") && !prompt.contains("  不要香菜  "))
    }

    @Test
    fun `parseMenuResultJson preserves printed typo originalName, inferred translatedName, confidence, and weight floor`() {
        val service = GeminiVisionService()
        val rawMenuJson = JSONObject().apply {
            put("detectedLanguagesSummary", "繁體中文與英文混合菜單")
            put("dishes", JSONArray().apply {
                put(JSONObject().apply {
                    put("detectedLanguage", "繁體中文")
                    put("originalName", "  但阪燒  ")
                    put("translatedName", "大阪燒")
                    put("description", "菜單疑印錯字，依原文「但阪燒」推測為大阪燒（高麗菜煎餅配醬料與柴魚）")
                    put("estimatedWeightG", 10.0) // intentionally too low to verify physical clamp
                    put("estimatedCaloriesMin", 460)
                    put("estimatedCaloriesMax", 540)
                    put("estimatedNutrients", NutritionJsonCodec.nutrientsToJson(
                        Nutrients(caloriesKcal = 500.0, proteinG = 18.0, carbsG = 52.0, fatG = 24.0)
                    ))
                    put("highlights", JSONArray().put("含蛋白質"))
                    put("allergenOrRestrictionAlert", "常見柴魚與美乃滋，海鮮禁忌請確認")
                    put("confidence", "中")
                    put("recommendedRank", 2)
                    put("recommendationReason", "符合剩餘熱量")
                })
                put(JSONObject().apply {
                    put("detectedLanguage", "英文")
                    put("originalName", "beaf  noodle")
                    put("translatedName", "牛肉麵")
                    put("description", "菜單疑拼寫錯誤（beaf→beef），推測為牛肉麵")
                    put("estimatedWeightG", 550.0)
                    put("estimatedCaloriesMin", 520)
                    put("estimatedCaloriesMax", 620)
                    put("estimatedNutrients", NutritionJsonCodec.nutrientsToJson(
                        Nutrients(caloriesKcal = 570.0, proteinG = 32.0, carbsG = 62.0, fatG = 20.0)
                    ))
                    put("highlights", JSONArray().put("高蛋白"))
                    put("allergenOrRestrictionAlert", "")
                    put("confidence", "中")
                    put("recommendedRank", 1)
                    put("recommendationReason", "補足蛋白質")
                })
                put(JSONObject().apply {
                    put("detectedLanguage", "日文")
                    put("originalName", "糊？焼")
                    put("translatedName", "")
                    put("description", "字跡反光模糊且無法確認是否為錯字，請直接詢問店員")
                    put("estimatedWeightG", 0.0)
                    put("estimatedCaloriesMin", 0)
                    put("estimatedCaloriesMax", 0)
                    put("estimatedNutrients", NutritionJsonCodec.nutrientsToJson(Nutrients()))
                    put("highlights", JSONArray())
                    put("allergenOrRestrictionAlert", "")
                    put("confidence", "低")
                    put("recommendedRank", 0)
                    put("recommendationReason", "")
                })
            })
        }.toString()

        val result = service.parseMenuResultJson(rawMenuJson, photoPath = null)
        assertEquals(3, result.dishes.size)

        // Recommended rank 1 comes first
        val first = result.dishes[0]
        assertEquals("beaf noodle", first.originalName)
        assertEquals("牛肉麵", first.translatedName)
        assertEquals(ConfidenceLevel.MEDIUM, first.confidence)
        assertEquals(1, first.recommendedRank)

        // Printed typo preserved & impossibly low weight clamped >= macro sum (18+52+24 = 94g)
        val second = result.dishes[1]
        assertEquals("但阪燒", second.originalName)
        assertEquals("大阪燒", second.translatedName)
        assertEquals(ConfidenceLevel.MEDIUM, second.confidence)
        assertTrue("Expected clamped weight >= 94g, got ${second.estimatedWeightG}", second.estimatedWeightG >= 94.0)
        assertTrue(second.description.contains("但阪燒"))

        // Blurry/ambiguous item stays low confidence and falls back to originalName when translatedName is blank
        val third = result.dishes[2]
        assertEquals("糊？焼", third.originalName)
        assertEquals("糊？焼", third.translatedName)
        assertEquals(ConfidenceLevel.LOW, third.confidence)
        assertEquals(null, third.recommendedRank)
    }
}
