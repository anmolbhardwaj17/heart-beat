package com.heartbeat.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.heartbeat.app.R

// Plus Jakarta Sans — display, headings, BPM numbers, stat values
val PlusJakartaSans = FontFamily(
    Font(R.font.plusjakartasans_400, FontWeight.W400),
    Font(R.font.plusjakartasans_500, FontWeight.W500),
    Font(R.font.plusjakartasans_600, FontWeight.W600),
    Font(R.font.plusjakartasans_700, FontWeight.W700),
    Font(R.font.plusjakartasans_800, FontWeight.W800),
)

// Inter — body text, labels, captions
val Inter = FontFamily(
    Font(R.font.inter_400, FontWeight.W400),
    Font(R.font.inter_500, FontWeight.W500),
    Font(R.font.inter_600, FontWeight.W600),
    Font(R.font.inter_700, FontWeight.W700),
)

object HeartBeatTypography {

    // Giant BPM number — extra bold
    val bpmNumber = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W800,
        fontSize = 72.sp,
        letterSpacing = (-2.5).sp
    )

    val displayLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W200,
        fontSize = 96.sp,
        letterSpacing = (-2).sp
    )

    val displayMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W300,
        fontSize = 48.sp,
        letterSpacing = (-1).sp
    )

    val titleLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W700,
        fontSize = 18.sp,
        letterSpacing = (-0.3).sp
    )

    val titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W700,
        fontSize = 16.sp,
        letterSpacing = (-0.2).sp
    )

    val bodyLarge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        letterSpacing = 0.sp
    )

    val bodyMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        letterSpacing = 0.sp
    )

    val bodySmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W400,
        fontSize = 13.sp,
        letterSpacing = 0.sp
    )

    val statValue = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.W700,
        fontSize = 20.sp,
        letterSpacing = (-0.3).sp
    )

    // Card labels, section headers (e.g. BEAT PATTERN, MS INTERVAL)
    val labelSmall = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W600,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp
    )

    // Small labels (zone bar labels, nav labels, timestamps)
    val labelTiny = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W600,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp
    )

    val bpmLabel = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W500,
        fontSize = 13.sp,
        letterSpacing = 1.5.sp
    )

    val zoneBadge = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.W700,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp
    )

    // Disclaimer / fine print
    val caption = TextStyle(
        fontFamily = Inter,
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
