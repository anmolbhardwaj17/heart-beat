package com.heartbeat.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.heartbeat.app.ui.theme.HeartBeatTheme
import kotlin.math.abs
import kotlin.math.min

@Composable
fun WaveformView(
    waveformData: List<Float>,
    modifier: Modifier = Modifier
) {
    val colors = HeartBeatTheme.colors

    // Smooth the data with a moving average to reduce jitter
    val smoothedData = remember(waveformData) {
        if (waveformData.size < 4) waveformData
        else smoothData(waveformData, windowSize = 5)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .semantics { contentDescription = "Heart rate waveform" }
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        // Baseline
        drawLine(
            color = colors.border.copy(alpha = 0.15f),
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 0.5f
        )

        if (smoothedData.size < 4) return@Canvas

        val peakAbs = smoothedData.maxOfOrNull { abs(it) }?.coerceAtLeast(1e-7f) ?: 1e-7f
        val amp = height * 0.38f
        val stepX = width / (smoothedData.size - 1).toFloat()

        // Downsample for smoother rendering if too many points
        val maxPoints = 150
        val data = if (smoothedData.size > maxPoints) {
            val ratio = smoothedData.size.toFloat() / maxPoints
            (0 until maxPoints).map { i ->
                val idx = (i * ratio).toInt().coerceAtMost(smoothedData.size - 1)
                smoothedData[idx]
            }
        } else smoothedData

        val step = width / (data.size - 1).toFloat()

        val path = Path()
        val fillPath = Path()

        // Build smooth Catmull-Rom style path
        for (i in data.indices) {
            val x = i * step
            val norm = (data[i] / peakAbs).coerceIn(-1f, 1f)
            val y = centerY - norm * amp

            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, centerY)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (i - 1) * step
                val prevNorm = (data[i - 1] / peakAbs).coerceIn(-1f, 1f)
                val prevY = centerY - prevNorm * amp

                // Smooth cubic with tension
                val cpX1 = prevX + (x - prevX) * 0.4f
                val cpX2 = prevX + (x - prevX) * 0.6f

                path.cubicTo(cpX1, prevY, cpX2, y, x, y)
                fillPath.cubicTo(cpX1, prevY, cpX2, y, x, y)
            }
        }

        fillPath.lineTo(width, centerY)
        fillPath.close()

        // Gradient fill under the curve
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.accent.copy(alpha = 0.10f),
                    Color.Transparent,
                    colors.accent.copy(alpha = 0.05f)
                ),
                startY = 0f,
                endY = height
            )
        )

        // Soft glow behind the line
        drawPath(
            path = path,
            color = colors.accent.copy(alpha = 0.08f),
            style = Stroke(
                width = 5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Main line — smooth stroke
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.accent.copy(alpha = 0.15f),
                    colors.accent.copy(alpha = 0.8f),
                    colors.accent,
                    colors.accent,
                    colors.accent.copy(alpha = 0.4f)
                )
            ),
            style = Stroke(
                width = 1.8f.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

// Moving average smoothing
private fun smoothData(data: List<Float>, windowSize: Int): List<Float> {
    if (data.size < windowSize) return data
    val half = windowSize / 2
    return data.mapIndexed { i, _ ->
        val start = (i - half).coerceAtLeast(0)
        val end = (i + half).coerceAtMost(data.size - 1)
        var sum = 0f
        for (j in start..end) sum += data[j]
        sum / (end - start + 1)
    }
}
