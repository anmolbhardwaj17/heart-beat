package com.heartbeat.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heartbeat.app.ui.components.WaveformView
import com.heartbeat.app.ui.theme.HeartBeatColors
import com.heartbeat.app.ui.theme.HeartBeatTypography
import com.heartbeat.app.viewmodel.HeartBeatViewModel
import com.heartbeat.app.viewmodel.RecordingState
import com.heartbeat.app.viewmodel.SignalQuality

@Composable
fun HeartBeatScreen(
    viewModel: HeartBeatViewModel = viewModel()
) {
    val heartBeatInfo by viewModel.heartBeatInfo.collectAsState()
    val waveformData by viewModel.waveformData.collectAsState()
    val recordingState by viewModel.recordingState.collectAsState()
    val signalQuality by viewModel.signalQuality.collectAsState()

    val context = LocalContext.current
    val isActive = recordingState == RecordingState.RECORDING ||
            recordingState == RecordingState.WARMING_UP
    val bpm = heartBeatInfo.bpm
    val hasBpm = bpm > 0

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startRecording() else viewModel.onPermissionDenied()
    }

    fun toggleRecording() {
        if (isActive) {
            viewModel.stopRecording()
        } else {
            val has = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (has) viewModel.startRecording()
            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Animations
    val infiniteTransition = rememberInfiniteTransition(label = "main")

    // Smooth pulse that syncs to BPM
    val pulseDuration = if (hasBpm) (60_000 / bpm.coerceAtLeast(30)) else 2000

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (hasBpm) 1.025f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDuration / 2, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val breatheAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    // Three concentric ripple rings, staggered
    val ring1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDuration, easing = LinearEasing)
        ), label = "ring1"
    )
    val ring2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDuration, easing = LinearEasing),
            initialStartOffset = StartOffset(pulseDuration / 3)
        ), label = "ring2"
    )
    val ring3 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDuration, easing = LinearEasing),
            initialStartOffset = StartOffset(pulseDuration * 2 / 3)
        ), label = "ring3"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HeartBeatColors.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Top bar ──
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Heart icon (vector drawn on canvas)
                    HeartIcon(
                        color = HeartBeatColors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "HeartBeat",
                        style = HeartBeatTypography.titleMedium,
                        color = HeartBeatColors.textTertiary
                    )
                }
                if (isActive) {
                    SignalBadge(signalQuality)
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // ── BPM hero ──
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(280.dp)
            ) {
                // Reddish-pink glow behind BPM + concentric ripple rings
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val maxRadius = size.minDimension / 2

                    // Soft reddish-pink background glow — always visible when BPM is shown,
                    // faint when idle
                    val glowColor = Color(0xFFFF3060)  // pinkish-red
                    val glowAlpha = if (hasBpm) 0.18f else if (isActive) 0.04f else 0f
                    val glowPulse = if (hasBpm) pulseScale else 1f

                    // Large soft outer glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = glowAlpha * 0.7f),
                                glowColor.copy(alpha = glowAlpha * 0.3f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxRadius * 1.1f * glowPulse
                        ),
                        radius = maxRadius * 1.1f * glowPulse,
                        center = center
                    )

                    // Tighter hot-center glow
                    if (hasBpm) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glowColor.copy(alpha = 0.14f),
                                    glowColor.copy(alpha = 0.05f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxRadius * 0.5f * glowPulse
                            ),
                            radius = maxRadius * 0.5f * glowPulse,
                            center = center
                        )
                    }

                    // Three expanding ripple rings
                    if (hasBpm) {
                        for (progress in listOf(ring1, ring2, ring3)) {
                            val radius = maxRadius * 0.3f + maxRadius * 0.7f * progress
                            val alpha = 0.18f * (1f - progress)
                            drawCircle(
                                color = HeartBeatColors.accent.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // BPM number — bold and large
                    Text(
                        text = if (hasBpm) "$bpm" else if (isActive) "--" else "\u2014",
                        style = HeartBeatTypography.bpmNumber,
                        color = if (hasBpm) HeartBeatColors.textPrimary
                        else HeartBeatColors.textPrimary.copy(
                            alpha = if (isActive) breatheAlpha else 0.1f
                        ),
                        modifier = Modifier.scale(if (hasBpm) pulseScale else 1f)
                    )

                    Spacer(modifier = Modifier.height(0.dp))

                    Text(
                        text = "BPM",
                        style = HeartBeatTypography.labelTiny,
                        color = HeartBeatColors.textTertiary
                    )

                    if (hasBpm) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val (zone, zoneColor) = getHeartRateZone(bpm)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(zoneColor)
                            )
                            Text(
                                text = zone.uppercase(),
                                style = HeartBeatTypography.labelTiny,
                                color = zoneColor.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.25f))

            // ── Waveform card ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(HeartBeatColors.surface)
                    .border(1.dp, HeartBeatColors.borderSubtle, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasBpm) "BEAT PATTERN" else "SIGNAL",
                        style = HeartBeatTypography.labelTiny,
                        color = HeartBeatColors.textTertiary
                    )
                    if (isActive && heartBeatInfo.confidence > 0.01f) {
                        val pct = (heartBeatInfo.confidence * 100).toInt()
                        Text(
                            text = "${pct}%",
                            style = HeartBeatTypography.monoSmall,
                            color = when {
                                pct > 20 -> HeartBeatColors.green
                                pct > 10 -> HeartBeatColors.yellow
                                else -> HeartBeatColors.textTertiary
                            }
                        )
                    }
                }
                WaveformView(
                    waveformData = waveformData,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Stats row ──
            AnimatedVisibility(
                visible = isActive && hasBpm,
                enter = fadeIn(tween(400)),
                exit = fadeOut(tween(200))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard("INTERVAL", "${(60_000.0 / bpm.coerceAtLeast(1)).toInt()}ms", Modifier.weight(1f))
                    StatCard(
                        "CONFIDENCE",
                        when {
                            heartBeatInfo.confidence > 0.25f -> "High"
                            heartBeatInfo.confidence > 0.12f -> "Med"
                            else -> "Low"
                        },
                        Modifier.weight(1f)
                    )
                    StatCard(
                        "LOCK",
                        if (signalQuality == SignalQuality.GOOD) "ON" else "--",
                        Modifier.weight(1f),
                        valueColor = if (signalQuality == SignalQuality.GOOD) HeartBeatColors.green
                        else HeartBeatColors.textTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // ── Status ──
            Text(
                text = when {
                    recordingState == RecordingState.IDLE ->
                        "Place your phone\u2019s mic against your chest"
                    recordingState == RecordingState.WARMING_UP -> "Warming up\u2026"
                    hasBpm -> heartBeatInfo.status
                    else -> "Analyzing audio for heartbeat\u2026"
                },
                style = HeartBeatTypography.bodySmall,
                color = HeartBeatColors.textTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // ── Button ──
            val shape = RoundedCornerShape(100.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(shape)
                    .then(
                        if (isActive) Modifier
                            .background(HeartBeatColors.white08)
                            .border(1.dp, HeartBeatColors.white12, shape)
                        else Modifier.background(HeartBeatColors.textPrimary)
                    )
                    .clickable { toggleRecording() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isActive) "Stop" else "Start Listening",
                    style = HeartBeatTypography.titleMedium,
                    color = if (isActive) HeartBeatColors.textPrimary else HeartBeatColors.background
                )
            }

            if (recordingState == RecordingState.NO_PERMISSION) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Microphone permission required",
                    style = HeartBeatTypography.bodySmall,
                    color = HeartBeatColors.accent.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Heart icon drawn with Path ──

@Composable
private fun HeartIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            // Heart shape using cubic bezier curves
            moveTo(w * 0.5f, h * 0.85f)              // bottom tip
            cubicTo(w * 0.15f, h * 0.55f, w * -0.05f, h * 0.25f, w * 0.25f, h * 0.1f)  // left lobe
            cubicTo(w * 0.38f, h * 0.02f, w * 0.5f, h * 0.15f, w * 0.5f, h * 0.3f)     // left top
            cubicTo(w * 0.5f, h * 0.15f, w * 0.62f, h * 0.02f, w * 0.75f, h * 0.1f)    // right top
            cubicTo(w * 1.05f, h * 0.25f, w * 0.85f, h * 0.55f, w * 0.5f, h * 0.85f)   // right lobe
            close()
        }
        drawPath(path, color)
    }
}

@Composable
private fun SignalBadge(quality: SignalQuality) {
    val (label, dot, bg, bdr) = when (quality) {
        SignalQuality.GOOD -> listOf(
            "Locked", HeartBeatColors.green, HeartBeatColors.greenSubtle, HeartBeatColors.green.copy(alpha = 0.15f)
        )
        SignalQuality.WEAK -> listOf(
            "Searching", HeartBeatColors.yellow, HeartBeatColors.yellowDim.copy(alpha = 0.3f), HeartBeatColors.yellow.copy(alpha = 0.15f)
        )
        SignalQuality.NO_SIGNAL -> listOf(
            "Listening", HeartBeatColors.textTertiary, HeartBeatColors.white08, HeartBeatColors.white12
        )
    }
    Row(
        modifier = Modifier
            .border(1.dp, bdr as Color, RoundedCornerShape(100.dp))
            .background(bg as Color, RoundedCornerShape(100.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(5.dp).clip(CircleShape).background(dot as Color))
        Text(label as String, style = HeartBeatTypography.labelTiny, color = HeartBeatColors.textSecondary)
    }
}

@Composable
private fun StatCard(
    label: String, value: String, modifier: Modifier = Modifier,
    valueColor: Color = HeartBeatColors.textPrimary
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(HeartBeatColors.surface)
            .border(1.dp, HeartBeatColors.borderSubtle, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = HeartBeatTypography.monoSmall, color = valueColor)
        Spacer(Modifier.height(2.dp))
        Text(label, style = HeartBeatTypography.labelTiny, color = HeartBeatColors.textTertiary)
    }
}

private fun getHeartRateZone(bpm: Int): Pair<String, Color> = when {
    bpm < 60 -> "Resting" to HeartBeatColors.green
    bpm < 80 -> "Normal" to HeartBeatColors.green
    bpm < 100 -> "Elevated" to HeartBeatColors.yellow
    bpm < 140 -> "Active" to HeartBeatColors.accentSoft
    else -> "Intense" to HeartBeatColors.accent
}
