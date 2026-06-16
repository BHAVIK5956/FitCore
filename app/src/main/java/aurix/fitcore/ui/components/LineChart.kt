package com.aurix.fitcore.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp

/**
 * Lightweight line chart drawn directly with Compose Canvas.
 * No external charting dependency — works fully offline, renders fast on low-end devices.
 *
 * @param values Y-axis values in chronological order (left = oldest, right = newest).
 * @param lineColor Color of the trend line and gradient fill.
 */
@Composable
fun LineChart(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    height: androidx.compose.ui.unit.Dp = 140.dp,
    gridLines: Int = 3
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .padding(top = 8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(height)) {
            if (values.isEmpty()) return@Canvas

            val w = size.width
            val h = size.height
            val leftPad = 8f
            val rightPad = 8f
            val topPad = 12f
            val bottomPad = 12f

            val chartW = w - leftPad - rightPad
            val chartH = h - topPad - bottomPad

            val minV = values.min()
            val maxV = values.max()
            val range = (maxV - minV).let { if (it == 0f) 1f else it }

            // Horizontal grid lines
            val gridColor = lineColor.copy(alpha = 0.12f)
            for (i in 0..gridLines) {
                val y = topPad + chartH * (i.toFloat() / gridLines)
                drawLine(
                    color = gridColor,
                    start = Offset(leftPad, y),
                    end = Offset(w - rightPad, y),
                    strokeWidth = 1.5f
                )
            }

            if (values.size == 1) {
                // Single data point — draw a dot in the middle
                val cy = topPad + chartH / 2f
                drawCircle(color = lineColor, radius = 6f, center = Offset(leftPad + chartW / 2f, cy))
                return@Canvas
            }

            val stepX = chartW / (values.size - 1)

            fun pointAt(index: Int): Offset {
                val x = leftPad + stepX * index
                val norm = (values[index] - minV) / range
                val y = topPad + chartH * (1f - norm)
                return Offset(x, y)
            }

            val points = values.indices.map { pointAt(it) }

            // Gradient fill under the line
            val fillPath = Path().apply {
                moveTo(points.first().x, h - bottomPad)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, h - bottomPad)
                close()
            }
            drawPath(path = fillPath, color = lineColor.copy(alpha = 0.10f))

            // Trend line
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }
            }
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 4f)
            )

            // Data point dots
            points.forEach { p ->
                drawCircle(color = lineColor, radius = 4f, center = p)
                drawCircle(color = Color.White, radius = 1.5f, center = p)
            }
        }
    }
}
