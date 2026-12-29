package com.vidareal.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NavyDeep = Color(0xFF0F172A)
val IndigoRoyal = Color(0xFF1E3A8A)
val SlateDark = Color(0xFF1E293B)
val SlateMuted = Color(0xFF64748B)
val CanvasLight = Color(0xFFF1F5F9)
val CardWhite = Color(0xFFFFFFFF)
val CardBorder = Color(0xFFE2E8F0)

val CyanElectric = Color(0xFF0EA5E9)
val CyanBright = Color(0xFF38BDF8)
val EmeraldMint = Color(0xFF10B981)
val EmeraldSoft = Color(0xFFD1FAE5)
val GoldWarm = Color(0xFFEAB308)
val GoldBright = Color(0xFFFACC15)
val CoralRed = Color(0xFFEF4444)
val CoralSoft = Color(0xFFFEE2E2)
val VioletAccent = Color(0xFF8B5CF6)
val AmberWarm = Color(0xFFF59E0B)

private val VidaLightColorScheme = lightColorScheme(
    primary = IndigoRoyal,
    onPrimary = Color.White,
    secondary = EmeraldMint,
    onSecondary = Color.White,
    tertiary = CyanElectric,
    background = CanvasLight,
    onBackground = NavyDeep,
    surface = CardWhite,
    onSurface = NavyDeep,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = SlateMuted,
    error = CoralRed
)

@Composable
fun VidaRealTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VidaLightColorScheme,
        content = content
    )
}
