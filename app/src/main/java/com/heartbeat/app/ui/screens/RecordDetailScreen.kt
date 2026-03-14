package com.heartbeat.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartbeat.app.data.HeartBeatRecord
import com.heartbeat.app.ui.theme.HeartBeatColorScheme
import com.heartbeat.app.ui.theme.HeartBeatTheme
import com.heartbeat.app.ui.theme.HeartBeatTypography
import java.text.SimpleDateFormat
import java.util.*

/**
 * Full-page record detail screen — mirrors the monitor layout.
 * Used for both post-session results and history detail.
 */
@Composable
fun RecordDetailScreen(
    record: HeartBeatRecord,
    title: String = "Session Complete",
    showHeader: Boolean = true,
    primaryAction: String = "Done",
    secondaryAction: String? = null,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit = {}
) {
    val colors = HeartBeatTheme.colors
    val zoneColor = getRecordZoneColor(record.zone, colors)
    val activeZoneIndex = when (record.zone) {
        "Resting" -> 0; "Normal" -> 1; "Elevated" -> 2; "Active" -> 3; "Intense" -> 4; else -> -1
    }
    val zoneColors = listOf(colors.zoneResting, colors.zoneNormal, colors.zoneElevated, colors.zoneActive, colors.zoneIntense)
    val zoneLabels = listOf("Rest", "Normal", "Elevated", "Active", "Intense")
    val dateFormat = SimpleDateFormat("MMM d, yyyy \u00B7 h:mm a", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (showHeader) Modifier.systemBarsPadding() else Modifier)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showHeader) {
            // ── Header (standalone mode) ──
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
                    Canvas(modifier = Modifier.size(18.dp).semantics { contentDescription = "Heart rate" }) {
                        val w = size.width
                        val h = size.height
                        val path = Path().apply {
                            moveTo(w * 0.5f, h * 0.85f)
                            cubicTo(w * 0.15f, h * 0.55f, w * -0.05f, h * 0.25f, w * 0.25f, h * 0.1f)
                            cubicTo(w * 0.38f, h * 0.02f, w * 0.5f, h * 0.15f, w * 0.5f, h * 0.3f)
                            cubicTo(w * 0.5f, h * 0.15f, w * 0.62f, h * 0.02f, w * 0.75f, h * 0.1f)
                            cubicTo(w * 1.05f, h * 0.25f, w * 0.85f, h * 0.55f, w * 0.5f, h * 0.85f)
                            close()
                        }
                        drawPath(path, colors.accent)
                    }
                    Text(title, style = HeartBeatTypography.titleLarge, color = colors.textPrimary)
                }
                Text(
                    text = dateFormat.format(Date(record.timestamp)),
                    style = HeartBeatTypography.labelTiny.copy(letterSpacing = 0.sp),
                    color = colors.textTertiary
                )
            }
        }

        // ── BPM Hero with ripple animation ──
        Spacer(modifier = Modifier.weight(0.2f))

        // Animated pulse + ripple rings — synced to recorded BPM
        val pulseDuration = (60_000 / record.bpm.coerceAtLeast(30))
        val infiniteTransition = rememberInfiniteTransition(label = "detail")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(pulseDuration / 2, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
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

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(180.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val maxRadius = size.minDimension / 2

                // Radial glow — pulses
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accent.copy(alpha = 0.12f),
                            colors.accent.copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxRadius * pulseScale
                    ),
                    radius = maxRadius * pulseScale,
                    center = center
                )
                // Outer ring — pulses
                drawCircle(
                    color = colors.accent.copy(alpha = 0.18f),
                    radius = maxRadius * pulseScale,
                    center = center,
                    style = Stroke(width = 3f)
                )
                // Inner ring — pulses
                drawCircle(
                    color = colors.accent.copy(alpha = 0.08f),
                    radius = maxRadius * 0.84f * pulseScale,
                    center = center,
                    style = Stroke(width = 2f)
                )

                // Animated ripple rings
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${record.bpm}",
                    style = HeartBeatTypography.bpmNumber,
                    color = colors.textPrimary
                )
                Text(
                    text = "BPM",
                    style = HeartBeatTypography.bpmLabel,
                    color = colors.textTertiary
                )
            }
        }

        // Zone badge
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(zoneColor)
            )
            Text(
                text = record.zone.uppercase(),
                style = HeartBeatTypography.zoneBadge,
                color = zoneColor
            )
        }

        Spacer(modifier = Modifier.weight(0.08f))

        // ── Stats row — matches monitor style ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecordStatCard("MIN BPM", "${record.minBpm}", Modifier.weight(1f), colors = colors)
            RecordStatCard("AVG BPM", "${record.avgBpm}", Modifier.weight(1f), colors = colors)
            RecordStatCard("MAX BPM", "${record.maxBpm}", Modifier.weight(1f), colors = colors)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ── Detail stats row ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecordStatCard(
                "DURATION",
                formatRecordDuration(record.durationSeconds),
                Modifier.weight(1f),
                colors = colors
            )
            RecordStatCard(
                "READINGS",
                "${record.readingCount}",
                Modifier.weight(1f),
                colors = colors
            )
            RecordStatCard(
                "CONFIDENCE",
                when {
                    record.confidence > 0.25f -> "High"
                    record.confidence > 0.12f -> "Med"
                    else -> "Low"
                },
                Modifier.weight(1f),
                valueColor = when {
                    record.confidence > 0.25f -> colors.green
                    record.confidence > 0.12f -> colors.yellow
                    else -> colors.textTertiary
                },
                colors = colors
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── Heart Rate Zones card ──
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
                                FontWeight.W600 else FontWeight.W500
                        ),
                        color = if (index == activeZoneIndex) zoneColors[index]
                        else colors.textTertiary.copy(alpha = 0.6f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.12f))

        // ── Actions ──
        if (secondaryAction != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.accent)
                    .clickable(onClick = onSecondaryAction),
                contentAlignment = Alignment.Center
            ) {
                Text(secondaryAction, style = HeartBeatTypography.titleMedium, color = Color.White)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surface)
                .border(1.dp, colors.textTertiary.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                .clickable(onClick = onPrimaryAction),
            contentAlignment = Alignment.Center
        ) {
            Text(
                primaryAction,
                style = HeartBeatTypography.titleMedium,
                color = colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ── Stat Card ──

@Composable
private fun RecordStatCard(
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

private fun formatRecordDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}

private fun getRecordZoneColor(zone: String, colors: HeartBeatColorScheme): Color = when (zone) {
    "Resting" -> colors.zoneResting
    "Normal" -> colors.zoneNormal
    "Elevated" -> colors.zoneElevated
    "Active" -> colors.zoneActive
    "Intense" -> colors.zoneIntense
    else -> colors.textTertiary
}
