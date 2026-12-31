package com.example.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

object NutritionCalculator {
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun todayKey(): String = LocalDate.now().format(dateFormatter)

    fun parseDate(dateKey: String): LocalDate =
        runCatching { LocalDate.parse(dateKey, dateFormatter) }.getOrElse { LocalDate.now() }

    fun formatDateKey(date: LocalDate): String = date.format(dateFormatter)

    /**
     * Calculates estimated daily reference targets using Mifflin-St Jeor equation.
     * Clearly labeled in UI as estimated reference values, NOT medical advice.
     */
    fun calculateTargets(profile: UserProfile): Nutrients {
        val baseBmr = (10.0 * profile.weightKg) + (6.25 * profile.heightCm) - (5.0 * profile.age) +
            if (profile.gender == Gender.MALE) 5.0 else -161.0
        val tdee = (baseBmr * profile.activityLevel.multiplier) + profile.goal.kcalDelta
        val minKcal = if (profile.gender == Gender.MALE) 1400.0 else 1200.0
        val targetKcal = max(minKcal, tdee).roundToInt().toDouble()

        val highProteinBonus = if (profile.preferences.contains("高蛋白")) 0.15 else 0.0
        val proteinG = (profile.weightKg * (profile.goal.proteinPerKg + highProteinBonus))
            .coerceIn(50.0, 220.0)
            .roundToInt().toDouble()

        val fatRatio = if (profile.preferences.contains("地中海飲食")) 0.30 else 0.27
        val fatG = ((targetKcal * fatRatio) / 9.0).coerceAtLeast(35.0).roundToInt().toDouble()

        val carbsKcal = max(200.0, targetKcal - (proteinG * 4.0) - (fatG * 9.0))
        val carbsG = (carbsKcal / 4.0).roundToInt().toDouble()

        val isMale = profile.gender == Gender.MALE
        val isLowSodium = profile.restrictions.contains("低鈉") || profile.preferences.contains("低鈉")

        return Nutrients(
            caloriesKcal = targetKcal,
            proteinG = proteinG,
            carbsG = carbsG,
            fatG = fatG,
            // Vitamins (general adult DRI reference values)
            vitaminAMcg = if (isMale) 900.0 else 700.0,
            vitaminB12Mcg = 2.4,
            folateMcg = 400.0,
            vitaminCMg = if (isMale) 90.0 else 75.0,
            vitaminDMcg = if (profile.age >= 70) 20.0 else 15.0,
            vitaminEMg = 15.0,
            vitaminKMcg = if (isMale) 120.0 else 90.0,
            // Minerals
            calciumMg = if (profile.age >= 50) 1200.0 else 1000.0,
            ironMg = if (!isMale && profile.age < 51) 18.0 else 8.0,
            magnesiumMg = if (isMale) 400.0 else 310.0,
            potassiumMg = if (isMale) 3400.0 else 2600.0,
            sodiumMg = if (isLowSodium) 1500.0 else 2300.0, // upper limit
            zincMg = if (isMale) 11.0 else 8.0,
            iodineMcg = 150.0,
            copperMg = 0.9,
            arsenicMcg = 15.0, // provisional inorganic arsenic reference upper limit
            // Omega fatty acids (adequate intake / balanced estimate)
            omega3G = if (isMale) 1.6 else 1.1,
            omega6G = if (isMale) 17.0 else 12.0,
            omega9G = (fatG * 0.35).coerceIn(14.0, 35.0)
        )
    }

    fun buildMetrics(consumed: Nutrients, target: Nutrients): List<NutrientMetric> = listOf(
        // Macros
        NutrientMetric("protein", "蛋白質", NutrientCategory.MACRO, consumed.proteinG, target.proteinG, "g"),
        NutrientMetric("carbs", "碳水化合物", NutrientCategory.MACRO, consumed.carbsG, target.carbsG, "g"),
        NutrientMetric("fat", "脂肪", NutrientCategory.MACRO, consumed.fatG, target.fatG, "g"),
        // Vitamins
        NutrientMetric("vit_a", "維生素 A", NutrientCategory.VITAMIN, consumed.vitaminAMcg, target.vitaminAMcg, "mcg"),
        NutrientMetric("vit_b12", "維生素 B12", NutrientCategory.VITAMIN, consumed.vitaminB12Mcg, target.vitaminB12Mcg, "mcg"),
        NutrientMetric("folate", "葉酸 (B9)", NutrientCategory.VITAMIN, consumed.folateMcg, target.folateMcg, "mcg"),
        NutrientMetric("vit_c", "維生素 C", NutrientCategory.VITAMIN, consumed.vitaminCMg, target.vitaminCMg, "mg"),
        NutrientMetric("vit_d", "維生素 D", NutrientCategory.VITAMIN, consumed.vitaminDMcg, target.vitaminDMcg, "mcg"),
        NutrientMetric("vit_e", "維生素 E", NutrientCategory.VITAMIN, consumed.vitaminEMg, target.vitaminEMg, "mg"),
        NutrientMetric("vit_k", "維生素 K", NutrientCategory.VITAMIN, consumed.vitaminKMcg, target.vitaminKMcg, "mcg"),
        // Minerals
        NutrientMetric("calcium", "鈣", NutrientCategory.MINERAL, consumed.calciumMg, target.calciumMg, "mg"),
        NutrientMetric("iron", "鐵", NutrientCategory.MINERAL, consumed.ironMg, target.ironMg, "mg"),
        NutrientMetric("magnesium", "鎂", NutrientCategory.MINERAL, consumed.magnesiumMg, target.magnesiumMg, "mg"),
        NutrientMetric("potassium", "鉀", NutrientCategory.MINERAL, consumed.potassiumMg, target.potassiumMg, "mg"),
        NutrientMetric("sodium", "鈉（上限）", NutrientCategory.MINERAL, consumed.sodiumMg, target.sodiumMg, "mg", isUpperLimit = true),
        NutrientMetric("zinc", "鋅", NutrientCategory.MINERAL, consumed.zincMg, target.zincMg, "mg"),
        NutrientMetric("iodine", "碘", NutrientCategory.MINERAL, consumed.iodineMcg, target.iodineMcg, "mcg"),
        NutrientMetric("copper", "銅", NutrientCategory.MINERAL, consumed.copperMg, target.copperMg, "mg"),
        NutrientMetric("arsenic", "砷（上限）", NutrientCategory.MINERAL, consumed.arsenicMcg, target.arsenicMcg, "mcg", isUpperLimit = true),
        // Omega
        NutrientMetric("omega3", "Omega-3", NutrientCategory.OMEGA, consumed.omega3G, target.omega3G, "g"),
        NutrientMetric("omega6", "Omega-6", NutrientCategory.OMEGA, consumed.omega6G, target.omega6G, "g"),
        NutrientMetric("omega9", "Omega-9", NutrientCategory.OMEGA, consumed.omega9G, target.omega9G, "g")
    )

    fun sumMeals(meals: List<MealEntry>): Nutrients =
        meals.fold(Nutrients()) { acc, meal -> acc + meal.totalNutrients }

    fun sumItems(items: List<MealFoodItem>): Nutrients =
        items.fold(Nutrients()) { acc, item -> acc + item.nutrients }

    /**
     * Lower-bound physically possible mass (in grams) for the given nutrients.
     * Even 100% pure fat has ~9 kcal/g, and total mass cannot be less than
     * protein + carbs + fat grams (dry macronutrients alone, before water/fiber).
     */
    fun physicalMinWeightG(n: Nutrients): Double {
        val macroSum = (n.proteinG.coerceAtLeast(0.0) + n.carbsG.coerceAtLeast(0.0) + n.fatG.coerceAtLeast(0.0))
        val kcalFloor = (n.caloriesKcal.coerceAtLeast(0.0) / 9.0)
        return max(macroSum, kcalFloor)
    }

    fun isItemWeightPhysicallyInvalid(item: MealFoodItem): Boolean {
        val n = item.nutrients
        if (n.caloriesKcal <= 0.0 && (n.proteinG + n.carbsG + n.fatG) <= 0.0) return false
        val minW = physicalMinWeightG(n)
        return minW > 1.0 && item.weightG < minW * 0.95
    }

    fun minimumMealWeightG(items: List<MealFoodItem>): Double =
        items.sumOf {
            val ref = it.baseNutrients ?: it.nutrients
            if (ref.caloriesKcal > 0.0 || ref.proteinG + ref.carbsG + ref.fatG > 0.0) {
                physicalMinWeightG(ref)
            } else 0.0
        }

    fun sanitizeDraftWeights(draft: MealAnalysisDraft): Pair<MealAnalysisDraft, Boolean> {
        var changed = false
        val cleaned = draft.items.map { item ->
            if (isItemWeightPhysicallyInvalid(item)) {
                changed = true
                val ref = item.baseNutrients ?: item.nutrients
                item.copy(weightG = 0.0, baseWeightG = 0.0, baseNutrients = ref)
            } else {
                item
            }
        }
        return draft.copy(items = cleaned) to changed
    }

    fun sumItemWeights(items: List<MealFoodItem>): Double =
        items.sumOf { it.weightG.coerceAtLeast(0.0) }

    fun sumItemBaseWeights(items: List<MealFoodItem>): Double =
        items.sumOf {
            val base = if (it.baseWeightG > 0.0) it.baseWeightG else it.weightG
            base.coerceAtLeast(0.0)
        }

    fun assignBaselineWeights(draft: MealAnalysisDraft, itemWeightsG: List<Double>): MealAnalysisDraft {
        val updated = draft.items.mapIndexed { index, item ->
            val refNutrients = item.baseNutrients ?: item.nutrients
            val minW = physicalMinWeightG(refNutrients)
            val rawW = itemWeightsG.getOrNull(index)?.takeIf { it > 0.0 } ?: item.weightG
            val w = max(rawW, minW)
            if (w > 0.0) {
                item.copy(
                    weightG = w,
                    baseWeightG = w,
                    baseNutrients = refNutrients,
                    nutrients = refNutrients
                )
            } else item
        }
        return draft.copy(items = updated)
    }

    fun scaleDraftToTotalWeight(draft: MealAnalysisDraft, newTotalWeightG: Double): MealAnalysisDraft {
        val clamped = newTotalWeightG.coerceAtLeast(0.0)
        val items = draft.items
        if (items.isEmpty()) return draft

        val baseTotalWeight = sumItemBaseWeights(items)
        if (baseTotalWeight <= 0.0) {
            return draft
        }

        val factor = clamped / baseTotalWeight
        val scaledItems = items.map { item ->
            val itemBase = if (item.baseWeightG > 0.0) item.baseWeightG else item.weightG
            if (itemBase > 0.0) {
                item.scaledToWeight(itemBase * factor)
            } else {
                val ref = item.baseNutrients ?: item.nutrients
                item.copy(nutrients = ref.scaled(factor), baseNutrients = ref)
            }
        }
        return draft.copy(items = scaledItems)
    }

    fun setUniformBaselineWeight(draft: MealAnalysisDraft, totalWeightG: Double): MealAnalysisDraft {
        val items = draft.items
        if (items.isEmpty()) return draft
        val mealMin = minimumMealWeightG(items)
        val clamped = max(totalWeightG, max(mealMin, 10.0))
        val totalKcal = items.sumOf { (it.baseNutrients ?: it.nutrients).caloriesKcal.coerceAtLeast(0.0) }
        val updated = items.map { item ->
            val ref = item.baseNutrients ?: item.nutrients
            val share = if (totalKcal > 0.0) {
                (ref.caloriesKcal.coerceAtLeast(0.0) / totalKcal).coerceAtLeast(0.05)
            } else {
                1.0 / items.size
            }
            item to share
        }
        val shareSum = updated.sumOf { it.second }.takeIf { it > 0.0 } ?: 1.0
        return draft.copy(
            items = updated.map { (item, rawShare) ->
                val ref = item.baseNutrients ?: item.nutrients
                val minW = physicalMinWeightG(ref)
                val w = max(clamped * (rawShare / shareSum), max(minW, 1.0))
                item.copy(weightG = w, baseWeightG = w, baseNutrients = ref, nutrients = ref)
            }
        )
    }

    fun buildGapHints(consumed: Nutrients, target: Nutrients, limit: Int = 3): List<NutrientMetric> =
        buildMetrics(consumed, target)
            .filter { !it.isUpperLimit && it.target > 0.0 && it.ratio < 0.85 }
            .sortedBy { it.ratio }
            .take(limit)

    fun buildTrendReport(
        daysCount: Int,
        allMeals: List<MealEntry>,
        snapshots: Map<String, Nutrients>,
        fallbackTarget: Nutrients,
        endDate: LocalDate = LocalDate.now()
    ): WeeklyTrendReport {
        val dates = (0 until daysCount).map { endDate.minusDays((daysCount - 1 - it).toLong()) }
        val mealsByDate = allMeals.groupBy { it.dateKey }
        val dailyCalories = mutableListOf<Pair<String, Double>>()
        var totalConsumed = Nutrients()
        var totalTarget = Nutrients()
        var loggedDays = 0

        dates.forEach { date ->
            val key = formatDateKey(date)
            val dayMeals = mealsByDate[key].orEmpty()
            val daySum = sumMeals(dayMeals)
            dailyCalories.add(key to daySum.caloriesKcal)
            if (dayMeals.isNotEmpty()) {
                loggedDays++
                totalConsumed += daySum
                totalTarget += snapshots[key] ?: fallbackTarget
            }
        }

        val divisor = if (loggedDays > 0) loggedDays.toDouble() else 1.0
        val avgConsumed = if (loggedDays > 0) totalConsumed.scaled(1.0 / divisor) else Nutrients()
        val avgTarget = if (loggedDays > 0) totalTarget.scaled(1.0 / divisor) else fallbackTarget

        val metrics = buildMetrics(avgConsumed, avgTarget)
        val topDeficits = if (loggedDays > 0) {
            metrics.filter { !it.isUpperLimit && it.target > 0.0 }
                .sortedBy { it.ratio }
                .take(3)
        } else emptyList()

        val topExcess = if (loggedDays > 0) {
            val allWithKcal = metrics + NutrientMetric(
                "kcal", "熱量", NutrientCategory.MACRO, avgConsumed.caloriesKcal, avgTarget.caloriesKcal, "kcal", isUpperLimit = true
            )
            allWithKcal
                .filter { it.ratio > 1.0 }
                .maxByOrNull { it.ratio }
        } else null

        return WeeklyTrendReport(
            daysCount = daysCount,
            loggedDays = loggedDays,
            averageConsumed = avgConsumed,
            averageTarget = avgTarget,
            dailyCalories = dailyCalories,
            topDeficits = topDeficits,
            topExcess = topExcess
        )
    }

    fun applyQuickAdjustment(draft: MealAnalysisDraft, adj: QuickAdjustment): MealAnalysisDraft {
        val updatedItems = if (adj.isScale) {
            draft.items.map { item ->
                if (item.weightG > 0.0) {
                    item.scaledToWeight(item.weightG * adj.scaleFactor)
                } else {
                    item.copy(nutrients = item.nutrients.scaled(adj.scaleFactor))
                }
            }
        } else {
            val existingTotal = sumItems(draft.items)
            val adjustedNutrients = Nutrients(
                caloriesKcal = if (existingTotal.caloriesKcal + adj.delta.caloriesKcal < 0) -existingTotal.caloriesKcal else adj.delta.caloriesKcal,
                proteinG = if (existingTotal.proteinG + adj.delta.proteinG < 0) -existingTotal.proteinG else adj.delta.proteinG,
                carbsG = if (existingTotal.carbsG + adj.delta.carbsG < 0) -existingTotal.carbsG else adj.delta.carbsG,
                fatG = if (existingTotal.fatG + adj.delta.fatG < 0) -existingTotal.fatG else adj.delta.fatG,
                vitaminDMcg = adj.delta.vitaminDMcg,
                vitaminEMg = adj.delta.vitaminEMg,
                potassiumMg = if (existingTotal.potassiumMg + adj.delta.potassiumMg < 0) -existingTotal.potassiumMg else adj.delta.potassiumMg,
                sodiumMg = if (existingTotal.sodiumMg + adj.delta.sodiumMg < 0) -existingTotal.sodiumMg else adj.delta.sodiumMg,
                omega3G = adj.delta.omega3G,
                omega6G = if (existingTotal.omega6G + adj.delta.omega6G < 0) -existingTotal.omega6G else adj.delta.omega6G,
                omega9G = adj.delta.omega9G
            )
            val adjustedItem = MealFoodItem(
                name = "快捷修正：${adj.label}",
                portion = "1 次",
                weightG = adj.weightDeltaG,
                nutrients = adjustedNutrients,
                baseWeightG = adj.weightDeltaG,
                baseNutrients = adjustedNutrients
            )
            draft.items + adjustedItem
        }
        return draft.copy(
            items = updatedItems,
            appliedAdjustments = draft.appliedAdjustments + adj.label
        )
    }

    fun formatValue(value: Double, unit: String): String {
        val clean = when {
            unit == "kcal" || unit == "mg" || unit == "mcg" -> value.roundToInt().toString()
            value >= 100.0 -> value.roundToInt().toString()
            else -> String.format(java.util.Locale.US, "%.1f", value)
        }
        return "$clean $unit"
    }

    fun defaultBuiltInHints(): List<BilingualDishHint> = listOf(
        BilingualDishHint("builtin_vn_1", "越式料理", "越南文", "Phở bò tái chín", "半生熟牛肉河粉", "湯頭含魚露與較高鈉含量，建議少喝湯", true),
        BilingualDishHint("builtin_vn_2", "越式料理", "越南文", "Gỏi cuốn tôm thịt", "鮮蝦豬肉生春捲", "低油清爽，注意花生沾醬過敏原與熱量", true),
        BilingualDishHint("builtin_vn_3", "越式料理", "越南文", "Bún chả", "烤豬肉米線", "可請店家醬汁另放，減少隱形糖鈉", true),
        BilingualDishHint("builtin_jp_1", "日式料理", "日文", "焼き魚定食", "烤魚定食", "優質蛋白質與 Omega-3，味噌湯建議喝半碗", true),
        BilingualDishHint("builtin_jp_2", "日式料理", "日文", "鶏の唐揚げ", "日式炸雞塊", "油炸麵衣隱藏油脂高，可搭高麗菜絲均衡", true),
        BilingualDishHint("builtin_kr_1", "韓式料理", "韓文", "비빔밥", "韓式拌飯", "蔬菜多但辣醬鈉與糖高，可減半拌入", true),
        BilingualDishHint("builtin_th_1", "泰式料理", "泰文", "ส้มตำไทย", "青木瓜沙拉", "清爽但常含花生、蝦米與魚露，禁忌者先確認", true),
        BilingualDishHint("builtin_en_1", "西式/地中海", "英文", "Grilled Salmon Salad", "香煎鮭魚沙拉", "富含 Omega-3 與維生素 D，醬料建議另附", true),
        BilingualDishHint("builtin_tw_1", "台式料理", "繁體中文", "燙青菜（少肉燥）", "清燙時蔬", "補葉酸、鉀與維生素 K，去滷汁降鈉更健康", true)
    )
}
