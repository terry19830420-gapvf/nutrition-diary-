package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BilingualDishHint
import com.example.data.MealTemplate
import com.example.data.NutritionCalculator
import com.example.data.WeeklyTrendReport
import com.example.ui.LocalAppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.components.NutrientBreakdownTabs
import com.example.ui.displayLabel
import com.example.ui.localizedNutrientName
import com.example.ui.theme.OverTargetColor
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun TrendsAndTemplatesScreen(
    trendDays: Int,
    report: WeeklyTrendReport,
    templates: List<MealTemplate>,
    dishHints: List<BilingualDishHint>,
    onTrendDaysChange: (Int) -> Unit,
    onCopyYesterday: () -> Unit,
    onApplyTemplate: (MealTemplate) -> Unit,
    onDeleteTemplate: (String) -> Unit,
    onDeleteHint: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var subTab by remember { mutableIntStateOf(0) }
    var selectedCuisine by remember { mutableStateOf("ALL") }

    val cuisines = remember(dishHints) {
        listOf("ALL") + dishHints.map { it.cuisine }.distinct()
    }
    val filteredHints = remember(dishHints, selectedCuisine) {
        if (selectedCuisine == "ALL") dishHints else dishHints.filter { it.cuisine == selectedCuisine }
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
                Column {
                    Text(s.trendsEyebrow, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(s.trendsTitle, style = MaterialTheme.typography.headlineLarge)
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf(s.subtabTrends, s.subtabTemplates).forEachIndexed { idx, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                            onClick = { subTab = idx },
                            selected = subTab == idx,
                            modifier = Modifier.testTag("trends_subtab_$idx")
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            if (subTab == 0) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(7, 30).forEach { days ->
                            FilterChip(
                                selected = trendDays == days,
                                onClick = { onTrendDaysChange(days) },
                                label = { Text(s.rangeAvgLabel(days)) },
                                modifier = Modifier.testTag("trend_range_$days")
                            )
                        }
                    }
                }

                item {
                    EditorialCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.dailyKcalChartTitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = s.loggedDaysLabel(report.loggedDays, report.daysCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (report.loggedDays == 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = s.chartEmptyMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            } else {
                                DailyCaloriesChart(
                                    points = report.dailyCalories,
                                    targetKcal = report.averageTarget.caloriesKcal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                )
                                Text(
                                    text = s.chartLegend(
                                        report.averageTarget.caloriesKcal.roundToInt(),
                                        report.averageConsumed.caloriesKcal.roundToInt()
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditorialCard(
                            modifier = Modifier.weight(1.35f),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                    Text(s.topDeficitsTitle(trendDays), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                if (report.topDeficits.isEmpty()) {
                                    Text(s.deficitsEmptyMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else {
                                    report.topDeficits.forEachIndexed { idx, m ->
                                        Text(
                                            text = "${idx + 1}. ${localizedNutrientName(m.key, m.label, s.language)} (${m.percent}%)",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        EditorialCard(
                            modifier = Modifier.weight(1f),
                            containerColor = if (report.topExcess != null) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        Icons.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = if (report.topExcess != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(s.topExcessTitle, style = MaterialTheme.typography.labelLarge)
                                }
                                if (report.topExcess != null) {
                                    Text(
                                        text = "${localizedNutrientName(report.topExcess.key, report.topExcess.label, s.language)}\n${s.avgPrefix}${report.topExcess.percent}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                } else {
                                    Text(
                                        text = if (report.loggedDays == 0) s.excessEmptyMsg else s.noExcessMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Average Nutrient Breakdown
                if (report.loggedDays > 0) {
                    item {
                        NutrientBreakdownTabs(
                            consumed = report.averageConsumed,
                            target = report.averageTarget
                        )
                    }
                }
            } else {
                item {
                    EditorialCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.copyYesterdayCardTitle, style = MaterialTheme.typography.titleMedium)
                                Text(s.copyYesterdayCardSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Button(
                                onClick = onCopyYesterday,
                                modifier = Modifier.testTag("templates_copy_yesterday_button")
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(s.copyYesterdayBtn)
                            }
                        }
                    }
                }

                item {
                    Text(s.myTemplatesHeader(templates.size), style = MaterialTheme.typography.titleMedium)
                }

                if (templates.isEmpty()) {
                    item {
                        EditorialCard {
                            Text(
                                text = s.templatesEmptyMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(templates, key = { it.id }) { tmpl ->
                        EditorialCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tmpl.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${tmpl.mealType.displayLabel(s.language)} · ${tmpl.totalNutrients.caloriesKcal.roundToInt()} kcal · ${s.protein} ${tmpl.totalNutrients.proteinG.roundToInt()}g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onApplyTemplate(tmpl) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(s.joinBtn)
                                }
                                IconButton(onClick = { onDeleteTemplate(tmpl.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(s.bilingualLibraryTitle, style = MaterialTheme.typography.titleMedium)
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cuisines.forEach { c ->
                            FilterChip(
                                selected = selectedCuisine == c,
                                onClick = { selectedCuisine = c },
                                label = { Text(if (c == "ALL") s.allFilterLabel else c) }
                            )
                        }
                    }
                }

                items(filteredHints, key = { it.id }) { hint ->
                    EditorialCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                        Text(hint.language, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                    if (!hint.isBuiltIn) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                            Text(s.customSavedBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                                Text(hint.translatedName, style = MaterialTheme.typography.titleSmall)
                                Text(hint.originalName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text(hint.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!hint.isBuiltIn) {
                                IconButton(onClick = { onDeleteHint(hint.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DailyCaloriesChart(
    points: List<Pair<String, Double>>,
    targetKcal: Double,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val overColor = OverTargetColor
    val lineColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = modifier) {
        val count = points.size.coerceAtLeast(1)
        val maxVal = max(targetKcal * 1.25, (points.maxOfOrNull { it.second } ?: 100.0) * 1.15).coerceAtLeast(100.0)
        val gap = if (count > 14) 3.dp.toPx() else 8.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(4f)

        // Background track & bars
        points.forEachIndexed { idx, (_, kcal) ->
            val x = idx * (barWidth + gap)
            drawRoundRect(
                color = trackColor.copy(alpha = 0.4f),
                topLeft = Offset(x, 0f),
                size = Size(barWidth, size.height),
                cornerRadius = CornerRadius(6f, 6f)
            )
            if (kcal > 0.0) {
                val h = ((kcal / maxVal) * size.height).toFloat().coerceIn(4f, size.height)
                drawRoundRect(
                    color = if (kcal > targetKcal * 1.08) overColor else barColor,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(6f, 6f)
                )
            }
        }

        // Dashed target line
        val targetY = (size.height - (targetKcal / maxVal) * size.height).toFloat().coerceIn(0f, size.height)
        drawLine(
            color = lineColor,
            start = Offset(0f, targetY),
            end = Offset(size.width, targetY),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        )
    }
}
