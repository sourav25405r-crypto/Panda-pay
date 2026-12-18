package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PandaMidnightColorScheme =
  darkColorScheme(
    primary = IndigoAccent,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = IndigoBright,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainer,
    onSecondaryContainer = Color(0xFFDDE1FF),
    tertiary = RunningGreen,
    onTertiary = MidnightBg,
    tertiaryContainer = RunningGreenContainer,
    onTertiaryContainer = Color(0xFFBBF7D0),
    background = MidnightBg,
    onBackground = TextWhite,
    surface = MidnightSurface,
    onSurface = TextWhite,
    surfaceVariant = MidnightSurfaceElevated,
    onSurfaceVariant = TextMuted,
    outline = MidnightOutline,
    error = CoralDanger,
    onError = MidnightBg,
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFECDD3),
  )

val PandaPayShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
  )

@Composable
fun PandaPayTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = PandaMidnightColorScheme,
    typography = PandaPayTypography,
    shapes = PandaPayShapes,
    content = content,
  )
}
