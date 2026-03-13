package com.heartbeat.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object HeartBeatTypography {
    private val fontFamily = FontFamily.SansSerif

    // Giant BPM number — bold and massive
    val bpmNumber = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W700,
        fontSize = 112.sp,
        letterSpacing = (-3).sp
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
        fontWeight = FontWeight.W500,
        fontSize = 20.sp,
        letterSpacing = (-0.5).sp
    )

    val titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 16.sp,
        letterSpacing = (-0.3).sp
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
        fontSize = 12.sp,
        letterSpacing = 0.sp
    )

    val labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W500,
        fontSize = 11.sp,
        letterSpacing = 0.5.sp
    )

    val labelTiny = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.W600,
        fontSize = 9.sp,
        letterSpacing = 1.5.sp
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
        fontSize = 11.sp,
        letterSpacing = 0.sp
    )
}
