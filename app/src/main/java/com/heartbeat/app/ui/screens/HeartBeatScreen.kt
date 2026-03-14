package com.heartbeat.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heartbeat.app.R
import com.heartbeat.app.ui.components.WaveformView
import com.heartbeat.app.ui.theme.HeartBeatColorScheme
import com.heartbeat.app.ui.theme.HeartBeatTheme
import com.heartbeat.app.ui.theme.HeartBeatTypography
import com.heartbeat.app.viewmodel.HeartBeatViewModel
import com.heartbeat.app.viewmodel.RecordingState
import com.heartbeat.app.viewmodel.SignalQuality

@Composable
fun HeartBeatScreen(
    viewModel: HeartBeatViewModel = viewModel(),
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    val colors = HeartBeatTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    var viewingRecord by remember { mutableStateOf<com.heartbeat.app.data.HeartBeatRecord?>(null) }
    val recordingState by viewModel.recordingState.collectAsState()
    val signalQuality by viewModel.signalQuality.collectAsState()
    val isActive = recordingState == RecordingState.RECORDING ||
            recordingState == RecordingState.WARMING_UP ||
            recordingState == RecordingState.FINISHING
    val isCompleted = recordingState == RecordingState.COMPLETED
    val lastSessionRecord by viewModel.lastSessionRecord.collectAsState()
    val history by viewModel.history.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Global Header ──
            Spacer(modifier = Modifier
                .statusBarsPadding()
                .height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                // Left — back arrow + logo
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (viewingRecord != null || isCompleted) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (isCompleted) viewModel.dismissResults()
                                    else viewingRecord = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(16.dp)) {
                                val w = size.width; val h = size.height
                                val path = Path().apply {
                                    moveTo(w * 0.65f, h * 0.15f)
                                    lineTo(w * 0.25f, h * 0.5f)
                                    lineTo(w * 0.65f, h * 0.85f)
                                }
                                drawPath(path, color = colors.textPrimary, style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                            }
                        }
                    }
                    HeartIconWithRings(
                        color = colors.accent,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "HeartBeat",
                        style = HeartBeatTypography.titleLarge,
                        color = colors.textPrimary
                    )
                }
                // Center — signal badge, absolutely centered on screen
                if (!isCompleted && viewingRecord == null && isActive) {
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        SignalBadge(signalQuality, colors)
                    }
                }
                // Right — theme toggle
                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    ThemeToggle(
                        isDark = isDarkTheme,
                        onToggle = onToggleTheme,
                        colors = colors
                    )
                }
            }

            // ── Screen content ──
            AnimatedContent(
                targetState = Triple(viewingRecord, isCompleted, selectedTab),
                transitionSpec = {
                    fadeIn(tween(350)) togetherWith fadeOut(tween(250))
                },
                label = "screenContent"
            ) { (viewRecord, completed, tab) ->
                when {
                    viewRecord != null -> {
                        RecordDetailScreen(
                            record = viewRecord,
                            showHeader = false,
                            primaryAction = "Back",
                            onPrimaryAction = { viewingRecord = null }
                        )
                    }
                    completed && lastSessionRecord != null -> {
                        RecordDetailScreen(
                            record = lastSessionRecord!!,
                            showHeader = false,
                            primaryAction = "Done",
                            onPrimaryAction = { viewModel.dismissResults() }
                        )
                    }
                    tab == 1 -> {
                        HistoryScreen(
                            records = history,
                            showHeader = false,
                            onClearHistory = { viewModel.clearHistory() },
                            onDeleteRecord = { index -> viewModel.deleteRecord(index) },
                            onViewRecord = { rec -> viewingRecord = rec }
                        )
                    }
                    else -> {
                        MonitorTab(
                            viewModel = viewModel,
                            colors = colors
                        )
                    }
                }
            }
        }

        // Bottom tab bar — only on main screens
        if (!isCompleted && viewingRecord == null) {
            BottomTabBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                colors = colors,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// ── Bottom Tab Bar — Floating pill with sliding animation ──

@Composable
private fun BottomTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    colors: HeartBeatColorScheme,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 40.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(100.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(100.dp))
                .padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NavTab(
                icon = { color -> EcgIcon(color) },
                label = "Monitor",
                isSelected = selectedTab == 0,
                accentColor = colors.accent,
                inactiveColor = colors.textTertiary,
                onClick = { onTabSelected(0) },
                modifier = Modifier.weight(1f)
            )
            NavTab(
                icon = { color -> ClockIcon(color) },
                label = "History",
                isSelected = selectedTab == 1,
                accentColor = colors.accent,
                inactiveColor = colors.textTertiary,
                onClick = { onTabSelected(1) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavTab(
    icon: @Composable (Color) -> Unit,
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else Color.Transparent,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "tabBg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else inactiveColor,
        animationSpec = tween(250),
        label = "tabIcon"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        icon(iconColor)
        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(tween(200)) + expandHorizontally(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Start
            ),
            exit = fadeOut(tween(150)) + shrinkHorizontally(
                animationSpec = tween(250, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Start
            )
        ) {
            Row {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = HeartBeatTypography.labelSmall.copy(
                        color = Color.White,
                        letterSpacing = 0.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun EcgIcon(color: Color) {
    Canvas(modifier = Modifier.size(18.dp).semantics { contentDescription = "Monitor" }) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, h * 0.5f)
            lineTo(w * 0.18f, h * 0.5f)
            lineTo(w * 0.28f, h * 0.15f)
            lineTo(w * 0.40f, h * 0.82f)
            lineTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.60f, h * 0.62f)
            lineTo(w * 0.70f, h * 0.5f)
            lineTo(w, h * 0.5f)
        }
        drawPath(path, color = color, style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun ClockIcon(color: Color) {
    Canvas(modifier = Modifier.size(18.dp).semantics { contentDescription = "History" }) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2, h / 2)
        drawCircle(color = color, radius = w * 0.42f, center = c, style = Stroke(width = 1.8f))
        drawLine(color = color, start = c, end = Offset(w / 2, h * 0.24f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawLine(color = color, start = c, end = Offset(w * 0.72f, h / 2), strokeWidth = 1.8f, cap = StrokeCap.Round)
    }
}

// ── Monitor Tab ──

@Composable
private fun MonitorTab(
    viewModel: HeartBeatViewModel,
    colors: HeartBeatColorScheme
) {
    val heartBeatInfo by viewModel.heartBeatInfo.collectAsState()
    val waveformData by viewModel.waveformData.collectAsState()
    val recordingState by viewModel.recordingState.collectAsState()
    val signalQuality by viewModel.signalQuality.collectAsState()

    val context = LocalContext.current
    val isActive = recordingState == RecordingState.RECORDING ||
            recordingState == RecordingState.WARMING_UP ||
            recordingState == RecordingState.FINISHING
    val bpm = heartBeatInfo.bpm
    val hasBpm = bpm > 0
    val timeRemaining by viewModel.timeRemaining.collectAsState()
    var showInstructionModal by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startRecording() else viewModel.onPermissionDenied()
    }

    fun startWithPermissionCheck() {
        val has = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (has) viewModel.startRecording()
        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    fun toggleRecording() {
        if (isActive) {
            viewModel.stopRecording()
        } else {
            showInstructionModal = true
        }
    }

    // Animations
    val infiniteTransition = rememberInfiniteTransition(label = "main")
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!isActive && !hasBpm && recordingState == RecordingState.IDLE) {
            // ══════ IDLE STATE — instruction screen ══════
            Spacer(modifier = Modifier.weight(0.12f))

            // Illustration with pulse ring border
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(180.dp)
            ) {
                // Faded pulse rings behind illustration
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val maxR = size.minDimension / 2
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(colors.accent.copy(alpha = 0.03f), Color.Transparent),
                            center = center, radius = maxR
                        ),
                        radius = maxR, center = center
                    )
                    drawCircle(color = colors.accent.copy(alpha = 0.08f), radius = maxR, center = center, style = Stroke(width = 2f))
                    drawCircle(color = colors.accent.copy(alpha = 0.04f), radius = maxR * 0.84f, center = center, style = Stroke(width = 1f))
                }
                // Person illustration
                Image(
                    painter = painterResource(
                        id = if (colors.isDark) R.drawable.illustration_idle_dark
                        else R.drawable.illustration_idle_light
                    ),
                    contentDescription = "Place phone on chest",
                    modifier = Modifier.size(120.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Measure your heart rate",
                style = HeartBeatTypography.titleLarge.copy(fontSize = 22.sp),
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Place your phone\u2019s microphone against\nyour chest and stay still for 30 seconds.",
                style = HeartBeatTypography.bodySmall,
                color = colors.textTertiary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 3 step indicators
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IdleStepRow("1", "Position", "Mic flat against left chest", colors)
                IdleStepRow("2", "Be still & quiet", "Minimize movement and background noise", colors)
                IdleStepRow("3", "Wait", "Results in about 30 seconds", colors)
            }

            Spacer(modifier = Modifier.weight(0.15f))

        } else {
            // ══════ ACTIVE / RECORDING STATE ══════
            Spacer(modifier = Modifier.weight(0.18f))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(180.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val maxRadius = size.minDimension / 2

                    val glowAlpha = if (hasBpm) 0.14f else if (isActive) 0.04f else 0f
                    val glowPulse = if (hasBpm) pulseScale else 1f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                colors.accent.copy(alpha = glowAlpha * 0.8f),
                                colors.accent.copy(alpha = glowAlpha * 0.3f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxRadius * glowPulse
                        ),
                        radius = maxRadius * glowPulse,
                        center = center
                    )

                    drawCircle(
                        color = colors.accent.copy(alpha = 0.18f),
                        radius = maxRadius * glowPulse,
                        center = center,
                        style = Stroke(width = 3f)
                    )

                    drawCircle(
                        color = colors.accent.copy(alpha = 0.08f),
                        radius = maxRadius * 0.84f * glowPulse,
                        center = center,
                        style = Stroke(width = 2f)
                    )

                    if (hasBpm) {
                        for (progress in listOf(ring1, ring2, ring3)) {
                            val radius = maxRadius * 0.3f + maxRadius * 0.7f * progress
                            val alpha = 0.15f * (1f - progress)
                            drawCircle(
                                color = colors.accent.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (hasBpm) "$bpm" else "--",
                        style = HeartBeatTypography.bpmNumber,
                        color = if (hasBpm) colors.textPrimary
                        else colors.textPrimary.copy(alpha = breatheAlpha),
                        modifier = Modifier
                    )
                    Text(
                        text = "BPM",
                        style = HeartBeatTypography.bpmLabel,
                        color = colors.textTertiary
                    )
                }
            }

            // Zone badge
            if (hasBpm) {
                Spacer(modifier = Modifier.height(20.dp))
                val (zone, zoneColor) = getHeartRateZone(bpm, colors)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(zoneColor))
                    Text(zone.uppercase(), style = HeartBeatTypography.zoneBadge, color = zoneColor)
                }
            }

            Spacer(modifier = Modifier.weight(0.08f))

            // Waveform card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasBpm) "BEAT PATTERN" else "SIGNAL",
                        style = HeartBeatTypography.labelTiny,
                        color = colors.textTertiary
                    )
                    if (isActive && heartBeatInfo.confidence > 0.01f) {
                        val pct = (heartBeatInfo.confidence * 100).toInt()
                        Text("${pct}%", style = HeartBeatTypography.monoSmall.copy(fontWeight = FontWeight.W600), color = colors.accent)
                    }
                }
                WaveformView(waveformData = waveformData, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Stats row
            AnimatedVisibility(visible = isActive && hasBpm, enter = fadeIn(tween(400)), exit = fadeOut(tween(200))) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("MS INTERVAL", "${(60_000.0 / bpm.coerceAtLeast(1)).toInt()}", Modifier.weight(1f), colors = colors)
                    StatCard("CONFIDENCE", when { heartBeatInfo.confidence > 0.25f -> "High"; heartBeatInfo.confidence > 0.12f -> "Med"; else -> "Low" }, Modifier.weight(1f), colors = colors)
                    StatCard("SIGNAL LOCK", if (signalQuality == SignalQuality.GOOD) "ON" else "--", Modifier.weight(1f), valueColor = if (signalQuality == SignalQuality.GOOD) colors.green else colors.textTertiary, colors = colors)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Heart Rate Zones card
            AnimatedVisibility(visible = isActive && hasBpm, enter = fadeIn(tween(400)), exit = fadeOut(tween(200))) {
                HeartRateZonesCard(bpm = bpm, colors = colors)
            }

            Spacer(modifier = Modifier.weight(0.06f))

            // Status
            Text(
                text = when {
                    recordingState == RecordingState.WARMING_UP -> "Warming up\u2026"
                    hasBpm -> heartBeatInfo.status
                    else -> "Analyzing audio for heartbeat\u2026"
                },
                style = HeartBeatTypography.bodySmall,
                color = colors.textTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        // ── Button — always visible ──
        val buttonShape = RoundedCornerShape(14.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(buttonShape)
                .then(
                    if (isActive) Modifier
                        .background(colors.surface)
                        .border(1.dp, colors.textTertiary.copy(alpha = 0.2f), buttonShape)
                    else Modifier.background(colors.textPrimary)
                )
                .clickable { toggleRecording() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isActive && timeRemaining > 0) "Stop \u00B7 ${timeRemaining}s"
                    else if (isActive) "Finishing\u2026"
                    else "Start Listening",
                style = HeartBeatTypography.titleMedium,
                color = if (isActive) colors.textPrimary else colors.background
            )
        }

        if (recordingState == RecordingState.NO_PERMISSION) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Microphone permission required",
                style = HeartBeatTypography.bodySmall,
                color = colors.accent.copy(alpha = 0.7f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // ── Instruction Modal with fade animation ──
    AnimatedVisibility(
        visible = showInstructionModal,
        enter = fadeIn(tween(250)),
        exit = fadeOut(tween(200))
    ) {
        InstructionModal(
            colors = colors,
            onDismiss = { showInstructionModal = false },
            onStart = {
                showInstructionModal = false
                startWithPermissionCheck()
            }
        )
    }

}

// ── Instruction Modal ──

@Composable
private fun InstructionModal(
    colors: HeartBeatColorScheme,
    onDismiss: () -> Unit,
    onStart: () -> Unit
) {
    // Scrim
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        // Modal card
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(24.dp))
                .clickable(enabled = false, onClick = {}) // block scrim click
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Illustration
            Image(
                painter = painterResource(
                    id = if (colors.isDark) R.drawable.illustration_instruction_dark
                    else R.drawable.illustration_instruction_light
                ),
                contentDescription = "Place phone on chest",
                modifier = Modifier
                    .size(160.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Ready to listen?",
                style = HeartBeatTypography.titleLarge.copy(fontSize = 20.sp),
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Place your phone\u2019s microphone firmly against your chest, on the left side. Stay still and breathe normally.",
                style = HeartBeatTypography.bodySmall.copy(lineHeight = 20.sp),
                color = colors.textTertiary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InstructionTip(text = "Press the mic flat against skin or thin clothing", colors = colors)
                InstructionTip(text = "Minimize movement and background noise", colors = colors)
                InstructionTip(text = "Wait a few seconds for the signal to lock", colors = colors)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Start button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.accent)
                    .clickable(onClick = onStart),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Start Listening",
                    style = HeartBeatTypography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cancel
            Text(
                text = "Cancel",
                style = HeartBeatTypography.bodySmall,
                color = colors.textTertiary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Disclaimer
            Text(
                text = "This app is for informational purposes only and is not a medical device. Results may not be accurate. Do not use for medical decisions.",
                style = HeartBeatTypography.caption.copy(lineHeight = 18.sp),
                color = colors.textTertiary.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun InstructionTip(text: String, colors: HeartBeatColorScheme) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(colors.accent.copy(alpha = 0.5f))
        )
        Text(
            text = text,
            style = HeartBeatTypography.bodySmall,
            color = colors.textSecondary
        )
    }
}

// ── Theme Toggle ──

@Composable
private fun ThemeToggle(
    isDark: Boolean,
    onToggle: () -> Unit,
    colors: HeartBeatColorScheme
) {
    val toggleBg = colors.surface
    val activeBg = colors.accent.copy(alpha = 0.15f)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .background(toggleBg)
            .border(1.dp, colors.border, RoundedCornerShape(100.dp))
            .clickable { onToggle() }
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Moon icon (dark mode)
        Box(
            modifier = Modifier
                .size(30.dp, 26.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(if (isDark) activeBg else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val w = size.width
                val h = size.height
                val col = if (isDark) colors.accent else colors.textTertiary
                // Crescent moon using two arcs
                val cx = w * 0.45f
                val cy = h * 0.5f
                val r = w * 0.38f
                // Outer circle (main moon body)
                val moonPath = Path().apply {
                    // Full outer arc
                    addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
                }
                drawPath(moonPath, color = col)
                // Inner cutout circle offset to top-right to create crescent
                drawCircle(
                    color = colors.surface.copy(alpha = 0.85f),
                    radius = r * 0.82f,
                    center = Offset(cx + r * 0.55f, cy - r * 0.35f)
                )
                // Re-draw a thin stroke for definition
                drawPath(moonPath, color = col, style = Stroke(width = 1.2f))
            }
        }
        // Sun icon (light mode)
        Box(
            modifier = Modifier
                .size(30.dp, 26.dp)
                .clip(RoundedCornerShape(100.dp))
                .background(if (!isDark) activeBg else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2, h / 2)
                val col = if (!isDark) colors.accent else colors.textTertiary
                // Center circle — solid fill
                drawCircle(color = col, radius = w * 0.22f, center = center)
                // 8 rays
                for (i in 0 until 8) {
                    val angle = Math.toRadians(i * 45.0)
                    val innerR = w * 0.35f
                    val outerR = w * 0.48f
                    drawLine(
                        color = col,
                        start = Offset(
                            center.x + (innerR * Math.cos(angle)).toFloat(),
                            center.y + (innerR * Math.sin(angle)).toFloat()
                        ),
                        end = Offset(
                            center.x + (outerR * Math.cos(angle)).toFloat(),
                            center.y + (outerR * Math.sin(angle)).toFloat()
                        ),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

// ── Heart Rate Zones Card ──

@Composable
private fun IdleStepRow(
    number: String,
    title: String,
    subtitle: String,
    colors: HeartBeatColorScheme
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.accent.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = HeartBeatTypography.bodyMedium.copy(fontWeight = FontWeight.W700),
                color = colors.accent
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = HeartBeatTypography.bodyMedium.copy(fontWeight = FontWeight.W600),
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = HeartBeatTypography.caption,
                color = colors.textTertiary
            )
        }
    }
}

@Composable
private fun HeartRateZonesCard(
    bpm: Int,
    colors: HeartBeatColorScheme
) {
    val activeZoneIndex = when {
        bpm < 60 -> 0
        bpm < 80 -> 1
        bpm < 100 -> 2
        bpm < 140 -> 3
        else -> 4
    }
    val zoneColors = listOf(
        colors.zoneResting,
        colors.zoneNormal,
        colors.zoneElevated,
        colors.zoneActive,
        colors.zoneIntense
    )
    val zoneLabels = listOf("Rest", "Normal", "Elevated", "Active", "Intense")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "HEART RATE ZONES",
            style = HeartBeatTypography.labelTiny,
            color = colors.textTertiary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            zoneColors.forEachIndexed { index, color ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            color.copy(alpha = if (index == activeZoneIndex) 1f else 0.35f)
                        )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            zoneLabels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    style = HeartBeatTypography.labelTiny.copy(
                        fontWeight = if (index == activeZoneIndex)
                            FontWeight.W600
                        else FontWeight.W500
                    ),
                    color = if (index == activeZoneIndex) zoneColors[index]
                    else colors.textTertiary.copy(alpha = 0.6f)
                )
            }
        }
    }
}

// ── Heart icon with pulse rings (matches splash/app icon) ──

@Composable
private fun HeartIconWithRings(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.semantics { contentDescription = "HeartBeat" }) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxR = size.minDimension / 2

        // Outer ring
        drawCircle(color = color.copy(alpha = 0.18f), radius = maxR, center = center, style = Stroke(width = 1.2f))
        // Inner ring
        drawCircle(color = color.copy(alpha = 0.08f), radius = maxR * 0.82f, center = center, style = Stroke(width = 0.8f))

        // Heart shape centered and scaled
        val s = size.minDimension * 0.38f
        val ox = (size.width - s) / 2
        val oy = (size.height - s) / 2 + s * 0.02f
        val path = Path().apply {
            moveTo(ox + s * 0.5f, oy + s * 0.85f)
            cubicTo(ox + s * 0.15f, oy + s * 0.55f, ox - s * 0.05f, oy + s * 0.25f, ox + s * 0.25f, oy + s * 0.1f)
            cubicTo(ox + s * 0.38f, oy + s * 0.02f, ox + s * 0.5f, oy + s * 0.15f, ox + s * 0.5f, oy + s * 0.3f)
            cubicTo(ox + s * 0.5f, oy + s * 0.15f, ox + s * 0.62f, oy + s * 0.02f, ox + s * 0.75f, oy + s * 0.1f)
            cubicTo(ox + s * 1.05f, oy + s * 0.25f, ox + s * 0.85f, oy + s * 0.55f, ox + s * 0.5f, oy + s * 0.85f)
            close()
        }
        drawPath(path, color)
    }
}

// ── Signal Badge ──

@Composable
private fun SignalBadge(
    quality: SignalQuality,
    colors: HeartBeatColorScheme
) {
    val (label, dotColor) = when (quality) {
        SignalQuality.GOOD -> "LOCKED" to colors.green
        SignalQuality.WEAK -> "SEARCHING" to colors.yellow
        SignalQuality.NO_SIGNAL -> "LISTENING" to colors.textTertiary
    }
    Row(
        modifier = Modifier
            .background(
                dotColor.copy(alpha = 0.12f),
                RoundedCornerShape(100.dp)
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        Text(
            text = label,
            style = HeartBeatTypography.labelTiny.copy(
                letterSpacing = 0.4.sp
            ),
            color = dotColor
        )
    }
}

// ── Stat Card ──

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = Color.Unspecified,
    colors: HeartBeatColorScheme
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            value,
            style = HeartBeatTypography.statValue,
            color = if (valueColor != Color.Unspecified) valueColor else colors.textPrimary
        )
        Text(
            label,
            style = HeartBeatTypography.labelTiny,
            color = colors.textTertiary
        )
    }
}

private fun getHeartRateZone(
    bpm: Int,
    colors: HeartBeatColorScheme
): Pair<String, Color> = when {
    bpm < 60 -> "Resting" to colors.zoneResting
    bpm < 80 -> "Normal" to colors.zoneNormal
    bpm < 100 -> "Elevated" to colors.zoneElevated
    bpm < 140 -> "Active" to colors.zoneActive
    else -> "Intense" to colors.zoneIntense
}
