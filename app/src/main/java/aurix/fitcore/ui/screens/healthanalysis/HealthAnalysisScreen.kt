package com.aurix.fitcore.ui.screens.healthanalysis

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurix.fitcore.data.model.BmiCategory
import com.aurix.fitcore.presentation.viewmodel.HealthAnalysisViewModel
import com.aurix.fitcore.ui.components.HealthIndicatorChip
import com.aurix.fitcore.ui.components.SectionHeader
import com.aurix.fitcore.ui.components.SummaryStatCard
import com.aurix.fitcore.ui.theme.*

@Composable
fun HealthAnalysisScreen(
    viewModel: HealthAnalysisViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        item {
            Text(
                "Health Analysis",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // BMI Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BMI", style = MaterialTheme.typography.titleMedium)
                        HealthIndicatorChip(
                            label = getBmiLabel(uiState.bmiCategory),
                            severity = when (uiState.bmiCategory) {
                                BmiCategory.NORMAL -> com.aurix.fitcore.ui.components.HealthSeverity.GOOD
                                BmiCategory.OVERWEIGHT, BmiCategory.UNDERWEIGHT -> com.aurix.fitcore.ui.components.HealthSeverity.CAUTION
                                else -> com.aurix.fitcore.ui.components.HealthSeverity.RISK
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        String.format("%.1f", uiState.bmi),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        uiState.bmiCategory.name.replace("_", " ").lowercase()
                            .replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Metabolic metrics
        item { SectionHeader("Metabolic Metrics") }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    icon = Icons.Default.LocalFireDepartment,
                    iconTint = MaterialTheme.colorScheme.primary,
                    value = String.format("%.0f", uiState.bmr),
                    unit = "kcal/day",
                    label = "BMR",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    icon = Icons.Default.Bolt,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    value = String.format("%.0f", uiState.tdee),
                    unit = "kcal/day",
                    label = "TDEE",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Body composition
        item { SectionHeader("Body Composition") }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    icon = Icons.Default.MonitorWeight,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    value = String.format("%.1f%%", uiState.bodyFatEstimate),
                    unit = "",
                    label = "Body Fat",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    icon = Icons.Default.Straighten,
                    iconTint = MaterialTheme.colorScheme.primary,
                    value = "${String.format("%.1f", uiState.idealWeightMin)}-${String.format("%.1f", uiState.idealWeightMax)}",
                    unit = "kg",
                    label = "Ideal Weight",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Calorie goals
        item { SectionHeader("Calorie Goals") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CalorieGoalRow("Lose Weight", uiState.calorieGoalLose, HealthRed)
                CalorieGoalRow("Maintain", uiState.calorieGoalMaintain, HealthGreen)
                CalorieGoalRow("Gain Muscle", uiState.calorieGoalGain, HealthBlue)
            }
        }

        // Water intake
        item { SectionHeader("Daily Water Goal") }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                    Column {
                        Text(
                            "${uiState.waterIntakeMl} ml",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Recommended daily intake",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // Health risks
        if (uiState.healthRisks.isNotEmpty()) {
            item { SectionHeader("Health Insights") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.healthRisks.forEach { risk ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    risk,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun CalorieGoalRow(label: String, calories: Int, color: androidx.compose.ui.graphics.Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(8.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = color
                ) {}
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
            Text(
                "$calories kcal",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun getBmiLabel(category: BmiCategory): String {
    return when (category) {
        BmiCategory.UNDERWEIGHT -> "Underweight"
        BmiCategory.NORMAL -> "Normal"
        BmiCategory.OVERWEIGHT -> "Overweight"
        BmiCategory.OBESE_1 -> "Obese I"
        BmiCategory.OBESE_2 -> "Obese II"
        BmiCategory.OBESE_3 -> "Obese III"
    }
}
