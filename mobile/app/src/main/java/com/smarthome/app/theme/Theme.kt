package com.smarthome.app.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Flat panel palette, always-on regardless of system theme — the brutalist
// look depends on fixed high-contrast ink/paper, not adaptive color.
private val BrutalColors = lightColorScheme(
    primary = Volt,
    onPrimary = PanelWhite,
    secondary = Hazard,
    onSecondary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = PanelWhite,
    onSurface = Ink,
    surfaceVariant = Paper,
    onSurfaceVariant = Ink,
    error = StatusError,
    onError = PanelWhite,
    outline = Ink
)

// Zero corner radius everywhere — Material components (sheets, cards) stay
// hard-edged without needing per-component shape overrides.
private val BrutalShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

@Composable
fun SmartHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BrutalColors, typography = SmartHomeTypography, shapes = BrutalShapes, content = content)
}
