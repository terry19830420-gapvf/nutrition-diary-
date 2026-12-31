package com.example.data

import java.util.UUID

enum class Gender(val label: String) {
    MALE("男性"),
    FEMALE("女性")
}

enum class ActivityLevel(val label: String, val multiplier: Double, val desc: String) {
    SEDENTARY("久坐", 1.2, "很少運動／辦公室"),
    LIGHT("輕度活動", 1.375, "每週運動 1–3 天"),
    MODERATE("中度活動", 1.55, "每週運動 3–5 天"),
    HIGH("高度活動", 1.725, "每週運動 6–7 天"),
    VERY_HIGH("極高活動", 1.9, "重度體力或雙練")
}

enum class DietGoal(val label: String, val kcalDelta: Int, val proteinPerKg: Double) {
    CUT("減脂", -400, 1.8),
    MAINTAIN("維持", 0, 1.4),
    BULK("增肌", 300, 1.9)
}

enum class MealType(val label: String) {
    BREAKFAST("早餐"),
    LUNCH("午餐"),
    DINNER("晚餐"),
    SNACK("點心")
}

enum class ConfidenceLevel(val label: String) {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低");

    companion object {
        fun fromRaw(raw: String?): ConfidenceLevel {
            val normalized = raw.orEmpty().trim().lowercase()
            return when {
                normalized.contains("高") || normalized.contains("high") -> HIGH
                normalized.contains("低") || normalized.contains("low") -> LOW
                else -> MEDIUM
            }
        }
    }
}

data class Nutrients(
    val caloriesKcal: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    // Vitamins
    val vitaminAMcg: Double = 0.0,
    val vitaminB12Mcg: Double = 0.0,
    val folateMcg: Double = 0.0,
    val vitaminCMg: Double = 0.0,
    val vitaminDMcg: Double = 0.0,
    val vitaminEMg: Double = 0.0,
    val vitaminKMcg: Double = 0.0,
    // Minerals
    val calciumMg: Double = 0.0,
    val ironMg: Double = 0.0,
    val magnesiumMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val zincMg: Double = 0.0,
    val iodineMcg: Double = 0.0,
    val copperMg: Double = 0.0,
    val arsenicMcg: Double = 0.0,
    // Omega Fatty Acids
    val omega3G: Double = 0.0,
    val omega6G: Double = 0.0,
    val omega9G: Double = 0.0
) {
    operator fun plus(other: Nutrients) = Nutrients(
        caloriesKcal = caloriesKcal + other.caloriesKcal,
        proteinG = proteinG + other.proteinG,
        carbsG = carbsG + other.carbsG,
        fatG = fatG + other.fatG,
        vitaminAMcg = vitaminAMcg + other.vitaminAMcg,
        vitaminB12Mcg = vitaminB12Mcg + other.vitaminB12Mcg,
        folateMcg = folateMcg + other.folateMcg,
        vitaminCMg = vitaminCMg + other.vitaminCMg,
        vitaminDMcg = vitaminDMcg + other.vitaminDMcg,
        vitaminEMg = vitaminEMg + other.vitaminEMg,
        vitaminKMcg = vitaminKMcg + other.vitaminKMcg,
        calciumMg = calciumMg + other.calciumMg,
        ironMg = ironMg + other.ironMg,
        magnesiumMg = magnesiumMg + other.magnesiumMg,
        potassiumMg = potassiumMg + other.potassiumMg,
        sodiumMg = sodiumMg + other.sodiumMg,
        zincMg = zincMg + other.zincMg,
        iodineMcg = iodineMcg + other.iodineMcg,
        copperMg = copperMg + other.copperMg,
        arsenicMcg = arsenicMcg + other.arsenicMcg,
        omega3G = omega3G + other.omega3G,
        omega6G = omega6G + other.omega6G,
        omega9G = omega9G + other.omega9G
    )

    fun scaled(factor: Double) = Nutrients(
        caloriesKcal = (caloriesKcal * factor).coerceAtLeast(0.0),
        proteinG = (proteinG * factor).coerceAtLeast(0.0),
        carbsG = (carbsG * factor).coerceAtLeast(0.0),
        fatG = (fatG * factor).coerceAtLeast(0.0),
        vitaminAMcg = (vitaminAMcg * factor).coerceAtLeast(0.0),
        vitaminB12Mcg = (vitaminB12Mcg * factor).coerceAtLeast(0.0),
        folateMcg = (folateMcg * factor).coerceAtLeast(0.0),
        vitaminCMg = (vitaminCMg * factor).coerceAtLeast(0.0),
        vitaminDMcg = (vitaminDMcg * factor).coerceAtLeast(0.0),
        vitaminEMg = (vitaminEMg * factor).coerceAtLeast(0.0),
        vitaminKMcg = (vitaminKMcg * factor).coerceAtLeast(0.0),
        calciumMg = (calciumMg * factor).coerceAtLeast(0.0),
        ironMg = (ironMg * factor).coerceAtLeast(0.0),
        magnesiumMg = (magnesiumMg * factor).coerceAtLeast(0.0),
        potassiumMg = (potassiumMg * factor).coerceAtLeast(0.0),
        sodiumMg = (sodiumMg * factor).coerceAtLeast(0.0),
        zincMg = (zincMg * factor).coerceAtLeast(0.0),
        iodineMcg = (iodineMcg * factor).coerceAtLeast(0.0),
        copperMg = (copperMg * factor).coerceAtLeast(0.0),
        arsenicMcg = (arsenicMcg * factor).coerceAtLeast(0.0),
        omega3G = (omega3G * factor).coerceAtLeast(0.0),
        omega6G = (omega6G * factor).coerceAtLeast(0.0),
        omega9G = (omega9G * factor).coerceAtLeast(0.0)
    )
}

data class UserProfile(
    val gender: Gender = Gender.FEMALE,
    val age: Int = 30,
    val heightCm: Double = 165.0,
    val weightKg: Double = 60.0,
    val activityLevel: ActivityLevel = ActivityLevel.LIGHT,
    val goal: DietGoal = DietGoal.MAINTAIN,
    val restrictions: List<String> = emptyList(),
    val preferences: List<String> = listOf("高蛋白", "台式料理"),
    val updatedAt: Long = System.currentTimeMillis()
)

data class MealFoodItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val originalName: String = "",
    val portion: String = "1 份",
    val weightG: Double = 0.0,
    val nutrients: Nutrients = Nutrients(),
    val baseWeightG: Double = weightG,
    val baseNutrients: Nutrients? = null
) {
    fun scaledToWeight(newWeightG: Double): MealFoodItem {
        val clamped = newWeightG.coerceAtLeast(0.0)
        val refWeight = when {
            baseWeightG > 0.0 -> baseWeightG
            weightG > 0.0 -> weightG
            else -> return copy(weightG = clamped)
        }
        val refNutrients = baseNutrients ?: nutrients
        val factor = clamped / refWeight
        return copy(
            weightG = clamped,
            nutrients = refNutrients.scaled(factor),
            baseWeightG = refWeight,
            baseNutrients = refNutrients
        )
    }

    fun withEditedNutrients(updated: Nutrients): MealFoodItem = copy(
        nutrients = updated,
        baseWeightG = if (weightG > 0.0) weightG else baseWeightG,
        baseNutrients = updated
    )
}

data class MealEntry(
    val id: String = UUID.randomUUID().toString(),
    val dateKey: String, // yyyy-MM-dd
    val mealType: MealType = MealType.LUNCH,
    val title: String,
    val originalName: String = "",
    val detectedLanguage: String = "",
    val items: List<MealFoodItem> = emptyList(),
    val totalNutrients: Nutrients = Nutrients(),
    val confidence: ConfidenceLevel = ConfidenceLevel.MEDIUM,
    val notes: String = "",
    val restrictionAlerts: List<String> = emptyList(),
    val thumbnailPath: String? = null,
    val appliedAdjustments: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalWeightG: Double
        get() {
            val raw = items.sumOf { it.weightG.coerceAtLeast(0.0) }
            val minByMacros = (totalNutrients.proteinG + totalNutrients.carbsG + totalNutrients.fatG).coerceAtLeast(0.0)
            val minByKcal = (totalNutrients.caloriesKcal / 9.0).coerceAtLeast(0.0)
            val physicalMin = maxOf(minByMacros, minByKcal)
            return if (physicalMin > 1.0 && raw < physicalMin * 0.95) 0.0 else raw
        }
}

data class MealTemplate(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val mealType: MealType = MealType.LUNCH,
    val originalName: String = "",
    val items: List<MealFoodItem> = emptyList(),
    val totalNutrients: Nutrients = Nutrients(),
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class BilingualDishHint(
    val id: String = UUID.randomUUID().toString(),
    val cuisine: String,
    val language: String,
    val originalName: String,
    val translatedName: String,
    val note: String,
    val isBuiltIn: Boolean = false
)

data class MealAnalysisDraft(
    val title: String,
    val items: List<MealFoodItem>,
    val confidence: ConfidenceLevel,
    val notes: String,
    val restrictionAlerts: List<String>,
    val thumbnailPath: String? = null,
    val detectedLanguage: String = "",
    val originalName: String = "",
    val appliedAdjustments: List<String> = emptyList()
)

data class MenuDishSuggestion(
    val id: String = UUID.randomUUID().toString(),
    val detectedLanguage: String,
    val originalName: String,
    val translatedName: String,
    val description: String,
    val estimatedWeightG: Double = 0.0,
    val estimatedCaloriesMin: Int,
    val estimatedCaloriesMax: Int,
    val estimatedNutrients: Nutrients,
    val highlights: List<String>,
    val allergenOrRestrictionAlert: String,
    val confidence: ConfidenceLevel,
    val recommendedRank: Int? = null, // 1..3 for top picks
    val recommendationReason: String = ""
)

data class MenuAnalysisResult(
    val detectedLanguagesSummary: String,
    val dishes: List<MenuDishSuggestion>,
    val photoPath: String? = null
)

data class NutrientMetric(
    val key: String,
    val label: String,
    val category: NutrientCategory,
    val value: Double,
    val target: Double,
    val unit: String,
    val isUpperLimit: Boolean = false
) {
    val ratio: Double get() = if (target <= 0.0) 0.0 else value / target
    val percent: Int get() = (ratio * 100).toInt()
}

enum class NutrientCategory(val label: String) {
    MACRO("巨量營養"),
    VITAMIN("維生素"),
    MINERAL("礦物質"),
    OMEGA("Omega 脂肪酸")
}

data class DailyOverview(
    val dateKey: String,
    val target: Nutrients,
    val consumed: Nutrients,
    val mealCount: Int,
    val hasSnapshot: Boolean
) {
    val remainingKcal: Int get() = (target.caloriesKcal - consumed.caloriesKcal).toInt()
}

data class WeeklyTrendReport(
    val daysCount: Int,
    val loggedDays: Int,
    val averageConsumed: Nutrients,
    val averageTarget: Nutrients,
    val dailyCalories: List<Pair<String, Double>>, // dateKey -> kcal
    val topDeficits: List<NutrientMetric>,
    val topExcess: NutrientMetric?
)

data class QuickAdjustment(
    val id: String,
    val label: String,
    val isScale: Boolean = false,
    val scaleFactor: Double = 1.0,
    val delta: Nutrients = Nutrients(),
    val weightDeltaG: Double = 0.0
)

val DEFAULT_RESTRICTIONS = listOf(
    "乳製品", "海鮮", "甲殼類", "花生", "堅果", "麩質", "雞蛋", "辣", "素食", "不吃牛", "不吃豬", "低鈉"
)

val DEFAULT_PREFERENCES = listOf(
    "高蛋白", "低鈉", "低醣", "原型食物", "台式料理", "越式料理", "日式料理", "韓式料理", "地中海飲食"
)

val QUICK_ADJUSTMENTS = listOf(
    QuickAdjustment(id = "half_soup", label = "半碗湯", delta = Nutrients(caloriesKcal = -85.0, fatG = -5.0, sodiumMg = -480.0, potassiumMg = -100.0)),
    QuickAdjustment(id = "less_oil", label = "少油", delta = Nutrients(caloriesKcal = -90.0, fatG = -10.0, omega6G = -3.0)),
    QuickAdjustment(id = "no_sauce", label = "去醬汁", delta = Nutrients(caloriesKcal = -65.0, carbsG = -6.0, fatG = -3.0, sodiumMg = -350.0)),
    QuickAdjustment(id = "fish_oil", label = "+1匙魚油", delta = Nutrients(caloriesKcal = 45.0, fatG = 5.0, omega3G = 1.5, vitaminDMcg = 2.0), weightDeltaG = 5.0),
    QuickAdjustment(id = "olive_oil", label = "+1匙橄欖油", delta = Nutrients(caloriesKcal = 119.0, fatG = 13.5, omega9G = 9.8, omega6G = 1.3, vitaminEMg = 1.9), weightDeltaG = 14.0),
    QuickAdjustment(id = "half_rice", label = "飯減半", delta = Nutrients(caloriesKcal = -140.0, carbsG = -31.0, proteinG = -2.5)),
    QuickAdjustment(id = "scale_05", label = "份量 0.5x", isScale = true, scaleFactor = 0.5),
    QuickAdjustment(id = "scale_15", label = "份量 1.5x", isScale = true, scaleFactor = 1.5)
)
