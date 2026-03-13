package com.heartbeat.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.heartbeat.app.ui.theme.HeartBeatColors
import kotlin.math.abs

@Composable
fun WaveformView(
    waveformData: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        // Baseline
        drawLine(
            color = HeartBeatColors.border.copy(alpha = 0.15f),
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 0.5f
        )

        if (waveformData.size < 4) return@Canvas

        val peakAbs = waveformData.maxOfOrNull { abs(it) }?.coerceAtLeast(1e-7f) ?: 1e-7f
        val amp = height * 0.40f
        val stepX = width / (waveformData.size - 1).toFloat()

        // Build the main waveform path
        val path = Path()
        // Build a fill path (area under curve to center)
        val fillPath = Path()

        for (i in waveformData.indices) {
            val x = i * stepX
            val norm = (waveformData[i] / peakAbs).coerceIn(-1f, 1f)
            val y = centerY - norm * amp

            if (i == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, centerY)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (i - 1) * stepX
                val prevNorm = (waveformData[i - 1] / peakAbs).coerceIn(-1f, 1f)
                val prevY = centerY - prevNorm * amp
                val cx = (prevX + x) / 2f

                path.cubicTo(cx, prevY, cx, y, x, y)
                fillPath.cubicTo(cx, prevY, cx, y, x, y)
            }
        }

        // Close fill path back to center
        fillPath.lineTo(width, centerY)
        fillPath.close()

        // Gradient fill under the curve
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    HeartBeatColors.accent.copy(alpha = 0.10f),
                    Color.Transparent,
                    HeartBeatColors.accent.copy(alpha = 0.06f)
                ),
                startY = 0f,
                endY = height
            )
        )

        // Glow behind the line
        drawPath(
            path = path,
            color = HeartBeatColors.accent.copy(alpha = 0.12f),
            style = Stroke(
                width = 6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Main line
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    HeartBeatColors.accent.copy(alpha = 0.2f),
                    HeartBeatColors.accent.copy(alpha = 0.9f),
                    HeartBeatColors.accent,
                    HeartBeatColors.accent,
                    HeartBeatColors.accent.copy(alpha = 0.5f)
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
