package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID

class NutritionRepository(
    context: Context,
    private val dao: NutritionDao
) {
    private val prefs = context.applicationContext.getSharedPreferences("nutritrack_meta", Context.MODE_PRIVATE)
    private val keyLastBackup = "last_backup_timestamp_ms"
    private val keyAppLanguage = "app_language_code"

    val profileFlow: Flow<UserProfile?> = dao.observeProfile().map { entity ->
        entity?.toDomain()
    }

    val allMealsFlow: Flow<List<MealEntry>> = dao.observeAllMeals().map { list ->
        list.map { it.toDomain() }
    }

    val allSnapshotsFlow: Flow<Map<String, Nutrients>> = dao.observeAllSnapshots().map { list ->
        list.associate { it.dateKey to NutritionJsonCodec.nutrientsFromJson(org.json.JSONObject(it.targetNutrientsJson)) }
    }

    val templatesFlow: Flow<List<MealTemplate>> = dao.observeAllTemplates().map { list ->
        list.map { it.toDomain() }
    }

    val dishHintsFlow: Flow<List<BilingualDishHint>> = dao.observeCustomHints().map { custom ->
        custom.map { it.toDomain() } + NutritionCalculator.defaultBuiltInHints()
    }

    fun getLastBackupTimestamp(): Long = prefs.getLong(keyLastBackup, 0L)

    fun setLastBackupTimestamp(ms: Long) {
        prefs.edit().putLong(keyLastBackup, ms).apply()
    }

    fun getAppLanguageCode(): String = prefs.getString(keyAppLanguage, "zh-TW") ?: "zh-TW"

    fun setAppLanguageCode(code: String) {
        prefs.edit().putString(keyAppLanguage, code).apply()
    }

    suspend fun saveProfile(profile: UserProfile) {
        dao.upsertProfile(profile.toEntity())
        // Update today's snapshot ONLY if today has no meals yet, so past dates keep historical targetSnapshots
        val today = NutritionCalculator.todayKey()
        val todayMeals = dao.getMealsForDate(today)
        if (todayMeals.isEmpty() || dao.getSnapshotForDate(today) == null) {
            saveTargetSnapshotIfAbsentOrEmpty(today, NutritionCalculator.calculateTargets(profile), overwrite = true)
        }
    }

    suspend fun saveTargetSnapshotIfAbsentOrEmpty(dateKey: String, targets: Nutrients, overwrite: Boolean = false) {
        if (!overwrite && dao.getSnapshotForDate(dateKey) != null) return
        dao.upsertSnapshot(
            DailyTargetSnapshotEntity(
                dateKey = dateKey,
                targetNutrientsJson = NutritionJsonCodec.nutrientsToJson(targets).toString(),
                savedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveMeal(meal: MealEntry, currentTarget: Nutrients) {
        // Lock in targetSnapshot for this date when first meal is logged
        saveTargetSnapshotIfAbsentOrEmpty(meal.dateKey, currentTarget, overwrite = false)
        dao.upsertMeal(meal.toEntity())
    }

    suspend fun deleteMeal(meal: MealEntry) {
        dao.deleteMealById(meal.id)
        meal.thumbnailPath?.let { path ->
            runCatching { File(path).takeIf(File::exists)?.delete() }
        }
    }

    suspend fun copyYesterdayMealsTo(targetDateKey: String, currentTarget: Nutrients): Int {
        val targetDate = NutritionCalculator.parseDate(targetDateKey)
        val yesterdayKey = NutritionCalculator.formatDateKey(targetDate.minusDays(1))
        val yesterdayMeals = dao.getMealsForDate(yesterdayKey)
        if (yesterdayMeals.isEmpty()) return 0

        saveTargetSnapshotIfAbsentOrEmpty(targetDateKey, currentTarget, overwrite = false)
        val copied = yesterdayMeals.map { entity ->
            entity.copy(
                id = UUID.randomUUID().toString(),
                dateKey = targetDateKey,
                thumbnailPath = null, // avoid sharing deleted thumbnail file refs
                createdAt = System.currentTimeMillis()
            )
        }
        dao.upsertMeals(copied)
        return copied.size
    }

    suspend fun saveTemplate(template: MealTemplate) {
        dao.upsertTemplate(template.toEntity())
    }

    suspend fun deleteTemplate(id: String) {
        dao.deleteTemplateById(id)
    }

    suspend fun saveCustomHint(hint: BilingualDishHint) {
        dao.upsertHint(hint.toEntity())
    }

    suspend fun deleteCustomHint(id: String) {
        dao.deleteHintById(id)
    }

    suspend fun exportBackupJson(): String {
        val profile = profileFlow.first()
        val meals = allMealsFlow.first()
        val snapshots = allSnapshotsFlow.first()
        val templates = templatesFlow.first()
        val hints = dishHintsFlow.first()
        val json = NutritionJsonCodec.exportBackupJson(profile, meals, snapshots, templates, hints)
        setLastBackupTimestamp(System.currentTimeMillis())
        return json
    }

    suspend fun importBackupJson(rawJson: String): Int {
        val payload = NutritionJsonCodec.importBackupJson(rawJson)
        payload.profile?.let { dao.upsertProfile(it.toEntity()) }
        if (payload.snapshots.isNotEmpty()) {
            dao.upsertSnapshots(
                payload.snapshots.map { (dateKey, n) ->
                    DailyTargetSnapshotEntity(
                        dateKey = dateKey,
                        targetNutrientsJson = NutritionJsonCodec.nutrientsToJson(n).toString(),
                        savedAt = System.currentTimeMillis()
                    )
                }
            )
        }
        if (payload.meals.isNotEmpty()) {
            dao.upsertMeals(payload.meals.map { it.toEntity() })
        }
        if (payload.templates.isNotEmpty()) {
            dao.upsertTemplates(payload.templates.map { it.toEntity() })
        }
        if (payload.customHints.isNotEmpty()) {
            dao.upsertHints(payload.customHints.map { it.toEntity() })
        }
        return payload.meals.size
    }

    private fun UserProfileEntity.toDomain() = UserProfile(
        gender = runCatching { Gender.valueOf(gender) }.getOrDefault(Gender.FEMALE),
        age = age,
        heightCm = heightCm,
        weightKg = weightKg,
        activityLevel = runCatching { ActivityLevel.valueOf(activityLevel) }.getOrDefault(ActivityLevel.LIGHT),
        goal = runCatching { DietGoal.valueOf(goal) }.getOrDefault(DietGoal.MAINTAIN),
        restrictions = NutritionJsonCodec.stringListFromJson(restrictionsJson),
        preferences = NutritionJsonCodec.stringListFromJson(preferencesJson),
        updatedAt = updatedAt
    )

    private fun UserProfile.toEntity() = UserProfileEntity(
        id = 1,
        gender = gender.name,
        age = age,
        heightCm = heightCm,
        weightKg = weightKg,
        activityLevel = activityLevel.name,
        goal = goal.name,
        restrictionsJson = NutritionJsonCodec.stringListToJson(restrictions),
        preferencesJson = NutritionJsonCodec.stringListToJson(preferences),
        updatedAt = updatedAt
    )

    private fun MealEntryEntity.toDomain() = MealEntry(
        id = id,
        dateKey = dateKey,
        mealType = runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.LUNCH),
        title = title,
        originalName = originalName,
        detectedLanguage = detectedLanguage,
        items = NutritionJsonCodec.itemsFromJson(itemsJson),
        totalNutrients = NutritionJsonCodec.nutrientsFromJson(org.json.JSONObject(totalNutrientsJson)),
        confidence = runCatching { ConfidenceLevel.valueOf(confidence) }.getOrDefault(ConfidenceLevel.MEDIUM),
        notes = notes,
        restrictionAlerts = NutritionJsonCodec.stringListFromJson(restrictionAlertsJson),
        thumbnailPath = thumbnailPath,
        appliedAdjustments = NutritionJsonCodec.stringListFromJson(appliedAdjustmentsJson),
        createdAt = createdAt
    )

    private fun MealEntry.toEntity() = MealEntryEntity(
        id = id,
        dateKey = dateKey,
        mealType = mealType.name,
        title = title,
        originalName = originalName,
        detectedLanguage = detectedLanguage,
        itemsJson = NutritionJsonCodec.itemsToJson(items),
        totalNutrientsJson = NutritionJsonCodec.nutrientsToJson(totalNutrients).toString(),
        confidence = confidence.name,
        notes = notes,
        restrictionAlertsJson = NutritionJsonCodec.stringListToJson(restrictionAlerts),
        thumbnailPath = thumbnailPath,
        appliedAdjustmentsJson = NutritionJsonCodec.stringListToJson(appliedAdjustments),
        createdAt = createdAt
    )

    private fun MealTemplateEntity.toDomain() = MealTemplate(
        id = id,
        title = title,
        mealType = runCatching { MealType.valueOf(mealType) }.getOrDefault(MealType.LUNCH),
        originalName = originalName,
        items = NutritionJsonCodec.itemsFromJson(itemsJson),
        totalNutrients = NutritionJsonCodec.nutrientsFromJson(org.json.JSONObject(totalNutrientsJson)),
        notes = notes,
        createdAt = createdAt
    )

    private fun MealTemplate.toEntity() = MealTemplateEntity(
        id = id,
        title = title,
        mealType = mealType.name,
        originalName = originalName,
        itemsJson = NutritionJsonCodec.itemsToJson(items),
        totalNutrientsJson = NutritionJsonCodec.nutrientsToJson(totalNutrients).toString(),
        notes = notes,
        createdAt = createdAt
    )

    private fun BilingualDishHintEntity.toDomain() = BilingualDishHint(
        id = id,
        cuisine = cuisine,
        language = language,
        originalName = originalName,
        translatedName = translatedName,
        note = note,
        isBuiltIn = false
    )

    private fun BilingualDishHint.toEntity() = BilingualDishHintEntity(
        id = id,
        cuisine = cuisine,
        language = language,
        originalName = originalName,
        translatedName = translatedName,
        note = note
    )
}
