package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MealEntry
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.ui.AnalyzeMode
import com.example.ui.AppLanguage
import com.example.ui.LocalAppStrings
import com.example.ui.components.CalorieRingGauge
import com.example.ui.components.EditorialCard
import com.example.ui.components.MacroPillColumn
import com.example.ui.components.MealEntryCard
import com.example.ui.components.NutrientBreakdownTabs
import com.example.ui.localizedNutrientName
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.FatColor
import com.example.ui.theme.ProteinColor
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun TodayScreen(
    selectedDateKey: String,
    meals: List<MealEntry>,
    target: Nutrients,
    hasSavedProfile: Boolean,
    daysSinceBackup: Int?,
    onToggleLanguage: () -> Unit,
    onOpenAnalyze: (AnalyzeMode) -> Unit,
    onManualEntry: () -> Unit,
    onCopyYesterday: () -> Unit,
    onEditMeal: (MealEntry) -> Unit,
    onDeleteMeal: (MealEntry) -> Unit,
    onSaveTemplate: (MealEntry) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val consumed = remember(meals) { NutritionCalculator.sumMeals(meals) }
    val gapHints = remember(consumed, target) { NutritionCalculator.buildGapHints(consumed, target, limit = 3) }
    val localDate = remember(selectedDateKey) { NutritionCalculator.parseDate(selectedDateKey) }
    val locale = if (s.language == AppLanguage.EN) Locale.ENGLISH else Locale.TRADITIONAL_CHINESE
    val weekday = localDate.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
    val dateHeader = if (s.language == AppLanguage.EN) {
        "${localDate.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)} ${localDate.dayOfMonth} · $weekday"
    } else {
        "${localDate.monthValue}月${localDate.dayOfMonth}日 · $weekday"
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateHeader,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.todayTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Prominent 中 / EN language switcher
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onToggleLanguage)
                                .testTag("language_toggle_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Language,
                                    contentDescription = "Switch Language 中/EN",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = s.language.toggleLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenProfile)
                                .testTag("today_profile_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = if (hasSavedProfile) s.adjustGoals else s.setupProfile,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (daysSinceBackup == null || daysSinceBackup >= 7) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenProfile)
                            .testTag("today_backup_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (daysSinceBackup == null) s.backupNeverBanner else s.backupDaysBanner(daysSinceBackup),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = s.goText,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Hero Calorie Card
            item {
                EditorialCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CalorieRingGauge(
                            consumedKcal = consumed.caloriesKcal,
                            targetKcal = target.caloriesKcal
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MacroPillColumn(
                                label = s.protein,
                                valueG = consumed.proteinG,
                                targetG = target.proteinG,
                                accent = ProteinColor,
                                modifier = Modifier.weight(1f)
                            )
                            MacroPillColumn(
                                label = s.carbs,
                                valueG = consumed.carbsG,
                                targetG = target.carbsG,
                                accent = CarbsColor,
                                modifier = Modifier.weight(1f)
                            )
                            MacroPillColumn(
                                label = s.fat,
                                valueG = consumed.fatG,
                                targetG = target.fatG,
                                accent = FatColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (gapHints.isNotEmpty() && meals.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${s.gapHintPrefix}${gapHints.joinToString(", ") { "${localizedNutrientName(it.key, it.label, s.language)}(${it.percent}%)" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Outlined.CameraAlt,
                        label = s.actionScanMeal,
                        isPrimary = true,
                        onClick = { onOpenAnalyze(AnalyzeMode.MEAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_scan_meal")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.MenuBook,
                        label = s.actionScanMenu,
                        isPrimary = false,
                        onClick = { onOpenAnalyze(AnalyzeMode.MENU) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_scan_menu")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.ContentCopy,
                        label = s.actionCopyYesterday,
                        isPrimary = false,
                        onClick = onCopyYesterday,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_copy_yesterday")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.Add,
                        label = s.actionManualAdd,
                        isPrimary = false,
                        onClick = onManualEntry,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_manual_add")
                    )
                }
            }

            // Nutrient Tabs (Macros / Vitamins / Minerals incl. Iodine, Copper, Arsenic / Omega)
            item {
                NutrientBreakdownTabs(consumed = consumed, target = target)
            }

            // Meals section header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.todayMealsHeader(meals.size),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onManualEntry,
                        modifier = Modifier.testTag("today_add_meal_text_button")
                    ) {
                        Text(s.addMealInline)
                    }
                }
            }

            if (meals.isEmpty()) {
                item {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_empty_meals)
                    } else null
                    EditorialCard(containerColor = MaterialTheme.colorScheme.surface) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_meals,
                                contentDescription = s.emptyTodayTitle,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = s.emptyTodayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = s.emptyTodayBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onOpenAnalyze(AnalyzeMode.MEAL) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("empty_state_scan_button")
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.emptyTodayCta)
                            }
                        }
                    }
                }
            } else {
                items(meals, key = { it.id }) { meal ->
                    MealEntryCard(
                        meal = meal,
                        onEdit = { onEditMeal(meal) },
                        onDelete = { onDeleteMeal(meal) },
                        onSaveTemplate = { onSaveTemplate(meal) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = if (isPrimary) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}
