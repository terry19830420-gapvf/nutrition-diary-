package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.ActivityLevel
import com.example.data.DEFAULT_PREFERENCES
import com.example.data.DEFAULT_RESTRICTIONS
import com.example.data.DietGoal
import com.example.data.Gender
import com.example.data.NutritionCalculator
import com.example.data.UserProfile
import com.example.ui.LocalAppStrings
import com.example.ui.components.EditorialCard
import com.example.ui.displayDesc
import com.example.ui.displayLabel
import com.example.ui.localizedTag
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    currentProfile: UserProfile,
    daysSinceBackup: Int?,
    onSaveProfile: (
        Gender, Int, Double, Double, ActivityLevel, DietGoal, List<String>, List<String>
    ) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var gender by remember { mutableStateOf(currentProfile.gender) }
    var ageText by remember { mutableStateOf(currentProfile.age.toString()) }
    var heightText by remember { mutableStateOf(currentProfile.heightCm.roundToInt().toString()) }
    var weightText by remember { mutableStateOf(currentProfile.weightKg.roundToInt().toString()) }
    var activityLevel by remember { mutableStateOf(currentProfile.activityLevel) }
    var goal by remember { mutableStateOf(currentProfile.goal) }
    var restrictions by remember { mutableStateOf(currentProfile.restrictions.toSet()) }
    var preferences by remember { mutableStateOf(currentProfile.preferences.toSet()) }

    LaunchedEffect(currentProfile.updatedAt) {
        gender = currentProfile.gender
        ageText = currentProfile.age.toString()
        heightText = currentProfile.heightCm.roundToInt().toString()
        weightText = currentProfile.weightKg.roundToInt().toString()
        activityLevel = currentProfile.activityLevel
        goal = currentProfile.goal
        restrictions = currentProfile.restrictions.toSet()
        preferences = currentProfile.preferences.toSet()
    }

    val previewTargets = remember(gender, ageText, heightText, weightText, activityLevel, goal, restrictions, preferences) {
        NutritionCalculator.calculateTargets(
            UserProfile(
                gender = gender,
                age = (ageText.toIntOrNull() ?: 30).coerceIn(10, 110),
                heightCm = (heightText.toDoubleOrNull() ?: 165.0).coerceIn(100.0, 230.0),
                weightKg = (weightText.toDoubleOrNull() ?: 60.0).coerceIn(25.0, 250.0),
                activityLevel = activityLevel,
                goal = goal,
                restrictions = restrictions.toList(),
                preferences = preferences.toList()
            )
        )
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportBackup(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportBackup(uri) }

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
                    Text(s.profileEyebrow, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(s.profileTitle, style = MaterialTheme.typography.headlineLarge)
                }
            }

            // Data Safety & Backup Card
            item {
                EditorialCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                Text(s.storageCardTitle, style = MaterialTheme.typography.titleMedium)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = if (daysSinceBackup == null) s.backupNeverBadge else s.backupDaysBadge(daysSinceBackup),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (daysSinceBackup == null || daysSinceBackup >= 7) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = s.storageCardBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    exportLauncher.launch("nutritrack_backup_${NutritionCalculator.todayKey()}.json")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_backup_button")
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.exportJsonBtn, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("import_backup_button")
                            ) {
                                Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text(s.importJsonBtn, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // AI Service Status (Firebase AI Logic)
            item {
                EditorialCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Outlined.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(s.aiConnectedTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = s.aiConnectedBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Profile Form
            item {
                EditorialCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(s.basicInfoTitle, style = MaterialTheme.typography.titleMedium)

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            Gender.entries.forEachIndexed { idx, g ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = Gender.entries.size),
                                    selected = gender == g,
                                    onClick = { gender = g },
                                    modifier = Modifier.testTag("gender_${g.name.lowercase()}")
                                ) {
                                    Text(g.displayLabel(s.language))
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it.filter(Char::isDigit).take(3) },
                                label = { Text(s.ageLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("profile_age_input")
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                                label = { Text(s.heightLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("profile_height_input")
                            )
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                                label = { Text(s.weightLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f).testTag("profile_weight_input")
                            )
                        }

                        Text(s.goalLabel, style = MaterialTheme.typography.labelLarge)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            DietGoal.entries.forEachIndexed { idx, dg ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = DietGoal.entries.size),
                                    selected = goal == dg,
                                    onClick = { goal = dg },
                                    modifier = Modifier.testTag("goal_${dg.name.lowercase()}")
                                ) {
                                    Text(dg.displayLabel(s.language))
                                }
                            }
                        }

                        Text(s.activityLabel, style = MaterialTheme.typography.labelLarge)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ActivityLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = activityLevel == level,
                                    onClick = { activityLevel = level },
                                    label = {
                                        Text("${level.displayLabel(s.language)} (×${level.multiplier}) · ${level.displayDesc(s.language)}")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Text(s.restrictionsLabel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DEFAULT_RESTRICTIONS.forEach { item ->
                                val selected = item in restrictions
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        restrictions = if (selected) restrictions - item else restrictions + item
                                    },
                                    label = { Text(localizedTag(item, s.language)) }
                                )
                            }
                        }

                        Text(s.preferencesLabel, style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DEFAULT_PREFERENCES.forEach { item ->
                                val selected = item in preferences
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        preferences = if (selected) preferences - item else preferences + item
                                    },
                                    label = { Text(localizedTag(item, s.language)) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onSaveProfile(
                                    gender,
                                    ageText.toIntOrNull() ?: 30,
                                    heightText.toDoubleOrNull() ?: 165.0,
                                    weightText.toDoubleOrNull() ?: 60.0,
                                    activityLevel,
                                    goal,
                                    restrictions.toList(),
                                    preferences.toList()
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_profile_button")
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(s.saveProfileBtn)
                        }
                        Text(
                            text = s.saveProfileFootnote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live Target Preview Card (including Iodine, Copper, Arsenic)
            item {
                EditorialCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(s.targetPreviewTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = s.targetPreviewDisclaimer,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(s.targetPreviewKcal(previewTargets.caloriesKcal.roundToInt()), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text("${s.targetPreviewMacro}${s.protein} ${previewTargets.proteinG.roundToInt()}g · ${s.carbs} ${previewTargets.carbsG.roundToInt()}g · ${s.fat} ${previewTargets.fatG.roundToInt()}g", style = MaterialTheme.typography.bodySmall)
                                Text("${s.targetPreviewVitamin}A ${previewTargets.vitaminAMcg.roundToInt()}mcg · B12 ${previewTargets.vitaminB12Mcg}mcg · B9 ${previewTargets.folateMcg.roundToInt()}mcg · C ${previewTargets.vitaminCMg.roundToInt()}mg · D ${previewTargets.vitaminDMcg.roundToInt()}mcg · E ${previewTargets.vitaminEMg.roundToInt()}mg · K ${previewTargets.vitaminKMcg.roundToInt()}mcg", style = MaterialTheme.typography.bodySmall)
                                val mineralLine = if (s.language == com.example.ui.AppLanguage.ZH_TW) {
                                    "${s.targetPreviewMineral}鈣 ${previewTargets.calciumMg.roundToInt()}mg · 鐵 ${previewTargets.ironMg.roundToInt()}mg · 鎂 ${previewTargets.magnesiumMg.roundToInt()}mg · 鉀 ${previewTargets.potassiumMg.roundToInt()}mg · 鈉上限 ${previewTargets.sodiumMg.roundToInt()}mg · 鋅 ${previewTargets.zincMg.roundToInt()}mg · 碘 ${previewTargets.iodineMcg.roundToInt()}mcg · 銅 ${previewTargets.copperMg}mg · 砷上限 ${previewTargets.arsenicMcg.roundToInt()}mcg"
                                } else {
                                    "${s.targetPreviewMineral}Ca ${previewTargets.calciumMg.roundToInt()}mg · Fe ${previewTargets.ironMg.roundToInt()}mg · Mg ${previewTargets.magnesiumMg.roundToInt()}mg · K ${previewTargets.potassiumMg.roundToInt()}mg · Na≤${previewTargets.sodiumMg.roundToInt()}mg · Zn ${previewTargets.zincMg.roundToInt()}mg · Iod ${previewTargets.iodineMcg.roundToInt()}mcg · Cu ${previewTargets.copperMg}mg · As≤${previewTargets.arsenicMcg.roundToInt()}mcg"
                                }
                                Text(mineralLine, style = MaterialTheme.typography.bodySmall)
                                Text("${s.targetPreviewOmega}3 ${previewTargets.omega3G}g · 6 ${previewTargets.omega6G}g · 9 ~${previewTargets.omega9G.roundToInt()}g", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
