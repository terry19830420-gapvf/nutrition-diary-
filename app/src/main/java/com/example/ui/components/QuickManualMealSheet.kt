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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.MealType
import com.example.ui.LocalAppStrings
import com.example.ui.displayLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickManualMealSheet(
    dateKey: String,
    initialMealType: MealType,
    isEstimating: Boolean,
    errorMessage: String?,
    onEstimateWithAi: (dishName: String, mealType: MealType) -> Unit,
    onSaveNameOnly: (dishName: String, mealType: MealType) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var dishName by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf(initialMealType) }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = { if (!isEstimating) onDismiss() },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(s.quickAddTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${s.quickAddSubtitle} ($dateKey)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !isEstimating,
                    modifier = Modifier.testTag("close_quick_manual_sheet")
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = s.close)
                }
            }

            OutlinedTextField(
                value = dishName,
                onValueChange = {
                    dishName = it
                    localError = null
                },
                label = { Text(s.quickAddFieldLabel) },
                placeholder = { Text(s.quickAddPlaceholder) },
                singleLine = true,
                enabled = !isEstimating,
                isError = localError != null,
                supportingText = {
                    Text(localError ?: s.quickAddWeightNote)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_manual_dish_input")
            )

            // Example chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = s.quickAddExamplesLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    s.quickAddExamples.forEach { example ->
                        AssistChip(
                            onClick = {
                                if (!isEstimating) {
                                    dishName = example
                                    localError = null
                                }
                            },
                            label = { Text(example) },
                            modifier = Modifier.testTag("quick_example_chip")
                        )
                    }
                }
            }

            // Meal type chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { type ->
                    FilterChip(
                        selected = type == mealType,
                        onClick = { if (!isEstimating) mealType = type },
                        label = { Text(type.displayLabel(s.language)) },
                        modifier = Modifier.testTag("quick_meal_type_${type.name.lowercase()}")
                    )
                }
            }

            if (isEstimating) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = s.quickAddAnalyzing,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val normalized = com.example.data.DishInputHelper.normalizeDishInput(dishName)
                        if (!com.example.data.DishInputHelper.isMeaningfulDishInput(normalized)) {
                            localError = s.quickAddErrorEmpty
                        } else {
                            onSaveNameOnly(normalized, mealType)
                        }
                    },
                    enabled = !isEstimating,
                    modifier = Modifier
                        .weight(0.85f)
                        .height(50.dp)
                        .testTag("quick_save_name_only_button")
                ) {
                    Text(s.quickAddSaveNameOnlyButton, maxLines = 1)
                }
                Button(
                    onClick = {
                        val normalized = com.example.data.DishInputHelper.normalizeDishInput(dishName)
                        if (!com.example.data.DishInputHelper.isMeaningfulDishInput(normalized)) {
                            localError = s.quickAddErrorEmpty
                        } else {
                            onEstimateWithAi(normalized, mealType)
                        }
                    },
                    enabled = !isEstimating,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("quick_ai_estimate_button")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(s.quickAddAiButton, maxLines = 1)
                }
            }
        }
    }
}
