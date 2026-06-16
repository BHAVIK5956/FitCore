package com.aurix.fitcore.ui.screens.progress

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
import com.aurix.fitcore.presentation.viewmodel.ProgressRange
import com.aurix.fitcore.presentation.viewmodel.ProgressViewModel
import com.aurix.fitcore.ui.components.SectionHeader
import com.aurix.fitcore.ui.components.LineChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel = hiltViewModel()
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
                "Progress",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Range selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProgressRange.values().forEach { range ->
                    FilterChip(
                        selected = uiState.selectedRange == range,
                        onClick = { viewModel.setRange(range) },
                        label = { Text(range.label) }
                    )
                }
            }
        }

        // Steps trend
        item { SectionHeader("Steps Trend") }
        item {
            TrendCard(
                title = "Steps",
                dataPoints = uiState.stepTrend.size,
                icon = Icons.Default.DirectionsRun,
                color = MaterialTheme.colorScheme.primary,
                chartValues = uiState.stepTrend.map { it.second.toFloat() },
                latestLabel = uiState.stepTrend.lastOrNull()?.let { "${it.second} steps" }
            )
        }

        // Weight trend
        item { SectionHeader("Weight Trend") }
        item {
            TrendCard(
                title = "Weight",
                dataPoints = uiState.weightTrend.size,
                icon = Icons.Default.MonitorWeight,
                color = MaterialTheme.colorScheme.secondary,
                chartValues = uiState.weightTrend.map { it.second },
                latestLabel = uiState.weightTrend.lastOrNull()?.let { String.format("%.1f kg", it.second) }
            )
        }

        // BMI trend
        item { SectionHeader("BMI Trend") }
        item {
            TrendCard(
                title = "BMI",
                dataPoints = uiState.bmiTrend.size,
                icon = Icons.Default.ShowChart,
                color = MaterialTheme.colorScheme.tertiary,
                chartValues = uiState.bmiTrend.map { it.second },
                latestLabel = uiState.bmiTrend.lastOrNull()?.let { String.format("%.1f", it.second) }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TrendCard(
    title: String,
    dataPoints: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color,
    chartValues: List<Float>,
    latestLabel: String?
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.weight(1f))
                if (latestLabel != null) {
                    Text(
                        latestLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "$dataPoints entries",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (chartValues.isEmpty()) {
                Text(
                    "No data yet. Start logging!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LineChart(values = chartValues, lineColor = color)
            }
        }
    }
}
