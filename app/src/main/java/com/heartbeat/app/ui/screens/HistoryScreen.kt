package com.heartbeat.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun HistoryScreen(
    records: List<HeartBeatRecord>,
    showHeader: Boolean = true,
    onClearHistory: () -> Unit,
    onDeleteRecord: (Int) -> Unit = {},
    onViewRecord: (HeartBeatRecord) -> Unit = {}
) {
    val colors = HeartBeatTheme.colors
    var showClearConfirm by remember { mutableStateOf(false) }
    var deleteIndex by remember { mutableIntStateOf(-1) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .then(if (showHeader) Modifier.systemBarsPadding() else Modifier)
                .padding(horizontal = 20.dp)
                .padding(bottom = 72.dp)
        ) {
            if (showHeader) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "History",
                        style = HeartBeatTypography.titleLarge.copy(fontSize = 24.sp),
                        color = colors.textPrimary
                    )
                    if (records.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accent.copy(alpha = 0.1f))
                                .clickable { showClearConfirm = true },
                            contentAlignment = Alignment.Center
                        ) {
                            TrashIcon(color = colors.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else {
                // Sub-header when global header is shown
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${records.size} recording${if (records.size != 1) "s" else ""}",
                        style = HeartBeatTypography.bodySmall,
                        color = colors.textTertiary
                    )
                    if (records.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accent.copy(alpha = 0.1f))
                                .clickable { showClearConfirm = true },
                            contentAlignment = Alignment.Center
                        ) {
                            TrashIcon(color = colors.accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${records.size} recording${if (records.size != 1) "s" else ""}",
                style = HeartBeatTypography.bodySmall,
                color = colors.textTertiary
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (records.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No recordings yet", style = HeartBeatTypography.titleMedium, color = colors.textTertiary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Your heart rate recordings will\nappear here after each session",
                            style = HeartBeatTypography.bodySmall,
                            color = colors.textTertiary.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(records) { index, record ->
                        HistoryCard(
                            record = record,
                            colors = colors,
                            onDelete = { deleteIndex = index },
                            onClick = { onViewRecord(record) }
                        )
                    }
                }
            }
        }

        if (deleteIndex >= 0) {
            ConfirmDialog(
                colors = colors,
                title = "Delete recording?",
                message = "This will permanently remove this heart rate recording.",
                confirmText = "Delete",
                onConfirm = { onDeleteRecord(deleteIndex); deleteIndex = -1 },
                onDismiss = { deleteIndex = -1 }
            )
        }

        if (showClearConfirm) {
            ConfirmDialog(
                colors = colors,
                title = "Clear all history?",
                message = "This will permanently remove all ${records.size} recording${if (records.size != 1) "s" else ""}. This cannot be undone.",
                confirmText = "Clear All",
                onConfirm = { onClearHistory(); showClearConfirm = false },
                onDismiss = { showClearConfirm = false }
            )
        }
    }
}

// ── Confirm Dialog ──

@Composable
private fun ConfirmDialog(
    colors: HeartBeatColorScheme,
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(20.dp))
                .clickable(enabled = false, onClick = {})
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = HeartBeatTypography.titleMedium, color = colors.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))
            Text(message, style = HeartBeatTypography.bodySmall.copy(lineHeight = 18.sp), color = colors.textTertiary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(12.dp)).background(colors.border).clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) { Text("Cancel", style = HeartBeatTypography.bodySmall, color = colors.textSecondary) }
                Box(
                    modifier = Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(12.dp)).background(colors.accent).clickable(onClick = onConfirm),
                    contentAlignment = Alignment.Center
                ) { Text(confirmText, style = HeartBeatTypography.bodySmall, color = Color.White) }
            }
        }
    }
}

// ── History Card ──

@Composable
private fun HistoryCard(
    record: HeartBeatRecord,
    colors: HeartBeatColorScheme,
    onDelete: () -> Unit,
    onClick: () -> Unit = {}
) {
    val zoneColor = getZoneColor(record.zone, colors)
    val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    val date = Date(record.timestamp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape)
                .background(zoneColor.copy(alpha = 0.1f))
                .border(1.5.dp, zoneColor.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("${record.bpm}", style = HeartBeatTypography.statValue.copy(fontSize = 20.sp), color = colors.textPrimary)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(zoneColor))
                Text(record.zone, style = HeartBeatTypography.labelSmall, color = zoneColor)
                Text("\u00B7 ${formatDuration(record.durationSeconds)}", style = HeartBeatTypography.labelTiny, color = colors.textTertiary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("${dateFormat.format(date)} at ${timeFormat.format(date)}", style = HeartBeatTypography.bodySmall, color = colors.textTertiary)
        }

        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            TrashIcon(color = colors.textTertiary.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
        }
    }
}

// ── Trash Icon ──

@Composable
private fun TrashIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.semantics { contentDescription = "Delete" }) {
        val w = size.width; val h = size.height
        val s = Stroke(width = 1.6f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.15f, h * 0.22f), Offset(w * 0.85f, h * 0.22f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.38f, h * 0.12f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.38f, h * 0.12f), Offset(w * 0.62f, h * 0.12f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.62f, h * 0.12f), Offset(w * 0.62f, h * 0.22f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        val bodyPath = Path().apply {
            moveTo(w * 0.2f, h * 0.22f); lineTo(w * 0.25f, h * 0.88f)
            lineTo(w * 0.75f, h * 0.88f); lineTo(w * 0.8f, h * 0.22f)
        }
        drawPath(bodyPath, color = color, style = s)
        drawLine(color, Offset(w * 0.4f, h * 0.36f), Offset(w * 0.4f, h * 0.74f), strokeWidth = 1.4f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.6f, h * 0.36f), Offset(w * 0.6f, h * 0.74f), strokeWidth = 1.4f, cap = StrokeCap.Round)
    }
}

private fun formatDuration(seconds: Int): String {
    val mins = seconds / 60; val secs = seconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}

private fun getZoneColor(zone: String, colors: HeartBeatColorScheme): Color = when (zone) {
    "Resting" -> colors.zoneResting; "Normal" -> colors.zoneNormal; "Elevated" -> colors.zoneElevated
    "Active" -> colors.zoneActive; "Intense" -> colors.zoneIntense; else -> colors.textTertiary
}
