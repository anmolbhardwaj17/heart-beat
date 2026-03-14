package com.heartbeat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

private val DarkColorScheme = darkColorScheme(
    primary = DarkHeartBeatColors.accent,
    onPrimary = DarkHeartBeatColors.textPrimary,
    secondary = DarkHeartBeatColors.textSecondary,
    background = DarkHeartBeatColors.background,
    surface = DarkHeartBeatColors.surface,
    onBackground = DarkHeartBeatColors.textPrimary,
    onSurface = DarkHeartBeatColors.textPrimary,
    outline = DarkHeartBeatColors.border
)

private val LightColorScheme = lightColorScheme(
    primary = LightHeartBeatColors.accent,
    onPrimary = LightHeartBeatColors.textPrimary,
    secondary = LightHeartBeatColors.textSecondary,
    background = LightHeartBeatColors.background,
    surface = LightHeartBeatColors.surface,
    onBackground = LightHeartBeatColors.textPrimary,
    onSurface = LightHeartBeatColors.textPrimary,
    outline = LightHeartBeatColors.border
)

val LocalHeartBeatColors = compositionLocalOf { DarkHeartBeatColors }
val LocalHeartBeatTypography = staticCompositionLocalOf { HeartBeatTypography }

object HeartBeatTheme {
    val colors: HeartBeatColorScheme
        @Composable get() = LocalHeartBeatColors.current

    val typography: HeartBeatTypography
        @Composable get() = LocalHeartBeatTypography.current
}

@Composable
fun HeartBeatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkHeartBeatColors else LightHeartBeatColors
    val materialScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalHeartBeatColors provides colors,
        LocalHeartBeatTypography provides HeartBeatTypography
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
