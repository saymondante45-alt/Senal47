package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AnalogHorrorColorScheme = darkColorScheme(
    primary = PhosphorGreen,
    onPrimary = CrtVoidBlack,
    primaryContainer = PhosphorGreenDim,
    onPrimaryContainer = StaticWhite,
    secondary = VhsAmber,
    onSecondary = CrtVoidBlack,
    secondaryContainer = VhsAmberDim,
    onSecondaryContainer = StaticWhite,
    tertiary = SignalCrimson,
    onTertiary = StaticWhite,
    tertiaryContainer = SignalCrimsonDark,
    onTertiaryContainer = StaticWhite,
    background = CrtVoidBlack,
    onBackground = StaticWhite,
    surface = CrtBezelDark,
    onSurface = StaticWhite,
    surfaceVariant = CrtSurface,
    onSurfaceVariant = StaticMuted,
    surfaceContainer = CrtSurface,
    surfaceContainerHigh = CrtSurfaceElevated,
    outline = CrtBorder,
    outlineVariant = StaticSubtle,
    error = SignalCrimson,
    onError = StaticWhite,
    errorContainer = SignalCrimsonDark,
    onErrorContainer = StaticWhite
)

private val AnalogShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

@Composable
fun Senal47Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AnalogHorrorColorScheme,
        typography = AppTypography,
        shapes = AnalogShapes,
        content = content
    )
}
