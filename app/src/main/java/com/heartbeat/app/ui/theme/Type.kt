package com.heartbeat.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object HeartBeatTypography {
    private val fontFamily = FontFamily.SansSerif

    // Giant BPM number — extra bold
    val bpmNumber = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W800,
        fontSize = 72.sp,
        letterSpacing = (-2.5).sp
    )

    val displayLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W200,
        fontSize = 96.sp,
        letterSpacing = (-2).sp
    )

    val displayMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W300,
        fontSize = 48.sp,
        letterSpacing = (-1).sp
    )

    val titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 18.sp,
        letterSpacing = (-0.3).sp
    )

    val titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 16.sp,
        letterSpacing = (-0.2).sp
    )

    val bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        letterSpacing = 0.sp
    )

    val bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        letterSpacing = 0.sp
    )

    val bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 13.sp,
        letterSpacing = 0.sp
    )

    val statValue = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp
    )

    // Card labels, section headers (e.g. BEAT PATTERN, MS INTERVAL)
    val labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp
    )

    // Small labels (zone bar labels, nav labels, timestamps)
    val labelTiny = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp
    )

    val bpmLabel = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 13.sp,
        letterSpacing = 1.5.sp
    )

    val zoneBadge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp
    )

    // Disclaimer / fine print
    val caption = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        letterSpacing = 0.sp
    )

    val mono = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.W400,
        fontSize = 13.sp,
        letterSpacing = 0.sp
    )

    val monoSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        letterSpacing = 0.sp
    )
}
