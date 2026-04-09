package com.example.fitapp.presentation.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.fitapp.ui.components.GlassCard
import com.example.fitapp.ui.theme.IronOrange
import com.example.fitapp.ui.theme.IronTextMuted

@Composable
fun WeightChartComposable(data: List<Pair<Long, Float>>) {
    GlassCard {
        Column(modifier = Modifier.padding(16.dp)) {
            if (data.isEmpty()) {
                Text("Chua co du lieu", style = MaterialTheme.typography.bodyMedium, color = IronTextMuted)
                return@Column
            }

            val minWeight = data.minOf { it.second }
            val maxWeight = data.maxOf { it.second }
            val points = data.takeLast(30)

            Text(
                text = "${String.format("%.1f", minWeight)}kg - ${String.format("%.1f", maxWeight)}kg",
                style = MaterialTheme.typography.labelMedium,
                color = IronTextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            key(points.size) {
                AnimatedWeightChart(points)
            }
        }
    }
}

@Composable
private fun AnimatedWeightChart(entries: List<Pair<Long, Float>>) {
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 800),
        label = "chart_animation"
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        if (entries.size < 2) return@Canvas

        val minY = entries.minOf { it.second }
        val maxY = entries.maxOf { it.second }
        val range = (maxY - minY).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (entries.size - 1).coerceAtLeast(1)
        val linePath = Path()

        entries.forEachIndexed { index, entry ->
            val x = index * stepX
            val normalized = (entry.second - minY) / range
            val y = size.height - (normalized * size.height * progress)
            if (index == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
        }

        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(listOf(IronOrange, Color(0xFFFFD180))),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        entries.forEachIndexed { index, entry ->
            val x = index * stepX
            val normalized = (entry.second - minY) / range
            val y = size.height - (normalized * size.height * progress)
            drawCircle(
                color = Color.White,
                radius = 6f,
                center = Offset(x, y)
            )
            drawCircle(
                color = IronOrange,
                radius = 3.5f,
                center = Offset(x, y)
            )
        }
    }
}
