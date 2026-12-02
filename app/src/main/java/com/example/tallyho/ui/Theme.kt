package com.example.tallyho.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Purple + sunshine yellow, matching the TallyHo logo. Text colours keep good contrast in both themes.
private val LightColors = lightColorScheme(
    primary = Color(0xFF6A1BE0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF260068),
    secondary = Color(0xFFFFC83D),
    onSecondary = Color(0xFF3B2F00),
    secondaryContainer = Color(0xFFFFEDB3),
    onSecondaryContainer = Color(0xFF3B2F00),
    background = Color(0xFFFBF8FF),
    surface = Color(0xFFFBF8FF),
    surfaceVariant = Color(0xFFE9DFF7),
    onSurfaceVariant = Color(0xFF4A4458)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFCDB4FF),
    onPrimary = Color(0xFF2A0A6B),
    primaryContainer = Color(0xFF4A1FA8),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFFFD65C),
    onSecondary = Color(0xFF3B2F00),
    secondaryContainer = Color(0xFF5C4A00),
    onSecondaryContainer = Color(0xFFFFEDB3),
    background = Color(0xFF140B26),
    surface = Color(0xFF140B26),
    surfaceVariant = Color(0xFF2E2447),
    onSurfaceVariant = Color(0xFFCFC6E0)
)

// Rounder corners everywhere for a friendly, game-like feel
private val GameShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

private val base = Typography()
private val GameTypography = Typography(
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.Bold)
)

@Composable
fun TallyHoTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = GameTypography,
        shapes = GameShapes,
        content = content
    )
}
