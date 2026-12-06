package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CrowdClockColorScheme =
  lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyLightContainer,
    onPrimaryContainer = NavyPrimary,
    secondary = QuietGreen,
    onSecondary = Color.White,
    secondaryContainer = QuietGreenSoft,
    onSecondaryContainer = QuietGreen,
    tertiary = MediumAmber,
    onTertiary = NavyPrimary,
    tertiaryContainer = MediumAmberSoft,
    onTertiaryContainer = MediumAmberText,
    error = BusyCoral,
    onError = Color.White,
    errorContainer = BusyCoralSoft,
    onErrorContainer = BusyCoral,
    background = CreamBackground,
    onBackground = NavyPrimary,
    surface = CardWhite,
    onSurface = NavyPrimary,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = NavyMuted,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
  )

val CrowdClockShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
  )

@Composable
fun CrowdClockTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = CrowdClockColorScheme,
    typography = CrowdClockTypography,
    shapes = CrowdClockShapes,
    content = content,
  )
}
