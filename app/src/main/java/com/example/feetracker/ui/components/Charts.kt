package com.example.feetracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feetracker.ui.theme.EmeraldGreen
import com.example.feetracker.ui.theme.TextSecondary

@Composable
fun DonutChart(
    values: List<Float>,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    thickness: Float = 40f
) {
    val total = values.sum()
    val proportions = values.map { it / total }
    val angleOffsets = proportions.map { it * 360f }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var startAngle = -90f
            for (i in values.indices) {
                drawArc(
                    color = colors[i],
                    startAngle = startAngle,
                    sweepAngle = angleOffsets[i],
                    useCenter = false,
                    style = Stroke(width = thickness, cap = StrokeCap.Round)
                )
                startAngle += angleOffsets[i]
            }
        }
    }
}

@Composable
fun LineGraph(
    data: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = EmeraldGreen
) {
    Canvas(modifier = modifier) {
        val spacing = size.width / (data.size - 1)
        val max = data.maxOrNull() ?: 1f
        val points = data.mapIndexed { index, value ->
            Offset(
                x = index * spacing,
                y = size.height - (value / max * size.height)
            )
        }

        val path = Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        
        // Draw points
        points.forEach { point ->
            drawCircle(
                color = color,
                radius = 4.dp.toPx(),
                center = point
            )
        }
    }
}
