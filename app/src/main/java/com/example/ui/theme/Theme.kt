package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LegendDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = StadiumVoid,
    primaryContainer = GoldDark,
    onPrimaryContainer = TextPrimary,
    secondary = PitchEmerald,
    onSecondary = StadiumVoid,
    secondaryContainer = PitchEmeraldDark,
    onSecondaryContainer = TextPrimary,
    tertiary = StadiumCyan,
    onTertiary = StadiumVoid,
    background = StadiumVoid,
    onBackground = TextPrimary,
    surface = StadiumNavy,
    onSurface = TextPrimary,
    surfaceVariant = StadiumSlate,
    onSurfaceVariant = TextSecondary,
    outline = StadiumBorder,
    error = ShootCrimson,
    onError = TextPrimary
)

private val LegendShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun FootballLegendTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LegendDarkColorScheme,
        typography = AppTypography,
        shapes = LegendShapes,
        content = content
    )
}
