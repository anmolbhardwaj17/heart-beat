package com.heartbeat.app.ui.theme

import androidx.compose.ui.graphics.Color

data class HeartBeatColorScheme(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderSubtle: Color,

    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,

    val accent: Color,
    val accentSoft: Color,
    val accentDim: Color,
    val accentGlow: Color,
    val accentSubtle: Color,

    val green: Color,
    val greenDim: Color,
    val greenSubtle: Color,
    val yellow: Color,
    val yellowDim: Color,

    val white08: Color,
    val white12: Color,
    val white50: Color,

    val zoneResting: Color,
    val zoneNormal: Color,
    val zoneElevated: Color,
    val zoneActive: Color,
    val zoneIntense: Color,

    val buttonBackground: Color,
    val buttonText: Color,
    val isDark: Boolean
)

val DarkHeartBeatColors = HeartBeatColorScheme(
    background = Color(0xFF101010),
    surface = Color(0xFF1A1A1A),
    surfaceElevated = Color(0xFF1A1A1A),
    border = Color(0x0FFFFFFF),        // ~6% white
    borderSubtle = Color(0x0FFFFFFF),

    textPrimary = Color(0xFFF2F2F7),
    textSecondary = Color(0xFF8A8A8A),
    textTertiary = Color(0xFF6C6C80),

    accent = Color(0xFFE63946),
    accentSoft = Color(0xFFFF5C5C),
    accentDim = Color(0xFF661A1A),
    accentGlow = Color(0x40E63946),
    accentSubtle = Color(0x15E63946),

    green = Color(0xFF2ECC71),
    greenDim = Color(0xFF0A2E1F),
    greenSubtle = Color(0x1E2ECC71),
    yellow = Color(0xFFF0A030),
    yellowDim = Color(0xFF332600),

    white08 = Color(0x14FFFFFF),
    white12 = Color(0x1FFFFFFF),
    white50 = Color(0x80FFFFFF),

    zoneResting = Color(0xFF3B82F6),
    zoneNormal = Color(0xFF2ECC71),
    zoneElevated = Color(0xFFF0A030),
    zoneActive = Color(0xFFE63946),
    zoneIntense = Color(0xFF9333EA),

    buttonBackground = Color(0xFFE63946),
    buttonText = Color.White,
    isDark = true
)

val LightHeartBeatColors = HeartBeatColorScheme(
    background = Color(0xFFF8F8FB),
    surface = Color.White,
    surfaceElevated = Color.White,
    border = Color(0x0F000000),        // ~6% black
    borderSubtle = Color(0x0F000000),

    textPrimary = Color(0xFF1A1A2E),
    textSecondary = Color(0xFF6C6C80),
    textTertiary = Color(0xFF8C8CA0),

    accent = Color(0xFFE63946),
    accentSoft = Color(0xFFFF5C5C),
    accentDim = Color(0xFFFFE0E3),
    accentGlow = Color(0x18E63946),
    accentSubtle = Color(0x0AE63946),

    green = Color(0xFF1B9B55),
    greenDim = Color(0xFFE0F5EA),
    greenSubtle = Color(0x142ECC71),
    yellow = Color(0xFFF0A030),
    yellowDim = Color(0xFFFFF3DD),

    white08 = Color(0x14000000),
    white12 = Color(0x1F000000),
    white50 = Color(0x80000000),

    zoneResting = Color(0xFF2563EB),
    zoneNormal = Color(0xFF16A34A),
    zoneElevated = Color(0xFFF0A030),
    zoneActive = Color(0xFFE63946),
    zoneIntense = Color(0xFF7C3AED),

    buttonBackground = Color(0xFFE63946),
    buttonText = Color.White,
    isDark = false
)

// Keep backward compat — HeartBeatColors now refers to dark scheme by default
val HeartBeatColors = DarkHeartBeatColors
