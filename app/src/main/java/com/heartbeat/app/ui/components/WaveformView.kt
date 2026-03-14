package com.heartbeat.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.heartbeat.app.ui.theme.HeartBeatTheme
import kotlin.math.abs

@Composable
fun WaveformView(
    waveformData: List<Float>,
    modifier: Modifier = Modifier
) {
    val colors = HeartBeatTheme.colors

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
            color = colors.border.copy(alpha = 0.3f),
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 0.5f
        )

        if (waveformData.size < 4) return@Canvas

        val peakAbs = waveformData.maxOfOrNull { abs(it) }?.coerceAtLeast(1e-7f) ?: 1e-7f
        val amp = height * 0.40f
        val stepX = width / (waveformData.size - 1).toFloat()

        val path = Path()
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

        fillPath.lineTo(width, centerY)
        fillPath.close()

        // Gradient fill under the curve
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.accent.copy(alpha = 0.12f),
                    Color.Transparent,
                    colors.accent.copy(alpha = 0.06f)
                ),
                startY = 0f,
                endY = height
            )
        )

        // Glow behind the line
        drawPath(
            path = path,
            color = colors.accent.copy(alpha = 0.10f),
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
                    colors.accent.copy(alpha = 0.2f),
                    colors.accent.copy(alpha = 0.9f),
                    colors.accent,
                    colors.accent,
                    colors.accent.copy(alpha = 0.5f)
                )
            ),
            style = Stroke(
                width = 1.5f.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}
