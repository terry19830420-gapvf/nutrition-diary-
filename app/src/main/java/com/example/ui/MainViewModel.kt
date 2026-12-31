package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityLevel
import com.example.data.BilingualDishHint
import com.example.data.ConfidenceLevel
import com.example.data.DietGoal
import com.example.data.Gender
import com.example.data.GeminiVisionService
import com.example.data.ImageUtils
import com.example.data.MealAnalysisDraft
import com.example.data.MealEntry
import com.example.data.MealFoodItem
import com.example.data.MealTemplate
import com.example.data.MealType
import com.example.data.MenuAnalysisResult
import com.example.data.MenuDishSuggestion
import com.example.data.NutriDatabase
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.data.NutritionRepository
import com.example.data.QuickAdjustment
import com.example.data.UserProfile
import com.example.data.WeeklyTrendReport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

private const val TAG = "MainViewModel"

enum class AppTab(val label: String) {
    TODAY("今日"),
    ANALYZE("拍照辨識"),
    CALENDAR("日曆"),
    TRENDS("趨勢模板"),
    PROFILE("個人設定")
}

enum class AnalyzeMode(val label: String, val resolutionBadge: String) {
    MEAL("拍餐點紀錄", "壓縮 ~1024px"),
    MENU("拍菜單分析", "高解析 ~1800px")
}

sealed interface AnalyzeUiState {
    data object Idle : AnalyzeUiState
    data class Loading(val message: String) : AnalyzeUiState
    data class MealReady(val draft: MealAnalysisDraft) : AnalyzeUiState
    data class MenuReady(val result: MenuAnalysisResult) : AnalyzeUiState
    data class Error(val message: String) : AnalyzeUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NutriDatabase.getInstance(application)
    private val repository = NutritionRepository(application, db.nutritionDao())
    private val visionService = GeminiVisionService()

    private val _currentTab = MutableStateFlow(AppTab.TODAY)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedDateKey = MutableStateFlow(NutritionCalculator.todayKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    private val _calendarDateKey = MutableStateFlow(NutritionCalculator.todayKey())
    val calendarDateKey: StateFlow<String> = _calendarDateKey.asStateFlow()

    private val _analyzeMode = MutableStateFlow(AnalyzeMode.MEAL)
    val analyzeMode: StateFlow<AnalyzeMode> = _analyzeMode.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _analyzeNote = MutableStateFlow("")
    val analyzeNote: StateFlow<String> = _analyzeNote.asStateFlow()

    private val _analyzeState = MutableStateFlow<AnalyzeUiState>(AnalyzeUiState.Idle)
    val analyzeState: StateFlow<AnalyzeUiState> = _analyzeState.asStateFlow()

    private val _trendDays = MutableStateFlow(7)
    val trendDays: StateFlow<Int> = _trendDays.asStateFlow()

    private val _editingMealDraft = MutableStateFlow<Pair<MealAnalysisDraft, String?>?>(null) // draft + existingMealId if editing
    val editingMealDraft: StateFlow<Pair<MealAnalysisDraft, String?>?> = _editingMealDraft.asStateFlow()

    private val _editingMealDateKey = MutableStateFlow(NutritionCalculator.todayKey())
    val editingMealDateKey: StateFlow<String> = _editingMealDateKey.asStateFlow()

    private val _editingMealType = MutableStateFlow(MealType.LUNCH)
    val editingMealType: StateFlow<MealType> = _editingMealType.asStateFlow()

    private val _lastBackupMs = MutableStateFlow(repository.getLastBackupTimestamp())
    val lastBackupMs: StateFlow<Long> = _lastBackupMs.asStateFlow()

    private val _appLanguage = MutableStateFlow(
        if (repository.getAppLanguageCode() == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.ZH_TW
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _quickManualDateKey = MutableStateFlow<String?>(null)
    val quickManualDateKey: StateFlow<String?> = _quickManualDateKey.asStateFlow()

    private val _quickManualEstimating = MutableStateFlow(false)
    val quickManualEstimating: StateFlow<Boolean> = _quickManualEstimating.asStateFlow()

    private val _quickManualError = MutableStateFlow<String?>(null)
    val quickManualError: StateFlow<String?> = _quickManualError.asStateFlow()

    private val _isEstimatingEditingWeights = MutableStateFlow(false)
    val isEstimatingEditingWeights: StateFlow<Boolean> = _isEstimatingEditingWeights.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    private fun s(): AppStrings = stringsFor(_appLanguage.value)

    val savedProfile: StateFlow<UserProfile?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val effectiveProfile: StateFlow<UserProfile> = repository.profileFlow
        .combine(MutableStateFlow(UserProfile())) { saved, defaultProfile -> saved ?: defaultProfile }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val currentTargets: StateFlow<Nutrients> = effectiveProfile
        .combine(MutableStateFlow(Unit)) { profile, _ -> NutritionCalculator.calculateTargets(profile) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionCalculator.calculateTargets(UserProfile()))

    val allMeals: StateFlow<List<MealEntry>> = repository.allMealsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSnapshots: StateFlow<Map<String, Nutrients>> = repository.allSnapshotsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val templates: StateFlow<List<MealTemplate>> = repository.templatesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dishHints: StateFlow<List<BilingualDishHint>> = repository.dishHintsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionCalculator.defaultBuiltInHints())

    val trendReport: StateFlow<WeeklyTrendReport> = combine(
        trendDays, allMeals, allSnapshots, currentTargets
    ) { days, meals, snaps, fallback ->
        NutritionCalculator.buildTrendReport(days, meals, snaps, fallback)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        NutritionCalculator.buildTrendReport(7, emptyList(), emptyMap(), NutritionCalculator.calculateTargets(UserProfile()))
    )

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun toggleLanguage() {
        val next = if (_appLanguage.value == AppLanguage.ZH_TW) AppLanguage.EN else AppLanguage.ZH_TW
        _appLanguage.value = next
        repository.setAppLanguageCode(next.code)
    }

    fun openAnalyzeWithMode(mode: AnalyzeMode) {
        _analyzeMode.value = mode
        _analyzeState.value = AnalyzeUiState.Idle
        _currentTab.value = AppTab.ANALYZE
    }

    fun setAnalyzeMode(mode: AnalyzeMode) {
        if (_analyzeMode.value != mode) {
            _analyzeMode.value = mode
            _analyzeState.value = AnalyzeUiState.Idle
        }
    }

    fun setSelectedDate(dateKey: String) {
        _selectedDateKey.value = dateKey
    }

    fun setCalendarDate(dateKey: String) {
        _calendarDateKey.value = dateKey
    }

    fun setTrendDays(days: Int) {
        _trendDays.value = days
    }

    fun setSelectedImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
        _analyzeState.value = AnalyzeUiState.Idle
    }

    fun setAnalyzeNote(note: String) {
        _analyzeNote.value = note
    }

    fun targetForDate(dateKey: String): Nutrients =
        allSnapshots.value[dateKey] ?: currentTargets.value

    fun saveProfile(
        gender: Gender,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        activityLevel: ActivityLevel,
        goal: DietGoal,
        restrictions: List<String>,
        preferences: List<String>
    ) {
        viewModelScope.launch {
            val profile = UserProfile(
                gender = gender,
                age = age.coerceIn(10, 110),
                heightCm = heightCm.coerceIn(100.0, 230.0),
                weightKg = weightKg.coerceIn(25.0, 250.0),
                activityLevel = activityLevel,
                goal = goal,
                restrictions = restrictions,
                preferences = preferences,
                updatedAt = System.currentTimeMillis()
            )
            repository.saveProfile(profile)
            _toastMessage.emit(s().toastProfileSaved)
        }
    }

    fun runVisionAnalysis() {
        val uri = _selectedImageUri.value
        if (uri == null) {
            _analyzeState.value = AnalyzeUiState.Error("請先拍照或從相簿選擇一張照片")
            return
        }
        val mode = _analyzeMode.value
        val note = _analyzeNote.value
        val profile = effectiveProfile.value

        viewModelScope.launch {
            _analyzeState.value = AnalyzeUiState.Loading(
                if (mode == AnalyzeMode.MEAL) "正在壓縮餐點照片（~1024px）並辨識營養素…"
                else "正在保留高解析度（~1800px）、自動偵測語言並分析菜單…"
            )
            var bitmap: android.graphics.Bitmap? = null
            try {
                val maxEdge = if (mode == AnalyzeMode.MEAL) ImageUtils.MEAL_MAX_EDGE else ImageUtils.MENU_MAX_EDGE
                bitmap = ImageUtils.loadCompressedBitmap(getApplication(), uri, maxEdge)
                val thumbPath = ImageUtils.saveThumbnail(getApplication(), bitmap)

                if (mode == AnalyzeMode.MEAL) {
                    val draft = visionService.analyzeMealPhoto(bitmap, note, profile, thumbPath)
                    _analyzeState.value = AnalyzeUiState.MealReady(draft)
                } else {
                    val todayKey = NutritionCalculator.todayKey()
                    val todayMeals = allMeals.value.filter { it.dateKey == todayKey }
                    val consumed = NutritionCalculator.sumMeals(todayMeals)
                    val target = targetForDate(todayKey)
                    val remaining = (target.caloriesKcal - consumed.caloriesKcal).toInt()
                    val gaps = NutritionCalculator.buildGapHints(consumed, target, limit = 3)
                    val menuResult = visionService.analyzeMenuPhoto(bitmap, note, profile, remaining, gaps, thumbPath)
                    _analyzeState.value = AnalyzeUiState.MenuReady(menuResult)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Vision analysis timed out", e)
                _analyzeState.value = AnalyzeUiState.Error("AI 辨識逾時，請確認網路連線後重試，或改用手動記錄。")
            } catch (e: CancellationException) {
                throw e
            } catch (e: org.json.JSONException) {
                Log.e(TAG, "JSON parsing failed", e)
                _analyzeState.value = AnalyzeUiState.Error("辨識結果格式解析失敗，請重試一次，或先手動記錄。")
            } catch (e: Exception) {
                Log.e(TAG, "Vision analysis failed (${e.javaClass.simpleName}): ${e.message}", e)
                _analyzeState.value = AnalyzeUiState.Error(
                    formatAiError(
                        e = e,
                        isEn = _appLanguage.value == AppLanguage.EN,
                        fallbackZh = "無法完成辨識，請稍後重試或手動記錄。",
                        fallbackEn = "Analysis failed. Please retry or use Quick Add."
                    )
                )
            } finally {
                bitmap?.recycle()
            }
        }
    }

    fun applyQuickAdjustmentToAnalysis(adj: QuickAdjustment) {
        val current = _analyzeState.value
        if (current is AnalyzeUiState.MealReady) {
            _analyzeState.value = AnalyzeUiState.MealReady(
                NutritionCalculator.applyQuickAdjustment(current.draft, adj)
            )
        }
    }

    fun scaleAnalysisToTotalWeight(newTotalWeightG: Double) {
        val current = _analyzeState.value
        if (current is AnalyzeUiState.MealReady) {
            _analyzeState.value = AnalyzeUiState.MealReady(
                NutritionCalculator.scaleDraftToTotalWeight(current.draft, newTotalWeightG)
            )
        }
    }

    fun openMealEditorFromDraft(
        draft: MealAnalysisDraft,
        dateKey: String = _selectedDateKey.value,
        mealType: MealType = defaultMealTypeNow(),
        existingMealId: String? = null
    ) {
        _editingMealDateKey.value = dateKey
        _editingMealType.value = mealType
        _editingMealDraft.value = draft to existingMealId
    }

    fun openManualMealEditor(dateKey: String = _selectedDateKey.value) {
        _quickManualError.value = null
        _quickManualEstimating.value = false
        _quickManualDateKey.value = dateKey
    }

    fun dismissQuickManualSheet() {
        if (!_quickManualEstimating.value) {
            _quickManualDateKey.value = null
            _quickManualError.value = null
        }
    }

    fun defaultMealTypeNowPublic(): MealType = defaultMealTypeNow()

    fun saveQuickMealNameOnly(dishName: String, mealType: MealType) {
        val normalized = com.example.data.DishInputHelper.normalizeDishInput(dishName)
        if (!com.example.data.DishInputHelper.isMeaningfulDishInput(normalized)) {
            _quickManualError.value = s().quickAddErrorEmpty
            return
        }
        val dateKey = _quickManualDateKey.value ?: _selectedDateKey.value
        val meal = MealEntry(
            dateKey = dateKey,
            mealType = mealType,
            title = normalized,
            items = listOf(MealFoodItem(name = normalized, portion = "1 份", nutrients = Nutrients())),
            totalNutrients = Nutrients(),
            confidence = ConfidenceLevel.LOW,
            notes = if (_appLanguage.value == AppLanguage.EN) "Quick text log (nutrition not estimated yet)" else "快速純文字記錄（尚未估算營養素，可點編輯補充）"
        )
        viewModelScope.launch {
            repository.saveMeal(meal, currentTargets.value)
            _quickManualDateKey.value = null
            _quickManualError.value = null
            _selectedDateKey.value = dateKey
            _toastMessage.emit(s().toastSavedMeal(normalized, dateKey))
        }
    }

    fun estimateAndSaveQuickMeal(dishName: String, mealType: MealType) {
        val normalized = com.example.data.DishInputHelper.normalizeDishInput(dishName)
        if (!com.example.data.DishInputHelper.isMeaningfulDishInput(normalized)) {
            _quickManualError.value = s().quickAddErrorEmpty
            return
        }
        val dateKey = _quickManualDateKey.value ?: _selectedDateKey.value
        val profile = effectiveProfile.value
        viewModelScope.launch {
            _quickManualEstimating.value = true
            _quickManualError.value = null
            try {
                val draft = visionService.analyzeMealByName(normalized, profile)
                val resolvedDraft = com.example.data.DishInputHelper.resolveAnalyzedDishDraft(
                    rawInput = normalized,
                    draft = draft,
                    isEnglish = _appLanguage.value == AppLanguage.EN
                )
                _quickManualEstimating.value = false
                _quickManualDateKey.value = null
                openMealEditorFromDraft(
                    draft = resolvedDraft,
                    dateKey = dateKey,
                    mealType = mealType,
                    existingMealId = null
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quick meal estimate timed out", e)
                _quickManualEstimating.value = false
                _quickManualError.value = if (_appLanguage.value == AppLanguage.EN) {
                    "Timed out. Please retry or tap Save Name Only."
                } else {
                    "AI 估算逾時，請重試或點選「先只存名稱」。"
                }
            } catch (e: CancellationException) {
                _quickManualEstimating.value = false
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick meal estimate failed (${e.javaClass.simpleName}): ${e.message}", e)
                _quickManualEstimating.value = false
                _quickManualError.value = formatAiError(
                    e = e,
                    isEn = _appLanguage.value == AppLanguage.EN,
                    fallbackZh = "估算失敗，請重試或點選「先只存名稱」。",
                    fallbackEn = "Estimation failed. Please retry or tap Save Name Only."
                )
            }
        }
    }

    fun openEditExistingMeal(meal: MealEntry) {
        val rawDraft = MealAnalysisDraft(
            title = meal.title,
            items = meal.items.ifEmpty {
                listOf(MealFoodItem(name = meal.title, portion = "1 份", nutrients = meal.totalNutrients))
            },
            confidence = meal.confidence,
            notes = meal.notes,
            restrictionAlerts = meal.restrictionAlerts,
            thumbnailPath = meal.thumbnailPath,
            detectedLanguage = meal.detectedLanguage,
            originalName = meal.originalName,
            appliedAdjustments = meal.appliedAdjustments
        )
        val (sanitized, wasInvalid) = NutritionCalculator.sanitizeDraftWeights(rawDraft)
        openMealEditorFromDraft(
            draft = sanitized,
            dateKey = meal.dateKey,
            mealType = meal.mealType,
            existingMealId = meal.id
        )
        val hasPositiveCalories = NutritionCalculator.sumItems(sanitized.items).caloriesKcal > 0.0
        val hasZeroBaseWeight = NutritionCalculator.sumItemBaseWeights(sanitized.items) <= 0.0
        if (hasPositiveCalories && (wasInvalid || hasZeroBaseWeight)) {
            estimateEditingMealWeights()
        }
    }

    fun dismissMealEditor() {
        _editingMealDraft.value = null
        _isEstimatingEditingWeights.value = false
    }

    fun estimateEditingMealWeights() {
        val pair = _editingMealDraft.value ?: return
        val (draft, existingId) = pair
        if (draft.items.isEmpty() || _isEstimatingEditingWeights.value) return
        viewModelScope.launch {
            _isEstimatingEditingWeights.value = true
            try {
                val weights = visionService.estimateItemWeights(draft.title.ifBlank { "餐點" }, draft.items)
                val updated = NutritionCalculator.assignBaselineWeights(draft, weights)
                _editingMealDraft.value = updated to existingId
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to estimate item weights", e)
                _toastMessage.emit(
                    if (_appLanguage.value == AppLanguage.EN) "Failed to estimate weight. Please try again."
                    else "重量估算失敗，請重試或手動拖拉設定基準"
                )
            } finally {
                _isEstimatingEditingWeights.value = false
            }
        }
    }

    fun updateEditingDraft(draft: MealAnalysisDraft) {
        val existingId = _editingMealDraft.value?.second
        _editingMealDraft.value = draft to existingId
    }

    fun updateEditingMeta(dateKey: String, mealType: MealType) {
        _editingMealDateKey.value = dateKey
        _editingMealType.value = mealType
    }

    fun commitEditingMeal(alsoSaveTemplate: Boolean = false) {
        val pair = _editingMealDraft.value ?: return
        val (draft, existingId) = pair
        val validItems = draft.items.filter { it.name.isNotBlank() || it.nutrients.caloriesKcal > 0.0 }
        val total = NutritionCalculator.sumItems(validItems)
        val mealTitle = draft.title.trim().ifBlank {
            validItems.firstOrNull()?.name?.ifBlank { "我的餐點" } ?: "我的餐點"
        }
        val dateKey = _editingMealDateKey.value
        val mealType = _editingMealType.value
        val meal = MealEntry(
            id = existingId ?: UUID.randomUUID().toString(),
            dateKey = dateKey,
            mealType = mealType,
            title = mealTitle,
            originalName = draft.originalName,
            detectedLanguage = draft.detectedLanguage,
            items = validItems,
            totalNutrients = total,
            confidence = draft.confidence,
            notes = draft.notes,
            restrictionAlerts = draft.restrictionAlerts,
            thumbnailPath = draft.thumbnailPath,
            appliedAdjustments = draft.appliedAdjustments
        )

        viewModelScope.launch {
            repository.saveMeal(meal, currentTargets.value)
            if (alsoSaveTemplate) {
                repository.saveTemplate(
                    MealTemplate(
                        title = meal.title,
                        mealType = meal.mealType,
                        originalName = meal.originalName,
                        items = meal.items,
                        totalNutrients = meal.totalNutrients,
                        notes = meal.notes
                    )
                )
            }
            _editingMealDraft.value = null
            if (_analyzeState.value is AnalyzeUiState.MealReady) {
                _analyzeState.value = AnalyzeUiState.Idle
                _selectedImageUri.value = null
                _analyzeNote.value = ""
            }
            _selectedDateKey.value = dateKey
            _toastMessage.emit(
                if (alsoSaveTemplate) s().toastSavedWithTemplate else s().toastSavedMeal(meal.title, dateKey)
            )
        }
    }

    fun addMenuDishToToday(dish: MenuDishSuggestion, saveBilingualHint: Boolean = true) {
        val draft = MealAnalysisDraft(
            title = dish.translatedName,
            items = listOf(
                MealFoodItem(
                    name = dish.translatedName,
                    originalName = dish.originalName,
                    portion = "1 份",
                    weightG = dish.estimatedWeightG,
                    nutrients = dish.estimatedNutrients,
                    baseWeightG = dish.estimatedWeightG,
                    baseNutrients = dish.estimatedNutrients
                )
            ),
            confidence = dish.confidence,
            notes = buildString {
                if (dish.description.isNotBlank()) append(dish.description)
                if (dish.recommendationReason.isNotBlank()) {
                    if (isNotEmpty()) append("\n")
                    append("${s().reasonPrefix}${dish.recommendationReason}")
                }
            },
            restrictionAlerts = listOfNotNull(dish.allergenOrRestrictionAlert.takeIf(String::isNotBlank)),
            detectedLanguage = dish.detectedLanguage,
            originalName = dish.originalName
        )
        if (saveBilingualHint && dish.originalName.isNotBlank()) {
            viewModelScope.launch {
                repository.saveCustomHint(
                    BilingualDishHint(
                        cuisine = dish.detectedLanguage.ifBlank { "外食菜單" },
                        language = dish.detectedLanguage.ifBlank { "自動偵測" },
                        originalName = dish.originalName,
                        translatedName = dish.translatedName,
                        note = dish.allergenOrRestrictionAlert.ifBlank { dish.description }
                    )
                )
            }
        }
        openMealEditorFromDraft(draft, dateKey = NutritionCalculator.todayKey())
    }

    fun saveDishHintFromMenu(dish: MenuDishSuggestion) {
        viewModelScope.launch {
            repository.saveCustomHint(
                BilingualDishHint(
                    cuisine = dish.detectedLanguage.ifBlank { "外食菜單" },
                    language = dish.detectedLanguage.ifBlank { "自動偵測" },
                    originalName = dish.originalName,
                    translatedName = dish.translatedName,
                    note = dish.allergenOrRestrictionAlert.ifBlank { dish.description }
                )
            )
            _toastMessage.emit(s().toastSavedDishHint(dish.translatedName))
        }
    }

    fun deleteMeal(meal: MealEntry) {
        viewModelScope.launch {
            repository.deleteMeal(meal)
            _toastMessage.emit(s().toastDeletedMeal(meal.title))
        }
    }

    fun copyYesterdayMeals(targetDateKey: String = _selectedDateKey.value) {
        viewModelScope.launch {
            val count = repository.copyYesterdayMealsTo(targetDateKey, currentTargets.value)
            if (count > 0) {
                _toastMessage.emit(s().toastCopiedYesterday(count))
            } else {
                _toastMessage.emit(s().toastNoYesterdayMeals)
            }
        }
    }

    fun saveMealAsTemplate(meal: MealEntry) {
        viewModelScope.launch {
            repository.saveTemplate(
                MealTemplate(
                    title = meal.title,
                    mealType = meal.mealType,
                    originalName = meal.originalName,
                    items = meal.items,
                    totalNutrients = meal.totalNutrients,
                    notes = meal.notes
                )
            )
            _toastMessage.emit(s().toastSavedTemplate(meal.title))
        }
    }

    fun applyTemplateToToday(template: MealTemplate) {
        val meal = MealEntry(
            dateKey = _selectedDateKey.value,
            mealType = template.mealType,
            title = template.title,
            originalName = template.originalName,
            items = template.items.map { it.copy(id = UUID.randomUUID().toString()) },
            totalNutrients = template.totalNutrients,
            confidence = ConfidenceLevel.HIGH,
            notes = template.notes.ifBlank { "由常用模板快速加入" }
        )
        viewModelScope.launch {
            repository.saveMeal(meal, currentTargets.value)
            _toastMessage.emit(s().toastAppliedTemplate(template.title, _selectedDateKey.value))
        }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch {
            repository.deleteTemplate(id)
            _toastMessage.emit(s().toastRemovedTemplate)
        }
    }

    fun deleteCustomHint(id: String) {
        viewModelScope.launch {
            repository.deleteCustomHint(id)
            _toastMessage.emit(s().toastRemovedHint)
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = repository.exportBackupJson()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                } ?: error("無法開啟匯出檔案")
                _lastBackupMs.value = repository.getLastBackupTimestamp()
            }.onSuccess {
                _toastMessage.emit(s().toastExportSuccess)
            }.onFailure { e ->
                Log.e(TAG, "Export failed", e)
                _toastMessage.emit("匯出失敗：${e.localizedMessage ?: "未知錯誤"}")
            }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                } ?: error("無法讀取備份檔案")
                repository.importBackupJson(raw)
            }.onSuccess { count ->
                _toastMessage.emit(s().toastImportSuccess(count))
            }.onFailure { e ->
                Log.e(TAG, "Import failed", e)
                _toastMessage.emit("匯入失敗：請確認檔案為有效 JSON 備份")
            }
        }
    }

    fun daysSinceLastBackup(): Int? {
        val last = _lastBackupMs.value
        if (last <= 0L) return null
        val diffMs = (System.currentTimeMillis() - last).coerceAtLeast(0L)
        return (diffMs / (1000L * 60 * 60 * 24)).toInt()
    }

    private fun formatAiError(
        e: Throwable,
        isEn: Boolean,
        fallbackZh: String,
        fallbackEn: String
    ): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        val causeDetail = e.cause?.localizedMessage?.trim()?.takeIf { it.isNotBlank() && it != raw }
        val isGenericUnknown = raw.contains("something unexpected happened", ignoreCase = true) ||
            raw.contains("unknown error", ignoreCase = true)
        if (isGenericUnknown) {
            val detailSuffix = if (causeDetail != null) " ($causeDetail)" else ""
            return if (isEn) {
                "AI service hit a temporary error$detailSuffix. Please retry or tap Save Name Only."
            } else {
                "AI 連線暫時發生錯誤$detailSuffix，請再試一次或先點「先只存名稱」。"
            }
        }
        return raw.ifBlank { if (isEn) fallbackEn else fallbackZh }
    }

    private fun defaultMealTypeNow(): MealType {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour < 10 -> MealType.BREAKFAST
            hour < 14 -> MealType.LUNCH
            hour < 17 -> MealType.SNACK
            else -> MealType.DINNER
        }
    }
}
