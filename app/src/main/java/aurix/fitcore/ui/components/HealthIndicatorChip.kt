package com.aurix.fitcore.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class HealthSeverity {
    GOOD, CAUTION, RISK
}

@Composable
fun HealthIndicatorChip(
    label: String,
    severity: HealthSeverity,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (severity) {
        HealthSeverity.GOOD -> Pair(
            Color(0xFF4CAF50).copy(alpha = 0.12f),
            Color(0xFF2E7D32)
        )
        HealthSeverity.CAUTION -> Pair(
            Color(0xFFFFC107).copy(alpha = 0.12f),
            Color(0xFFF57F17)
        )
        HealthSeverity.RISK -> Pair(
            Color(0xFFF44336).copy(alpha = 0.12f),
            Color(0xFFC62828)
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}
