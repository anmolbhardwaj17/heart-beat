package com.heartbeat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

private val DarkColorScheme = darkColorScheme(
    primary = HeartBeatColors.accent,
    onPrimary = HeartBeatColors.textPrimary,
    secondary = HeartBeatColors.textSecondary,
    background = HeartBeatColors.background,
    surface = HeartBeatColors.surface,
    onBackground = HeartBeatColors.textPrimary,
    onSurface = HeartBeatColors.textPrimary,
    outline = HeartBeatColors.border
)

val LocalHeartBeatColors = staticCompositionLocalOf { HeartBeatColors }
val LocalHeartBeatTypography = staticCompositionLocalOf { HeartBeatTypography }

object HeartBeatTheme {
    val colors: HeartBeatColors
        @Composable get() = LocalHeartBeatColors.current

    val typography: HeartBeatTypography
        @Composable get() = LocalHeartBeatTypography.current
}

@Composable
fun HeartBeatTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalHeartBeatColors provides HeartBeatColors,
        LocalHeartBeatTypography provides HeartBeatTypography
    ) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            content = content
        )
    }
}
