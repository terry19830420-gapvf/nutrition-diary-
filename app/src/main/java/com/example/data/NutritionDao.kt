package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Daily Target Snapshots
    @Query("SELECT * FROM daily_target_snapshots")
    fun observeAllSnapshots(): Flow<List<DailyTargetSnapshotEntity>>

    @Query("SELECT * FROM daily_target_snapshots WHERE dateKey = :dateKey")
    suspend fun getSnapshotForDate(dateKey: String): DailyTargetSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshot(snapshot: DailyTargetSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshots(snapshots: List<DailyTargetSnapshotEntity>)

    // Meals
    @Query("SELECT * FROM meal_entries ORDER BY dateKey DESC, createdAt DESC")
    fun observeAllMeals(): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM meal_entries WHERE dateKey = :dateKey ORDER BY createdAt ASC")
    suspend fun getMealsForDate(dateKey: String): List<MealEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeal(meal: MealEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeals(meals: List<MealEntryEntity>)

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealById(id: String)

    // Templates
    @Query("SELECT * FROM meal_templates ORDER BY createdAt DESC")
    fun observeAllTemplates(): Flow<List<MealTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplate(template: MealTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTemplates(templates: List<MealTemplateEntity>)

    @Query("DELETE FROM meal_templates WHERE id = :id")
    suspend fun deleteTemplateById(id: String)

    // Custom Bilingual Dish Hints
    @Query("SELECT * FROM bilingual_dish_hints ORDER BY id DESC")
    fun observeCustomHints(): Flow<List<BilingualDishHintEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHint(hint: BilingualDishHintEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHints(hints: List<BilingualDishHintEntity>)

    @Query("DELETE FROM bilingual_dish_hints WHERE id = :id")
    suspend fun deleteHintById(id: String)
}
