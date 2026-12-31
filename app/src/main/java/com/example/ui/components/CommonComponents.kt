package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ConfidenceLevel
import com.example.data.MealEntry
import com.example.data.NutrientCategory
import com.example.data.NutrientMetric
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.ui.LocalAppStrings
import com.example.ui.displayLabel
import com.example.ui.localizedNutrientName
import com.example.ui.theme.CarbsColor
import com.example.ui.theme.FatColor
import com.example.ui.theme.GoodTargetColor
import com.example.ui.theme.MineralColor
import com.example.ui.theme.Omega3Color
import com.example.ui.theme.Omega6Color
import com.example.ui.theme.Omega9Color
import com.example.ui.theme.OverTargetColor
import com.example.ui.theme.ProteinColor
import com.example.ui.theme.VitaminColor
import java.io.File
import kotlin.math.roundToInt

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
fun CalorieRingGauge(
    consumedKcal: Double,
    targetKcal: Double,
    modifier: Modifier = Modifier
) {
    val ratio = if (targetKcal <= 0.0) 0f else (consumedKcal / targetKcal).toFloat().coerceIn(0f, 1.35f)
    val animatedProgress by animateFloatAsState(
        targetValue = ratio.coerceAtMost(1f),
        animationSpec = tween(durationMillis = 600),
        label = "calorie_arc"
    )
    val isOver = consumedKcal > targetKcal && targetKcal > 0
    val ringColor by animateColorAsState(
        targetValue = if (isOver) OverTargetColor else MaterialTheme.colorScheme.primary,
        label = "calorie_color"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val remaining = (targetKcal - consumedKcal).roundToInt()

    val s = LocalAppStrings.current
    Box(
        modifier = modifier.size(168.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(168.dp)) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = 140f,
                    sweepAngle = 260f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (remaining >= 0) s.remainingKcal else s.overKcal,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${kotlin.math.abs(remaining)}",
                style = MaterialTheme.typography.displayMedium,
                color = if (isOver) OverTargetColor else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${consumedKcal.roundToInt()} / ${targetKcal.roundToInt()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun MacroPillColumn(
    label: String,
    valueG: Double,
    targetG: Double,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val ratio = if (targetG <= 0.0) 0f else (valueG / targetG).toFloat().coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${valueG.roundToInt()}g",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${s.targetPrefix} ${targetG.roundToInt()}g",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
    }
}

@Composable
fun NutrientBreakdownTabs(
    consumed: Nutrients,
    target: Nutrients,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var activeCategory by remember { mutableStateOf(NutrientCategory.MACRO) }
    val allMetrics = remember(consumed, target) { NutritionCalculator.buildMetrics(consumed, target) }
    val filtered = remember(allMetrics, activeCategory) {
        allMetrics.filter { it.category == activeCategory }
    }

    EditorialCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.nutrientBreakdownTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = s.estimatedRefBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NutrientCategory.entries.forEach { category ->
                    val selected = category == activeCategory
                    FilterChip(
                        selected = selected,
                        onClick = { activeCategory = category },
                        label = { Text(category.displayLabel(s.language), style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("nutrient_tab_${category.name.lowercase()}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEach { metric ->
                    NutrientProgressRow(metric = metric)
                }
            }
        }
    }
}

@Composable
fun NutrientProgressRow(metric: NutrientMetric) {
    val ratioClamped = metric.ratio.toFloat().coerceIn(0f, 1f)
    val animated by animateFloatAsState(targetValue = ratioClamped, label = "nutrient_bar")
    val barColor = when {
        metric.isUpperLimit && metric.ratio > 1.0 -> OverTargetColor
        !metric.isUpperLimit && metric.ratio >= 0.8 -> GoodTargetColor
        metric.key == "protein" -> ProteinColor
        metric.key == "carbs" -> CarbsColor
        metric.key == "fat" -> FatColor
        metric.key == "omega3" -> Omega3Color
        metric.key == "omega6" -> Omega6Color
        metric.key == "omega9" -> Omega9Color
        metric.category == NutrientCategory.VITAMIN -> VitaminColor
        metric.category == NutrientCategory.MINERAL -> MineralColor
        else -> MaterialTheme.colorScheme.primary
    }

    val s = LocalAppStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = localizedNutrientName(metric.key, metric.label, s.language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${NutritionCalculator.formatValue(metric.value, metric.unit)} / ${NutritionCalculator.formatValue(metric.target, metric.unit)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = barColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${metric.percent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = barColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
fun ConfidenceBadge(level: ConfidenceLevel) {
    val bg = when (level) {
        ConfidenceLevel.HIGH -> MaterialTheme.colorScheme.primaryContainer
        ConfidenceLevel.MEDIUM -> MaterialTheme.colorScheme.tertiaryContainer
        ConfidenceLevel.LOW -> MaterialTheme.colorScheme.errorContainer
    }
    val fg = when (level) {
        ConfidenceLevel.HIGH -> MaterialTheme.colorScheme.onPrimaryContainer
        ConfidenceLevel.MEDIUM -> MaterialTheme.colorScheme.onTertiaryContainer
        ConfidenceLevel.LOW -> MaterialTheme.colorScheme.onErrorContainer
    }
    val s = LocalAppStrings.current
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = "${s.confidencePrefix}${level.displayLabel(s.language)}",
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun RestrictionAlertBanner(alerts: List<String>, modifier: Modifier = Modifier) {
    if (alerts.isEmpty()) return
    val s = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = s.alertBannerTitle,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = s.alertBannerTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                alerts.forEach { alert ->
                    Text(
                        text = "• $alert",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
fun MealEntryCard(
    meal: MealEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onSaveTemplate: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    EditorialCard(
        modifier = modifier
            .clickable(onClick = onEdit)
            .testTag("meal_entry_card_${meal.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val thumbFile = meal.thumbnailPath?.let { File(it) }?.takeIf(File::exists)
                if (thumbFile != null) {
                    AsyncImage(
                        model = thumbFile,
                        contentDescription = meal.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = meal.mealType.displayLabel(s.language).take(1),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = meal.mealType.displayLabel(s.language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (meal.totalWeightG > 0.0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = "~${meal.totalWeightG.roundToInt()}${s.weightUnitShort}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (meal.detectedLanguage.isNotBlank() && meal.detectedLanguage != "無文字") {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = meal.detectedLanguage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = meal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (meal.originalName.isNotBlank() && meal.originalName != meal.title) {
                        Text(
                            text = meal.originalName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${s.protein} ${meal.totalNutrients.proteinG.roundToInt()}g · ${s.carbs} ${meal.totalNutrients.carbsG.roundToInt()}g · ${s.fat} ${meal.totalNutrients.fatG.roundToInt()}g",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${meal.totalNutrients.caloriesKcal.roundToInt()}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.kcalUnit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (meal.restrictionAlerts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                RestrictionAlertBanner(alerts = meal.restrictionAlerts)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ConfidenceBadge(level = meal.confidence)
                Row {
                    if (onSaveTemplate != null) {
                        IconButton(
                            onClick = onSaveTemplate,
                            modifier = Modifier.testTag("save_template_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkAdd,
                                contentDescription = s.saveAsTemplateCd,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_meal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = s.editMealCd,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_meal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = s.deleteMealCd,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TotalWeightSliderCard(
    currentTotalWeightG: Double,
    baseTotalWeightG: Double,
    onScaleToTotalWeight: (Double) -> Unit,
    minBaselineG: Double = 50.0,
    onSetBaselineWeight: ((Double) -> Unit)? = null,
    onEstimateWeightsWithAi: (() -> Unit)? = null,
    isEstimatingWeights: Boolean = false,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Scale,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = s.totalWeightLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (baseTotalWeightG > 0.0) {
                    val ratio = currentTotalWeightG / baseTotalWeightG
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${currentTotalWeightG.roundToInt()} ${s.weightUnitShort}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${String.format(java.util.Locale.US, "%.2f", ratio).trimEnd('0').trimEnd('.')}x",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (isEstimatingWeights) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.estimatingWeightMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (baseTotalWeightG > 0.0) {
                val ratio = (currentTotalWeightG / baseTotalWeightG).toFloat()
                val minRatio = 0.2f
                val maxRatio = maxOf(2.5f, ratio.coerceAtMost(5.0f))
                val sliderValue = ratio.coerceIn(minRatio, maxRatio)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.originalEstWeightFmt(baseTotalWeightG.roundToInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (kotlin.math.abs(ratio - 1.0f) > 0.015f) {
                            TextButton(
                                onClick = { onScaleToTotalWeight(baseTotalWeightG) },
                                modifier = Modifier.testTag("weight_slider_reset_button")
                            ) {
                                Text(s.resetWeightBtn, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        if (onEstimateWeightsWithAi != null) {
                            TextButton(
                                onClick = onEstimateWeightsWithAi,
                                modifier = Modifier.testTag("ai_reestimate_weight_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(s.aiEstimateWeightBtn, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Slider(
                    value = sliderValue,
                    onValueChange = { newRatio ->
                        val snapped = (kotlin.math.round(newRatio * 20f) / 20f).coerceIn(minRatio, maxRatio)
                        onScaleToTotalWeight(baseTotalWeightG * snapped.toDouble())
                    },
                    valueRange = minRatio..maxRatio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = s.sliderWeightCd }
                        .testTag("total_weight_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${(baseTotalWeightG * minRatio).roundToInt()}${s.weightUnitShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "1.0x · ${baseTotalWeightG.roundToInt()}${s.weightUnitShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${(baseTotalWeightG * maxRatio).roundToInt()}${s.weightUnitShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = s.weightEditHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val safeMin = (kotlin.math.ceil(minBaselineG / 50.0) * 50.0).coerceAtLeast(50.0).toFloat()
                val safeMax = maxOf(1500f, (safeMin * 2.5f).coerceAtMost(3000f))
                val defaultPending = maxOf(400f, safeMin * 1.5f).coerceIn(safeMin, safeMax)
                var pendingBaselineG by remember(safeMin, safeMax) { mutableFloatStateOf(defaultPending) }
                Text(
                    text = s.missingWeightMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pendingBaselineG.roundToInt()} ${s.weightUnitShort}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (onEstimateWeightsWithAi != null) {
                        Button(
                            onClick = onEstimateWeightsWithAi,
                            modifier = Modifier.testTag("ai_estimate_weight_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(s.aiEstimateWeightBtn, maxLines = 1)
                        }
                    }
                }
                if (onSetBaselineWeight != null) {
                    Slider(
                        value = pendingBaselineG.coerceIn(safeMin, safeMax),
                        onValueChange = { pendingBaselineG = it },
                        valueRange = safeMin..safeMax,
                        steps = (((safeMax - safeMin) / 50f).roundToInt() - 1).coerceAtLeast(0),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = s.sliderWeightCd }
                            .testTag("baseline_weight_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${safeMin.roundToInt()}${s.weightUnitShort}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(
                            onClick = { onSetBaselineWeight(pendingBaselineG.toDouble()) },
                            modifier = Modifier.testTag("apply_baseline_weight_button")
                        ) {
                            Text("${s.applyBaselineWeightBtn} (${pendingBaselineG.roundToInt()}g)", maxLines = 1)
                        }
                        Text("${safeMax.roundToInt()}${s.weightUnitShort}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
