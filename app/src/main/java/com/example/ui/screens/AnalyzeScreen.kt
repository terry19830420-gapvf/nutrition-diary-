package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ImageUtils
import com.example.data.MealAnalysisDraft
import com.example.data.MenuDishSuggestion
import com.example.data.NutritionCalculator
import com.example.data.QUICK_ADJUSTMENTS
import com.example.data.QuickAdjustment
import com.example.ui.AnalyzeMode
import com.example.ui.AnalyzeUiState
import com.example.ui.LocalAppStrings
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.EditorialCard
import com.example.ui.components.RestrictionAlertBanner
import com.example.ui.components.TotalWeightSliderCard
import com.example.ui.localizedTag
import kotlin.math.roundToInt

@Composable
fun AnalyzeScreen(
    mode: AnalyzeMode,
    imageUri: Uri?,
    note: String,
    state: AnalyzeUiState,
    remainingKcal: Int,
    onModeChange: (AnalyzeMode) -> Unit,
    onImageSelected: (Uri?) -> Unit,
    onNoteChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onQuickAdjust: (QuickAdjustment) -> Unit,
    onScaleTotalWeight: (Double) -> Unit,
    onConfirmMealDraft: (MealAnalysisDraft) -> Unit,
    onAddMenuDish: (MenuDishSuggestion) -> Unit,
    onSaveDishHint: (MenuDishSuggestion) -> Unit,
    onManualFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImageSelected(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            onImageSelected(pendingCameraUri)
        }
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
                    Text(
                        text = s.analyzeEyebrow,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = s.analyzeTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AnalyzeMode.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = AnalyzeMode.entries.size),
                            onClick = { onModeChange(item) },
                            selected = mode == item,
                            modifier = Modifier.testTag("analyze_mode_${item.name.lowercase()}")
                        ) {
                            Text(if (item == AnalyzeMode.MEAL) s.modeMeal else s.modeMenu, maxLines = 1)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (mode == AnalyzeMode.MEAL) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (mode == AnalyzeMode.MEAL) s.modeMealDesc else s.modeMenuDesc,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (mode == AnalyzeMode.MENU) {
                                Text(
                                    text = s.modeMenuRemainingHint(remainingKcal),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.size(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = if (mode == AnalyzeMode.MEAL) s.modeMealRes else s.modeMenuRes,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Image Preview / Hero Card
            item {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_analyze_hero)
                } else null
                EditorialCard {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 10f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (imageUri != null) {
                                AsyncImage(
                                    model = imageUri,
                                    contentDescription = "已選擇的分析照片",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                AsyncImage(
                                    model = R.drawable.img_analyze_hero,
                                    contentDescription = "均衡飲食餐點示意圖",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.28f)),
                                    contentAlignment = Alignment.BottomStart
                                ) {
                                    Text(
                                        text = if (mode == AnalyzeMode.MEAL) s.heroOverlayMeal else s.heroOverlayMenu,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val (uri, _) = ImageUtils.createCameraOutputUri(context)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("capture_camera_button")
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.cameraButton)
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pick_photo_button")
                            ) {
                                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.galleryButton)
                            }
                        }

                        OutlinedTextField(
                            value = note,
                            onValueChange = onNoteChange,
                            label = {
                                Text(if (mode == AnalyzeMode.MEAL) s.noteHintMeal else s.noteHintMenu)
                            },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("analyze_note_input")
                        )

                        Button(
                            onClick = onAnalyze,
                            enabled = imageUri != null && state !is AnalyzeUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("run_ai_analysis_button")
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(if (mode == AnalyzeMode.MEAL) s.startMealAnalysis else s.startMenuAnalysis)
                        }
                    }
                }
            }

            // State Output Area
            when (state) {
                is AnalyzeUiState.Idle -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(
                                onClick = onManualFallback,
                                modifier = Modifier.testTag("analyze_manual_fallback_idle")
                            ) {
                                Text(s.manualFallbackIdle)
                            }
                        }
                    }
                }
                is AnalyzeUiState.Loading -> {
                    item {
                        EditorialCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Text(state.message, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = s.analyzingSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                is AnalyzeUiState.Error -> {
                    item {
                        EditorialCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Text(s.analysisFailedTitle, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                                }
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onAnalyze,
                                        modifier = Modifier.testTag("retry_analysis_button")
                                    ) {
                                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(s.retry)
                                    }
                                    OutlinedButton(
                                        onClick = onManualFallback,
                                        modifier = Modifier.testTag("error_manual_fallback_button")
                                    ) {
                                        Text(s.switchToManual)
                                    }
                                }
                            }
                        }
                    }
                }
                is AnalyzeUiState.MealReady -> {
                    val draft = state.draft
                    val total = NutritionCalculator.sumItems(draft.items)
                    val totalWeightG = NutritionCalculator.sumItemWeights(draft.items)
                    val baseTotalWeightG = NutritionCalculator.sumItemBaseWeights(draft.items)
                    item {
                        EditorialCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(draft.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                                    ConfidenceBadge(draft.confidence)
                                }

                                if (draft.restrictionAlerts.isNotEmpty()) {
                                    RestrictionAlertBanner(alerts = draft.restrictionAlerts)
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${s.estTotalKcalPrefix}${total.caloriesKcal.roundToInt()} kcal",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            if (totalWeightG > 0.0) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                                                ) {
                                                    Text(
                                                        text = "~${totalWeightG.roundToInt()} ${s.weightUnitShort}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${s.protein} ${total.proteinG.roundToInt()}g · ${s.carbs} ${total.carbsG.roundToInt()}g · ${s.fat} ${total.fatG.roundToInt()}g · Na ${total.sodiumMg.roundToInt()}mg",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "${s.mineralIodineShort} ${total.iodineMcg.roundToInt()}mcg · ${s.mineralCopperShort} ${String.format(java.util.Locale.US, "%.1f", total.copperMg)}mg · ${s.mineralArsenicShort} ${String.format(java.util.Locale.US, "%.1f", total.arsenicMcg)}mcg · Ω-3 ${String.format(java.util.Locale.US, "%.1f", total.omega3G)}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                // Inline Total Weight (g) slider
                                TotalWeightSliderCard(
                                    currentTotalWeightG = totalWeightG,
                                    baseTotalWeightG = baseTotalWeightG,
                                    minBaselineG = NutritionCalculator.minimumMealWeightG(draft.items),
                                    onScaleToTotalWeight = onScaleTotalWeight
                                )

                                Text(s.quickAdjustTitle, style = MaterialTheme.typography.labelLarge)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    QUICK_ADJUSTMENTS.forEach { adj ->
                                        AssistChip(
                                            onClick = { onQuickAdjust(adj) },
                                            label = { Text(localizedTag(adj.label, s.language)) },
                                            modifier = Modifier.testTag("analysis_quick_adj_${adj.id}")
                                        )
                                    }
                                }

                                draft.items.forEach { item ->
                                    val weightLabel = if (item.weightG > 0.0) " · ~${item.weightG.roundToInt()}${s.weightUnitShort}" else ""
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${item.name} (${item.portion})$weightLabel", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Text("${item.nutrients.caloriesKcal.roundToInt()} kcal", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                    }
                                }

                                if (draft.notes.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        Text(
                                            text = "${s.analysisNotesPrefix}${draft.notes}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onConfirmMealDraft(draft) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("review_and_save_meal_button")
                                ) {
                                    Text(s.reviewAndSaveMeal)
                                }
                            }
                        }
                    }
                }
                is AnalyzeUiState.MenuReady -> {
                    val result = state.result
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Outlined.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                Column {
                                    Text(s.detectedLangTitle, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(result.detectedLanguagesSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }
                    result.dishes.forEach { dish ->
                        item(key = dish.id) {
                            MenuDishCard(
                                dish = dish,
                                onAddToToday = { onAddMenuDish(dish) },
                                onSaveHint = { onSaveDishHint(dish) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MenuDishCard(
    dish: MenuDishSuggestion,
    onAddToToday: () -> Unit,
    onSaveHint: () -> Unit
) {
    val s = LocalAppStrings.current
    val isRecommended = dish.recommendedRank != null
    EditorialCard(
        containerColor = if (isRecommended) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isRecommended) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondary
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(13.dp))
                                Text(s.recommendedTag(dish.recommendedRank), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondary)
                            }
                        }
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = dish.detectedLanguage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                ConfidenceBadge(dish.confidence)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(dish.translatedName, style = MaterialTheme.typography.titleMedium)
                    if (dish.originalName.isNotBlank()) {
                        Text(dish.originalName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                        Text(
                            text = "${dish.estimatedCaloriesMin}–${dish.estimatedCaloriesMax} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (dish.estimatedWeightG > 0.0) {
                        Text(
                            text = "~${dish.estimatedWeightG.roundToInt()} ${s.weightUnitShort}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (dish.description.isNotBlank()) {
                Text(dish.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (dish.recommendationReason.isNotBlank()) {
                Text(
                    text = "${s.reasonPrefix}${dish.recommendationReason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (dish.highlights.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    dish.highlights.forEach { hl ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = hl,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (dish.allergenOrRestrictionAlert.isNotBlank()) {
                RestrictionAlertBanner(alerts = listOf(dish.allergenOrRestrictionAlert))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSaveHint,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.saveBilingualButton, maxLines = 1)
                }
                Button(
                    onClick = onAddToToday,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_menu_dish_${dish.id}")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(s.addToTodayButton, maxLines = 1)
                }
            }
        }
    }
}
