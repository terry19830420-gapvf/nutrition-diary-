package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val age: Int,
    val heightCm: Double,
    val weightKg: Double,
    val activityLevel: String,
    val goal: String,
    val restrictionsJson: String,
    val preferencesJson: String,
    val updatedAt: Long
)

@Entity(tableName = "daily_target_snapshots")
data class DailyTargetSnapshotEntity(
    @PrimaryKey val dateKey: String,
    val targetNutrientsJson: String,
    val savedAt: Long
)

@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val mealType: String,
    val title: String,
    val originalName: String,
    val detectedLanguage: String,
    val itemsJson: String,
    val totalNutrientsJson: String,
    val confidence: String,
    val notes: String,
    val restrictionAlertsJson: String,
    val thumbnailPath: String?,
    val appliedAdjustmentsJson: String,
    val createdAt: Long
)

@Entity(tableName = "meal_templates")
data class MealTemplateEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mealType: String,
    val originalName: String,
    val itemsJson: String,
    val totalNutrientsJson: String,
    val notes: String,
    val createdAt: Long
)

@Entity(tableName = "bilingual_dish_hints")
data class BilingualDishHintEntity(
    @PrimaryKey val id: String,
    val cuisine: String,
    val language: String,
    val originalName: String,
    val translatedName: String,
    val note: String
)
