package com.aurix.fitcore.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aurix.fitcore.data.model.BmiCategory
import com.aurix.fitcore.presentation.viewmodel.DashboardViewModel
import com.aurix.fitcore.ui.components.*
import com.aurix.fitcore.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(vertical = 24.dp)
    ) {
        // Greeting header
        item {
            Column {
                Text(
                    text = getGreeting(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = uiState.userName.ifBlank { "User" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Step progress ring
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressCard(
                    progress = uiState.stepProgress,
                    valueText = String.format("%,d", uiState.steps),
                    label = "/ ${String.format("%,d", uiState.dailyStepGoal)} steps",
                    color = MaterialTheme.colorScheme.primary,
                    size = 180
                )
            }
        }

        // Stats grid (2 columns)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    icon = Icons.Default.Route,
                    iconTint = MaterialTheme.colorScheme.primary,
                    value = String.format("%.1f", uiState.distanceKm),
                    unit = "km",
                    label = "Distance",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    icon = Icons.Default.LocalFireDepartment,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    value = String.format("%.0f", uiState.caloriesBurned),
                    unit = "kcal",
                    label = "Calories",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Water intake card with add button
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.WaterDrop,
                                    contentDescription = "Water",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    "Water",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(
                                onClick = { viewModel.addWater(250) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Add 250ml",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format("%.1f", uiState.waterIntakeMl / 1000f),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "L",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                }

                // BMI card
                SummaryStatCard(
                    icon = Icons.Default.MonitorWeight,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    value = String.format("%.1f", uiState.bmi),
                    unit = "",
                    label = "BMI",
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // Health Summary card
        item {
            HealthSummaryCard(bmiCategory = uiState.bmiCategory)
        }

        // Bottom spacing for nav bar
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HealthSummaryCard(bmiCategory: BmiCategory) {
    val (severity, label) = when (bmiCategory) {
        BmiCategory.NORMAL -> Pair(HealthSeverity.GOOD, "Excellent")
        BmiCategory.OVERWEIGHT -> Pair(HealthSeverity.CAUTION, "Caution")
        BmiCategory.UNDERWEIGHT -> Pair(HealthSeverity.CAUTION, "Attention")
        else -> Pair(HealthSeverity.RISK, "At Risk")
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HealthIndicatorChip(
                label = label,
                severity = severity
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Health Summary",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    getBmiCategoryDescription(bmiCategory),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning,"
        hour < 17 -> "Good afternoon,"
        else -> "Good evening,"
    }
}

private fun getBmiCategoryDescription(category: BmiCategory): String {
    return when (category) {
        BmiCategory.UNDERWEIGHT -> "You're below the healthy weight range. Consider consulting a nutritionist."
        BmiCategory.NORMAL -> "Your BMI is in the healthy range. Keep up the great work!"
        BmiCategory.OVERWEIGHT -> "You're above the healthy weight range. Small changes can make a big difference."
        BmiCategory.OBESE_1 -> "Your BMI indicates obesity class I. Consider speaking with a healthcare provider."
        BmiCategory.OBESE_2 -> "Your BMI indicates obesity class II. A healthcare provider can help."
        BmiCategory.OBESE_3 -> "Your BMI indicates obesity class III. Please consult a healthcare professional."
    }
}
