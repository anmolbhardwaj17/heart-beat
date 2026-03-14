package com.heartbeat.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartbeat.app.ui.theme.HeartBeatTheme
import com.heartbeat.app.ui.theme.HeartBeatTypography

@Composable
fun SplashScreen() {
    val colors = HeartBeatTheme.colors

    // Fade-in animation
    val fadeAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        fadeAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    }

    // Pulse animation for the ring
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        // Subtle radial glow behind center
        Canvas(
            modifier = Modifier
                .size(320.dp)
                .alpha(fadeAnim.value)
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.accent.copy(alpha = 0.08f),
                        colors.accent.copy(alpha = 0.02f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.width / 2
                ),
                radius = size.width / 2,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .alpha(fadeAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Heart icon inside pulse rings
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(88.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val maxRadius = size.minDimension / 2

                    // Outer ring
                    drawCircle(
                        color = colors.accent.copy(alpha = ringAlpha),
                        radius = maxRadius,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                    // Inner ring
                    drawCircle(
                        color = colors.accent.copy(alpha = ringAlpha * 0.5f),
                        radius = maxRadius * 0.84f,
                        center = center,
                        style = Stroke(width = 1f)
                    )

                    // Heart shape
                    val w = size.width * 0.4f
                    val h = size.height * 0.4f
                    val ox = (size.width - w) / 2
                    val oy = (size.height - h) / 2 + 2f
                    val heartPath = Path().apply {
                        moveTo(ox + w * 0.5f, oy + h * 0.85f)
                        cubicTo(ox + w * 0.15f, oy + h * 0.55f, ox - w * 0.05f, oy + h * 0.25f, ox + w * 0.25f, oy + h * 0.1f)
                        cubicTo(ox + w * 0.38f, oy + h * 0.02f, ox + w * 0.5f, oy + h * 0.15f, ox + w * 0.5f, oy + h * 0.3f)
                        cubicTo(ox + w * 0.5f, oy + h * 0.15f, ox + w * 0.62f, oy + h * 0.02f, ox + w * 0.75f, oy + h * 0.1f)
                        cubicTo(ox + w * 1.05f, oy + h * 0.25f, ox + w * 0.85f, oy + h * 0.55f, ox + w * 0.5f, oy + h * 0.85f)
                        close()
                    }
                    drawPath(heartPath, color = colors.accent)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "HeartBeat",
                style = HeartBeatTypography.titleLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.W800,
                    letterSpacing = (-0.5).sp
                ),
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Listen to your heart",
                style = HeartBeatTypography.bodySmall,
                color = colors.textTertiary
            )
        }

        // Bottom ECG line — very subtle
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(40.dp)
                .offset(y = (-80).dp)
                .alpha(fadeAnim.value * 0.06f)
        ) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(0f, h * 0.5f)
                lineTo(w * 0.23f, h * 0.5f)
                lineTo(w * 0.29f, h * 0.15f)
                lineTo(w * 0.34f, h * 0.85f)
                lineTo(w * 0.38f, h * 0.3f)
                lineTo(w * 0.42f, h * 0.6f)
                lineTo(w * 0.46f, h * 0.5f)
                lineTo(w, h * 0.5f)
            }
            drawPath(
                path,
                color = colors.accent,
                style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Bottom section — disclaimer + website
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 40.dp, end = 40.dp)
                .alpha(fadeAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "For informational purposes only. Not a medical device.",
                style = HeartBeatTypography.caption.copy(lineHeight = 18.sp),
                color = colors.textTertiary.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            val uriHandler = LocalUriHandler.current
            Text(
                text = "anmolbhardwaj.com",
                style = HeartBeatTypography.caption.copy(fontWeight = FontWeight.W500),
                color = colors.textTertiary.copy(alpha = 0.7f),
                modifier = Modifier.clickable { uriHandler.openUri("https://anmolbhardwaj.com") }
            )
        }
    }
}
