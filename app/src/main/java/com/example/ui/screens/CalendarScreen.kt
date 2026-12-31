package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MealEntry
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.ui.LocalAppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.MealEntryCard
import com.example.ui.components.NutrientBreakdownTabs
import com.example.ui.localizedNutrientName
import com.example.ui.theme.GoodTargetColor
import com.example.ui.theme.OverTargetColor
import java.time.YearMonth
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    selectedDateKey: String,
    allMeals: List<MealEntry>,
    allSnapshots: Map<String, Nutrients>,
    fallbackTarget: Nutrients,
    onSelectDate: (String) -> Unit,
    onEditMeal: (MealEntry) -> Unit,
    onDeleteMeal: (MealEntry) -> Unit,
    onAddMealForDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val selectedDate = remember(selectedDateKey) { NutritionCalculator.parseDate(selectedDateKey) }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }
    val mealsByDate = remember(allMeals) { allMeals.groupBy { it.dateKey } }
    val selectedDayMeals = remember(mealsByDate, selectedDateKey) { mealsByDate[selectedDateKey].orEmpty() }
    val dayTarget = allSnapshots[selectedDateKey] ?: fallbackTarget
    val dayConsumed = remember(selectedDayMeals) { NutritionCalculator.sumMeals(selectedDayMeals) }
    val hasLockedSnapshot = allSnapshots.containsKey(selectedDateKey)
    val gapHints = remember(dayConsumed, dayTarget) { NutritionCalculator.buildGapHints(dayConsumed, dayTarget, limit = 3) }

    val weekDays = s.weekDays
    val firstOfMonth = visibleMonth.atDay(1)
    val leadingBlanks = (firstOfMonth.dayOfWeek.value - 1) // Monday = 0
    val daysInMonth = visibleMonth.lengthOfMonth()
    val totalCells = ((leadingBlanks + daysInMonth + 6) / 7) * 7
    val todayKey = NutritionCalculator.todayKey()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(s.calendarEyebrow, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(s.calendarTitle, style = MaterialTheme.typography.headlineLarge)
                }
            }

            item {
                EditorialCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { visibleMonth = visibleMonth.minusMonths(1) },
                                modifier = Modifier.testTag("calendar_prev_month")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = s.prevMonthCd)
                            }
                            Text(
                                text = s.yearMonthFmt(visibleMonth.year, visibleMonth.monthValue),
                                style = MaterialTheme.typography.titleLarge
                            )
                            IconButton(
                                onClick = { visibleMonth = visibleMonth.plusMonths(1) },
                                modifier = Modifier.testTag("calendar_next_month")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = s.nextMonthCd)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth()) {
                            weekDays.forEach { d ->
                                Text(
                                    text = d,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val rows = totalCells / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - leadingBlanks + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val date = visibleMonth.atDay(dayNum)
                                        val key = NutritionCalculator.formatDateKey(date)
                                        val dayMeals = mealsByDate[key].orEmpty()
                                        val dayKcal = NutritionCalculator.sumMeals(dayMeals).caloriesKcal
                                        val dayGoal = (allSnapshots[key] ?: fallbackTarget).caloriesKcal
                                        val isSelected = key == selectedDateKey
                                        val isToday = key == todayKey
                                        val statusColor = when {
                                            dayMeals.isEmpty() -> null
                                            dayKcal > dayGoal * 1.1 -> OverTargetColor
                                            else -> GoodTargetColor
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        else -> androidx.compose.ui.graphics.Color.Transparent
                                                    }
                                                )
                                                .then(
                                                    if (isToday && !isSelected) Modifier.border(
                                                        1.5.dp,
                                                        MaterialTheme.colorScheme.primary,
                                                        RoundedCornerShape(12.dp)
                                                    ) else Modifier
                                                )
                                                .clickable { onSelectDate(key) }
                                                .testTag("calendar_day_$key"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                if (statusColor != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                                else statusColor
                                                            )
                                                    )
                                                } else {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(GoodTargetColor))
                            Spacer(Modifier.size(4.dp))
                            Text(s.legendOnTrack, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.size(16.dp))
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(OverTargetColor))
                            Spacer(Modifier.size(4.dp))
                            Text(s.legendOver, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                EditorialCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(selectedDateKey, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = if (hasLockedSnapshot) s.snapshotLockedNote else s.snapshotFallbackNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${dayConsumed.caloriesKcal.roundToInt()} / ${dayTarget.caloriesKcal.roundToInt()} kcal",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        if (selectedDayMeals.isNotEmpty() && gapHints.isNotEmpty()) {
                            Text(
                                text = "${s.calendarGapPrefix}${gapHints.joinToString(", ") { "${localizedNutrientName(it.key, it.label, s.language)}(${it.percent}%)" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (selectedDayMeals.isNotEmpty()) {
                item {
                    NutrientBreakdownTabs(consumed = dayConsumed, target = dayTarget)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.dayMealsHeader(selectedDayMeals.size), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { onAddMealForDate(selectedDateKey) }) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(s.addBackfillMeal)
                    }
                }
            }

            if (selectedDayMeals.isEmpty()) {
                item {
                    EditorialCard {
                        Text(
                            text = s.emptyDayText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(selectedDayMeals, key = { it.id }) { meal ->
                    MealEntryCard(
                        meal = meal,
                        onEdit = { onEditMeal(meal) },
                        onDelete = { onDeleteMeal(meal) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
