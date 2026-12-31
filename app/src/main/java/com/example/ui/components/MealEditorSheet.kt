package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.width
import com.example.data.MealAnalysisDraft
import com.example.data.MealFoodItem
import com.example.data.MealType
import com.example.data.Nutrients
import com.example.data.NutritionCalculator
import com.example.data.QUICK_ADJUSTMENTS
import com.example.ui.LocalAppStrings
import com.example.ui.displayLabel
import com.example.ui.localizedTag
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealEditorSheet(
    draft: MealAnalysisDraft,
    dateKey: String,
    mealType: MealType,
    isEditingExisting: Boolean,
    isEstimatingWeights: Boolean = false,
    onDraftChange: (MealAnalysisDraft) -> Unit,
    onMetaChange: (String, MealType) -> Unit,
    onEstimateWeightsWithAi: () -> Unit = {},
    onSave: (alsoSaveTemplate: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val total = NutritionCalculator.sumItems(draft.items)
    val totalWeightG = NutritionCalculator.sumItemWeights(draft.items)
    val baseTotalWeightG = NutritionCalculator.sumItemBaseWeights(draft.items)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditingExisting) s.editorTitleEdit else s.editorTitleConfirm,
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_meal_editor")) {
                    Icon(Icons.Outlined.Close, contentDescription = s.close)
                }
            }

            if (draft.restrictionAlerts.isNotEmpty()) {
                RestrictionAlertBanner(alerts = draft.restrictionAlerts)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(s.estTotalKcalPrefix.trimEnd('：', ':', ' '), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("${total.caloriesKcal.roundToInt()} kcal", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        if (totalWeightG > 0.0) {
                            Text("~${totalWeightG.roundToInt()} ${s.weightUnitShort}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${s.protein} ${total.proteinG.roundToInt()}g · ${s.carbs} ${total.carbsG.roundToInt()}g · ${s.fat} ${total.fatG.roundToInt()}g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("${s.mineralIodineShort} ${total.iodineMcg.roundToInt()}mcg · ${s.mineralCopperShort} ${String.format(java.util.Locale.US, "%.1f", total.copperMg)}mg · ${s.mineralArsenicShort} ${String.format(java.util.Locale.US, "%.1f", total.arsenicMcg)}mcg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }

            // Total Meal Weight Slider (proportional nutrient rescaling)
            TotalWeightSliderCard(
                currentTotalWeightG = totalWeightG,
                baseTotalWeightG = baseTotalWeightG,
                minBaselineG = NutritionCalculator.minimumMealWeightG(draft.items),
                onScaleToTotalWeight = { newTotalG ->
                    onDraftChange(NutritionCalculator.scaleDraftToTotalWeight(draft, newTotalG))
                },
                onSetBaselineWeight = { baselineG ->
                    onDraftChange(NutritionCalculator.setUniformBaselineWeight(draft, baselineG))
                },
                onEstimateWeightsWithAi = onEstimateWeightsWithAi,
                isEstimatingWeights = isEstimatingWeights
            )

            OutlinedTextField(
                value = draft.title,
                onValueChange = { onDraftChange(draft.copy(title = it)) },
                label = { Text(s.mealNameLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("meal_editor_title_input")
            )

            if (draft.originalName.isNotBlank()) {
                Text(
                    text = "${s.originalNamePrefix}${draft.originalName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { type ->
                    FilterChip(
                        selected = type == mealType,
                        onClick = { onMetaChange(dateKey, type) },
                        label = { Text(type.displayLabel(s.language)) },
                        modifier = Modifier.testTag("meal_type_chip_${type.name.lowercase()}")
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = s.quickAdjustTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_ADJUSTMENTS.forEach { adj ->
                        AssistChip(
                            onClick = {
                                onDraftChange(NutritionCalculator.applyQuickAdjustment(draft, adj))
                            },
                            label = { Text(localizedTag(adj.label, s.language)) },
                            modifier = Modifier.testTag("editor_quick_adj_${adj.id}")
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.itemsHeader(draft.items.size), style = MaterialTheme.typography.titleMedium)
                TextButton(
                    onClick = {
                        onDraftChange(
                            draft.copy(
                                items = draft.items + MealFoodItem(
                                    name = "",
                                    portion = "1",
                                    weightG = 100.0,
                                    nutrients = Nutrients(caloriesKcal = 100.0),
                                    baseWeightG = 100.0,
                                    baseNutrients = Nutrients(caloriesKcal = 100.0)
                                )
                            )
                        )
                    },
                    modifier = Modifier.testTag("add_food_item_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.addItemBtn)
                }
            }

            draft.items.forEachIndexed { index, item ->
                androidx.compose.runtime.key(item.id) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = item.name,
                                onValueChange = { newName ->
                                    val updated = draft.items.toMutableList()
                                    updated[index] = item.copy(name = newName)
                                    onDraftChange(draft.copy(items = updated))
                                },
                                label = { Text(s.ingredientLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            NumericField(
                                label = s.itemWeightLabel,
                                value = item.weightG,
                                modifier = Modifier
                                    .width(102.dp)
                                    .testTag("editor_item_weight_$index")
                            ) { newWeight ->
                                val updated = draft.items.toMutableList()
                                updated[index] = item.scaledToWeight(newWeight)
                                onDraftChange(draft.copy(items = updated))
                            }
                            IconButton(
                                onClick = {
                                    val updated = draft.items.toMutableList()
                                    updated.removeAt(index)
                                    onDraftChange(draft.copy(items = updated))
                                }
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = s.removeItemCd, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumericField(
                                label = s.editorKcalLabel,
                                value = item.nutrients.caloriesKcal,
                                modifier = Modifier.weight(1f)
                            ) { v ->
                                val updated = draft.items.toMutableList()
                                updated[index] = item.withEditedNutrients(item.nutrients.copy(caloriesKcal = v))
                                onDraftChange(draft.copy(items = updated))
                            }
                            NumericField(
                                label = s.editorProteinLabel,
                                value = item.nutrients.proteinG,
                                modifier = Modifier.weight(1f)
                            ) { v ->
                                val updated = draft.items.toMutableList()
                                updated[index] = item.withEditedNutrients(item.nutrients.copy(proteinG = v))
                                onDraftChange(draft.copy(items = updated))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumericField(
                                label = s.editorCarbsLabel,
                                value = item.nutrients.carbsG,
                                modifier = Modifier.weight(1f)
                            ) { v ->
                                val updated = draft.items.toMutableList()
                                updated[index] = item.withEditedNutrients(item.nutrients.copy(carbsG = v))
                                onDraftChange(draft.copy(items = updated))
                            }
                            NumericField(
                                label = s.editorFatLabel,
                                value = item.nutrients.fatG,
                                modifier = Modifier.weight(1f)
                            ) { v ->
                                val updated = draft.items.toMutableList()
                                updated[index] = item.withEditedNutrients(item.nutrients.copy(fatG = v))
                                onDraftChange(draft.copy(items = updated))
                            }
                        }
                    }
                }
                }
            }

            OutlinedTextField(
                value = draft.notes,
                onValueChange = { onDraftChange(draft.copy(notes = it)) },
                label = { Text(s.notesFieldLabel) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onSave(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_meal_and_template_button")
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.savePlusTemplateBtn, maxLines = 1)
                }
                Button(
                    onClick = { onSave(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_save_meal_button")
                ) {
                    Text(if (isEditingExisting) s.updateRecordBtn else s.confirmSaveBtn, maxLines = 1)
                }
            }
        }
    }
}

private fun formatCleanNumber(value: Double): String =
    when {
        value == 0.0 -> ""
        kotlin.math.abs(value - value.roundToInt().toDouble()) < 0.05 -> value.roundToInt().toString()
        else -> String.format(java.util.Locale.US, "%.1f", value)
    }

@Composable
private fun NumericField(
    label: String,
    value: Double,
    modifier: Modifier = Modifier,
    onChange: (Double) -> Unit
) {
    var text by remember { mutableStateOf(formatCleanNumber(value)) }
    LaunchedEffect(value) {
        val currentParsed = text.toDoubleOrNull()
        if (currentParsed == null || kotlin.math.abs(currentParsed - value) > 0.05) {
            text = formatCleanNumber(value)
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = { raw ->
            if (raw.isEmpty() || raw.matches(Regex("^\\d*\\.?\\d*$"))) {
                text = raw
                val parsed = raw.toDoubleOrNull()
                if (parsed != null) {
                    onChange(parsed)
                } else if (raw.isEmpty()) {
                    onChange(0.0)
                }
            }
        },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}
