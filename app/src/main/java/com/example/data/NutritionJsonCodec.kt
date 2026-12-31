package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object NutritionJsonCodec {

    fun nutrientsToJson(n: Nutrients): JSONObject = JSONObject().apply {
        put("caloriesKcal", n.caloriesKcal)
        put("proteinG", n.proteinG)
        put("carbsG", n.carbsG)
        put("fatG", n.fatG)
        put("vitaminAMcg", n.vitaminAMcg)
        put("vitaminB12Mcg", n.vitaminB12Mcg)
        put("folateMcg", n.folateMcg)
        put("vitaminCMg", n.vitaminCMg)
        put("vitaminDMcg", n.vitaminDMcg)
        put("vitaminEMg", n.vitaminEMg)
        put("vitaminKMcg", n.vitaminKMcg)
        put("calciumMg", n.calciumMg)
        put("ironMg", n.ironMg)
        put("magnesiumMg", n.magnesiumMg)
        put("potassiumMg", n.potassiumMg)
        put("sodiumMg", n.sodiumMg)
        put("zincMg", n.zincMg)
        put("iodineMcg", n.iodineMcg)
        put("copperMg", n.copperMg)
        put("arsenicMcg", n.arsenicMcg)
        put("omega3G", n.omega3G)
        put("omega6G", n.omega6G)
        put("omega9G", n.omega9G)
    }

    fun nutrientsFromJson(json: JSONObject?): Nutrients {
        if (json == null) return Nutrients()
        return Nutrients(
            caloriesKcal = json.optDouble("caloriesKcal", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            proteinG = json.optDouble("proteinG", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            carbsG = json.optDouble("carbsG", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            fatG = json.optDouble("fatG", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            vitaminAMcg = json.optDouble("vitaminAMcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            vitaminB12Mcg = json.optDouble("vitaminB12Mcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            folateMcg = json.optDouble("folateMcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            vitaminCMg = json.optDouble("vitaminCMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            vitaminDMcg = json.optDouble("vitaminDMcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            vitaminEMg = json.optDouble("vitaminEMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            vitaminKMcg = json.optDouble("vitaminKMcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            calciumMg = json.optDouble("calciumMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            ironMg = json.optDouble("ironMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            magnesiumMg = json.optDouble("magnesiumMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            potassiumMg = json.optDouble("potassiumMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            sodiumMg = json.optDouble("sodiumMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            zincMg = json.optDouble("zincMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            iodineMcg = json.optDouble("iodineMcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            copperMg = json.optDouble("copperMg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            arsenicMcg = json.optDouble("arsenicMcg", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            omega3G = json.optDouble("omega3G", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            omega6G = json.optDouble("omega6G", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            omega9G = json.optDouble("omega9G", 0.0).takeIf { !it.isNaN() } ?: 0.0
        )
    }

    fun stringListToJson(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    fun stringListFromJson(raw: String): List<String> =
        runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
        }.getOrDefault(emptyList())

    fun itemsToJson(items: List<MealFoodItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("originalName", item.originalName)
                    put("portion", item.portion)
                    put("weightG", item.weightG)
                    put("baseWeightG", item.baseWeightG)
                    put("nutrients", nutrientsToJson(item.nutrients))
                    if (item.baseNutrients != null) {
                        put("baseNutrients", nutrientsToJson(item.baseNutrients))
                    }
                }
            )
        }
        return arr.toString()
    }

    private val gramRegex = Regex("(\\d+(?:\\.\\d+)?)\\s*(?:g|G|公克|克)")

    fun itemsFromJson(raw: String): List<MealFoodItem> =
        runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val portion = obj.optString("portion", "1 份")
                val rawW = obj.optDouble("weightG", 0.0).takeIf { !it.isNaN() && it >= 0.0 } ?: 0.0
                val fallbackFromPortion = gramRegex.find(portion)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
                val w = when {
                    rawW > 0.0 -> rawW
                    fallbackFromPortion != null && fallbackFromPortion > 0.0 -> fallbackFromPortion
                    else -> 0.0
                }
                val rawBw = obj.optDouble("baseWeightG", w).takeIf { !it.isNaN() && it >= 0.0 } ?: w
                val bw = if (rawBw > 0.0) rawBw else w
                val n = nutrientsFromJson(obj.optJSONObject("nutrients"))
                val bn = obj.optJSONObject("baseNutrients")?.let { nutrientsFromJson(it) }
                val minW = NutritionCalculator.physicalMinWeightG(n)
                val validW = if (minW > 1.0 && w < minW * 0.95) 0.0 else w
                val validBw = if (validW <= 0.0) 0.0 else bw
                MealFoodItem(
                    id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    name = obj.optString("name", "未命名食材"),
                    originalName = obj.optString("originalName", ""),
                    portion = portion,
                    weightG = validW,
                    nutrients = n,
                    baseWeightG = validBw,
                    baseNutrients = bn ?: n
                )
            }
        }.getOrDefault(emptyList())

    fun exportBackupJson(
        profile: UserProfile?,
        meals: List<MealEntry>,
        snapshots: Map<String, Nutrients>,
        templates: List<MealTemplate>,
        hints: List<BilingualDishHint>
    ): String {
        val root = JSONObject()
        root.put("app", "NutriTrack")
        root.put("schemaVersion", 1)
        root.put("exportedAt", System.currentTimeMillis())

        if (profile != null) {
            root.put("profile", JSONObject().apply {
                put("gender", profile.gender.name)
                put("age", profile.age)
                put("heightCm", profile.heightCm)
                put("weightKg", profile.weightKg)
                put("activityLevel", profile.activityLevel.name)
                put("goal", profile.goal.name)
                put("restrictions", JSONArray(profile.restrictions))
                put("preferences", JSONArray(profile.preferences))
                put("updatedAt", profile.updatedAt)
            })
        }

        val mealsArr = JSONArray()
        meals.forEach { m ->
            mealsArr.put(JSONObject().apply {
                put("id", m.id)
                put("dateKey", m.dateKey)
                put("mealType", m.mealType.name)
                put("title", m.title)
                put("originalName", m.originalName)
                put("detectedLanguage", m.detectedLanguage)
                put("items", JSONArray(itemsToJson(m.items)))
                put("totalNutrients", nutrientsToJson(m.totalNutrients))
                put("confidence", m.confidence.name)
                put("notes", m.notes)
                put("restrictionAlerts", JSONArray(m.restrictionAlerts))
                put("appliedAdjustments", JSONArray(m.appliedAdjustments))
                put("createdAt", m.createdAt)
            })
        }
        root.put("meals", mealsArr)

        val snapObj = JSONObject()
        snapshots.forEach { (dateKey, n) -> snapObj.put(dateKey, nutrientsToJson(n)) }
        root.put("targetSnapshots", snapObj)

        val tmplArr = JSONArray()
        templates.forEach { t ->
            tmplArr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("mealType", t.mealType.name)
                put("originalName", t.originalName)
                put("items", JSONArray(itemsToJson(t.items)))
                put("totalNutrients", nutrientsToJson(t.totalNutrients))
                put("notes", t.notes)
                put("createdAt", t.createdAt)
            })
        }
        root.put("templates", tmplArr)

        val hintsArr = JSONArray()
        hints.filter { !it.isBuiltIn }.forEach { h ->
            hintsArr.put(JSONObject().apply {
                put("id", h.id)
                put("cuisine", h.cuisine)
                put("language", h.language)
                put("originalName", h.originalName)
                put("translatedName", h.translatedName)
                put("note", h.note)
            })
        }
        root.put("customDishHints", hintsArr)

        return root.toString(2)
    }

    data class BackupPayload(
        val profile: UserProfile?,
        val meals: List<MealEntry>,
        val snapshots: Map<String, Nutrients>,
        val templates: List<MealTemplate>,
        val customHints: List<BilingualDishHint>
    )

    fun importBackupJson(rawJson: String): BackupPayload {
        val root = JSONObject(rawJson)
        val profileObj = root.optJSONObject("profile")
        val profile = profileObj?.let { p ->
            UserProfile(
                gender = runCatching { Gender.valueOf(p.optString("gender")) }.getOrDefault(Gender.FEMALE),
                age = p.optInt("age", 30).coerceIn(10, 110),
                heightCm = p.optDouble("heightCm", 165.0).coerceIn(100.0, 230.0),
                weightKg = p.optDouble("weightKg", 60.0).coerceIn(25.0, 250.0),
                activityLevel = runCatching { ActivityLevel.valueOf(p.optString("activityLevel")) }.getOrDefault(ActivityLevel.LIGHT),
                goal = runCatching { DietGoal.valueOf(p.optString("goal")) }.getOrDefault(DietGoal.MAINTAIN),
                restrictions = p.optJSONArray("restrictions")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty(),
                preferences = p.optJSONArray("preferences")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty(),
                updatedAt = p.optLong("updatedAt", System.currentTimeMillis())
            )
        }

        val meals = mutableListOf<MealEntry>()
        val mealsArr = root.optJSONArray("meals") ?: JSONArray()
        for (i in 0 until mealsArr.length()) {
            val m = mealsArr.getJSONObject(i)
            meals.add(
                MealEntry(
                    id = m.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    dateKey = m.optString("dateKey", NutritionCalculator.todayKey()),
                    mealType = runCatching { MealType.valueOf(m.optString("mealType")) }.getOrDefault(MealType.LUNCH),
                    title = m.optString("title", "餐點"),
                    originalName = m.optString("originalName", ""),
                    detectedLanguage = m.optString("detectedLanguage", ""),
                    items = itemsFromJson(m.optJSONArray("items")?.toString() ?: "[]"),
                    totalNutrients = nutrientsFromJson(m.optJSONObject("totalNutrients")),
                    confidence = runCatching { ConfidenceLevel.valueOf(m.optString("confidence")) }.getOrDefault(ConfidenceLevel.MEDIUM),
                    notes = m.optString("notes", ""),
                    restrictionAlerts = m.optJSONArray("restrictionAlerts")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty(),
                    appliedAdjustments = m.optJSONArray("appliedAdjustments")?.let { a -> (0 until a.length()).map { a.optString(it) } }.orEmpty(),
                    createdAt = m.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val snapshots = mutableMapOf<String, Nutrients>()
        val snapObj = root.optJSONObject("targetSnapshots")
        snapObj?.keys()?.forEach { key ->
            snapshots[key] = nutrientsFromJson(snapObj.optJSONObject(key))
        }

        val templates = mutableListOf<MealTemplate>()
        val tmplArr = root.optJSONArray("templates") ?: JSONArray()
        for (i in 0 until tmplArr.length()) {
            val t = tmplArr.getJSONObject(i)
            templates.add(
                MealTemplate(
                    id = t.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    title = t.optString("title", "常用餐點"),
                    mealType = runCatching { MealType.valueOf(t.optString("mealType")) }.getOrDefault(MealType.LUNCH),
                    originalName = t.optString("originalName", ""),
                    items = itemsFromJson(t.optJSONArray("items")?.toString() ?: "[]"),
                    totalNutrients = nutrientsFromJson(t.optJSONObject("totalNutrients")),
                    notes = t.optString("notes", ""),
                    createdAt = t.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val hints = mutableListOf<BilingualDishHint>()
        val hintsArr = root.optJSONArray("customDishHints") ?: JSONArray()
        for (i in 0 until hintsArr.length()) {
            val h = hintsArr.getJSONObject(i)
            hints.add(
                BilingualDishHint(
                    id = h.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                    cuisine = h.optString("cuisine", "外食紀錄"),
                    language = h.optString("language", "自動偵測"),
                    originalName = h.optString("originalName", ""),
                    translatedName = h.optString("translatedName", ""),
                    note = h.optString("note", ""),
                    isBuiltIn = false
                )
            )
        }

        return BackupPayload(profile, meals, snapshots, templates, hints)
    }
}
