package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class HorizonPalette(
    val isDark: Boolean,
    val bgMain: Color,
    val cardWhite: Color,
    val textPrimaryInk: Color,
    val textSecondaryMutedSlate: Color,
    val accentMutedBlue: Color,
    val accentSoftTint: Color,
    val surfaceSecondary: Color,
    val borderHairline: Color,
    val statusPositive: Color,
    val statusError: Color,
    val disabledControl: Color,
    val cardTintGreen: Color,
    val warningAmber: Color,
    val positiveButtonContainer: Color
)

// Original crisp Horizon Map light palette (aligned with res/values/colors.xml)
val HorizonLightPalette = HorizonPalette(
    isDark = false,
    bgMain = Color(0xFFF9FAFB),
    cardWhite = Color(0xFFFFFFFF),
    textPrimaryInk = Color(0xFF333333),
    textSecondaryMutedSlate = Color(0xFF6B7280),
    accentMutedBlue = Color(0xFF3B82F6),
    accentSoftTint = Color(0xFFEFF6FF),
    surfaceSecondary = Color(0xFFF3F4F6),
    borderHairline = Color(0xFFE5E7EB),
    statusPositive = Color(0xFF10B981),
    statusError = Color(0xFFEF4444),
    disabledControl = Color(0xFFD1D5DB),
    cardTintGreen = Color(0xFFECFDF5),
    warningAmber = Color(0xFFF59E0B),
    positiveButtonContainer = Color(0xFF10B981)
)

val LocalHorizonPalette = staticCompositionLocalOf { HorizonLightPalette }

val BgMain: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.bgMain

val CardWhite: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.cardWhite

val TextPrimaryInk: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.textPrimaryInk

val TextSecondaryMutedSlate: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.textSecondaryMutedSlate

val AccentMutedBlue: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.accentMutedBlue

val AccentSoftTint: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.accentSoftTint

val SurfaceSecondary: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.surfaceSecondary

val BorderHairline: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.borderHairline

val StatusPositive: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.statusPositive

val StatusError: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.statusError

val DisabledControl: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.disabledControl

val CardTintGreen: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.cardTintGreen

val WarningAmber: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.warningAmber

val PositiveButtonContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = LocalHorizonPalette.current.positiveButtonContainer

val AccentOnVibrant = Color.White
