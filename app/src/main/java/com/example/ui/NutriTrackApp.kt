package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NutritionCalculator
import com.example.ui.components.MealEditorSheet
import com.example.ui.components.QuickManualMealSheet
import com.example.ui.screens.AnalyzeScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.TrendsAndTemplatesScreen

private fun AppTab.icon(selected: Boolean): ImageVector = when (this) {
    AppTab.TODAY -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.ANALYZE -> if (selected) Icons.Filled.CameraAlt else Icons.Outlined.CameraAlt
    AppTab.CALENDAR -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
    AppTab.TRENDS -> if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
    AppTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}

private fun AppTab.labelFor(s: AppStrings): String = when (this) {
    AppTab.TODAY -> s.tabToday
    AppTab.ANALYZE -> s.tabAnalyze
    AppTab.CALENDAR -> s.tabCalendar
    AppTab.TRENDS -> s.tabTrends
    AppTab.PROFILE -> s.tabProfile
}

@Composable
fun NutriTrackApp(viewModel: MainViewModel = viewModel()) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedDateKey.collectAsStateWithLifecycle()
    val calendarDateKey by viewModel.calendarDateKey.collectAsStateWithLifecycle()
    val analyzeMode by viewModel.analyzeMode.collectAsStateWithLifecycle()
    val selectedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()
    val analyzeNote by viewModel.analyzeNote.collectAsStateWithLifecycle()
    val analyzeState by viewModel.analyzeState.collectAsStateWithLifecycle()
    val savedProfile by viewModel.savedProfile.collectAsStateWithLifecycle()
    val effectiveProfile by viewModel.effectiveProfile.collectAsStateWithLifecycle()
    val currentTargets by viewModel.currentTargets.collectAsStateWithLifecycle()
    val allMeals by viewModel.allMeals.collectAsStateWithLifecycle()
    val allSnapshots by viewModel.allSnapshots.collectAsStateWithLifecycle()
    val templates by viewModel.templates.collectAsStateWithLifecycle()
    val dishHints by viewModel.dishHints.collectAsStateWithLifecycle()
    val trendDays by viewModel.trendDays.collectAsStateWithLifecycle()
    val trendReport by viewModel.trendReport.collectAsStateWithLifecycle()
    val editingPair by viewModel.editingMealDraft.collectAsStateWithLifecycle()
    val editingDateKey by viewModel.editingMealDateKey.collectAsStateWithLifecycle()
    val editingMealType by viewModel.editingMealType.collectAsStateWithLifecycle()
    val quickManualDateKey by viewModel.quickManualDateKey.collectAsStateWithLifecycle()
    val quickManualEstimating by viewModel.quickManualEstimating.collectAsStateWithLifecycle()
    val quickManualError by viewModel.quickManualError.collectAsStateWithLifecycle()
    val isEstimatingEditingWeights by viewModel.isEstimatingEditingWeights.collectAsStateWithLifecycle()
    val lastBackupMs by viewModel.lastBackupMs.collectAsStateWithLifecycle()

    val appStrings = remember(appLanguage) { stringsFor(appLanguage) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = currentTab != AppTab.TODAY && editingPair == null && quickManualDateKey == null) {
        viewModel.selectTab(AppTab.TODAY)
    }

    val daysSinceBackup = remember(lastBackupMs) { viewModel.daysSinceLastBackup() }
    val todayMeals = remember(allMeals, selectedDateKey) { allMeals.filter { it.dateKey == selectedDateKey } }
    val todayTarget = allSnapshots[selectedDateKey] ?: currentTargets
    val todayConsumed = remember(todayMeals) { NutritionCalculator.sumMeals(todayMeals) }
    val remainingKcal = (todayTarget.caloriesKcal - todayConsumed.caloriesKcal).toInt()

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                val labelText = tab.labelFor(appStrings)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(tab.icon(selected), contentDescription = labelText) },
                                    label = { Text(labelText, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                val labelText = tab.labelFor(appStrings)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(tab.icon(selected), contentDescription = labelText) },
                                    label = { Text(labelText) },
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (currentTab) {
                            AppTab.TODAY -> TodayScreen(
                                selectedDateKey = selectedDateKey,
                                meals = todayMeals,
                                target = todayTarget,
                                hasSavedProfile = savedProfile != null,
                                daysSinceBackup = daysSinceBackup,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onOpenAnalyze = { mode -> viewModel.openAnalyzeWithMode(mode) },
                                onManualEntry = { viewModel.openManualMealEditor(selectedDateKey) },
                                onCopyYesterday = { viewModel.copyYesterdayMeals(selectedDateKey) },
                                onEditMeal = { viewModel.openEditExistingMeal(it) },
                                onDeleteMeal = { viewModel.deleteMeal(it) },
                                onSaveTemplate = { viewModel.saveMealAsTemplate(it) },
                                onOpenProfile = { viewModel.selectTab(AppTab.PROFILE) }
                            )
                            AppTab.ANALYZE -> AnalyzeScreen(
                                mode = analyzeMode,
                                imageUri = selectedImageUri,
                                note = analyzeNote,
                                state = analyzeState,
                                remainingKcal = remainingKcal,
                                onModeChange = { viewModel.setAnalyzeMode(it) },
                                onImageSelected = { viewModel.setSelectedImageUri(it) },
                                onNoteChange = { viewModel.setAnalyzeNote(it) },
                                onAnalyze = { viewModel.runVisionAnalysis() },
                                onQuickAdjust = { viewModel.applyQuickAdjustmentToAnalysis(it) },
                                onScaleTotalWeight = { viewModel.scaleAnalysisToTotalWeight(it) },
                                onConfirmMealDraft = { viewModel.openMealEditorFromDraft(it) },
                                onAddMenuDish = { viewModel.addMenuDishToToday(it) },
                                onSaveDishHint = { viewModel.saveDishHintFromMenu(it) },
                                onManualFallback = { viewModel.openManualMealEditor(selectedDateKey) }
                            )
                            AppTab.CALENDAR -> CalendarScreen(
                                selectedDateKey = calendarDateKey,
                                allMeals = allMeals,
                                allSnapshots = allSnapshots,
                                fallbackTarget = currentTargets,
                                onSelectDate = { viewModel.setCalendarDate(it) },
                                onEditMeal = { viewModel.openEditExistingMeal(it) },
                                onDeleteMeal = { viewModel.deleteMeal(it) },
                                onAddMealForDate = { viewModel.openManualMealEditor(it) }
                            )
                            AppTab.TRENDS -> TrendsAndTemplatesScreen(
                                trendDays = trendDays,
                                report = trendReport,
                                templates = templates,
                                dishHints = dishHints,
                                onTrendDaysChange = { viewModel.setTrendDays(it) },
                                onCopyYesterday = { viewModel.copyYesterdayMeals(selectedDateKey) },
                                onApplyTemplate = { viewModel.applyTemplateToToday(it) },
                                onDeleteTemplate = { viewModel.deleteTemplate(it) },
                                onDeleteHint = { viewModel.deleteCustomHint(it) }
                            )
                            AppTab.PROFILE -> ProfileSettingsScreen(
                                currentProfile = effectiveProfile,
                                daysSinceBackup = daysSinceBackup,
                                onSaveProfile = { gender, age, height, weight, act, goal, rest, prefs ->
                                    viewModel.saveProfile(gender, age, height, weight, act, goal, rest, prefs)
                                },
                                onExportBackup = { viewModel.exportBackupToUri(it) },
                                onImportBackup = { viewModel.importBackupFromUri(it) }
                            )
                        }
                    }
                }
            }

            if (quickManualDateKey != null) {
                QuickManualMealSheet(
                    dateKey = quickManualDateKey!!,
                    initialMealType = viewModel.defaultMealTypeNowPublic(),
                    isEstimating = quickManualEstimating,
                    errorMessage = quickManualError,
                    onEstimateWithAi = { dish, type -> viewModel.estimateAndSaveQuickMeal(dish, type) },
                    onSaveNameOnly = { dish, type -> viewModel.saveQuickMealNameOnly(dish, type) },
                    onDismiss = { viewModel.dismissQuickManualSheet() }
                )
            }

            if (editingPair != null) {
                MealEditorSheet(
                    draft = editingPair!!.first,
                    dateKey = editingDateKey,
                    mealType = editingMealType,
                    isEditingExisting = editingPair!!.second != null,
                    isEstimatingWeights = isEstimatingEditingWeights,
                    onDraftChange = { viewModel.updateEditingDraft(it) },
                    onMetaChange = { dateKey, type -> viewModel.updateEditingMeta(dateKey, type) },
                    onEstimateWeightsWithAi = { viewModel.estimateEditingMealWeights() },
                    onSave = { saveTemplate -> viewModel.commitEditingMeal(alsoSaveTemplate = saveTemplate) },
                    onDismiss = { viewModel.dismissMealEditor() }
                )
            }
        }
    }
}
