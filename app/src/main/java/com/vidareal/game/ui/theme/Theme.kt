package com.vidareal.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Core Midnight Obsidian Game Palette
val ObsidianBg = Color(0xFF090D16)
val SurfaceElevated = Color(0xFF111827)
val SurfaceCardAlt = Color(0xFF182235)
val SurfaceDock = Color(0xFF0E1525)
val BorderSubtle = Color(0xFF23304A)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Vibrant Game Accents
val IndigoRoyal = Color(0xFF2563EB)
val IndigoDeep = Color(0xFF1E3A8A)
val CyanNeon = Color(0xFF38BDF8)
val EmeraldNeon = Color(0xFF10B981)
val EmeraldBright = Color(0xFF34D399)
val GoldNeon = Color(0xFFFACC15)
val AmberNeon = Color(0xFFF59E0B)
val RoseNeon = Color(0xFFFB7185)
val CoralRed = Color(0xFFEF4444)
val VioletNeon = Color(0xFFA78BFA)

private val VidaObsidianColorScheme = darkColorScheme(
    primary = CyanNeon,
    onPrimary = ObsidianBg,
    secondary = EmeraldNeon,
    onSecondary = ObsidianBg,
    tertiary = GoldNeon,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCardAlt,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = CoralRed
)

@Composable
fun VidaRealTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VidaObsidianColorScheme,
        content = content
    )
}
