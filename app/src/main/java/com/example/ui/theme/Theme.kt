package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private fun paletteToLightColorScheme(palette: HorizonPalette) = lightColorScheme(
    primary = palette.accentMutedBlue,
    onPrimary = Color.White,
    primaryContainer = palette.accentSoftTint,
    onPrimaryContainer = palette.textPrimaryInk,
    secondary = palette.statusPositive,
    onSecondary = Color.White,
    secondaryContainer = palette.surfaceSecondary,
    onSecondaryContainer = palette.textPrimaryInk,
    tertiary = palette.accentMutedBlue,
    onTertiary = Color.White,
    background = palette.bgMain,
    onBackground = palette.textPrimaryInk,
    surface = palette.cardWhite,
    onSurface = palette.textPrimaryInk,
    surfaceVariant = palette.surfaceSecondary,
    onSurfaceVariant = palette.textSecondaryMutedSlate,
    outline = palette.borderHairline,
    outlineVariant = palette.borderHairline,
    error = palette.statusError,
    onError = Color.White,
    surfaceContainerLowest = palette.cardWhite,
    surfaceContainerLow = palette.bgMain,
    surfaceContainer = palette.surfaceSecondary,
    surfaceContainerHigh = palette.surfaceSecondary,
    surfaceContainerHighest = palette.borderHairline
)

private val HorizonShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = HorizonLightPalette
    val colorScheme = paletteToLightColorScheme(palette)

    CompositionLocalProvider(LocalHorizonPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = HorizonShapes,
            content = content
        )
    }
}
