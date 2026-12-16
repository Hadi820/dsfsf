package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NeoPrimary,
    onPrimary = Color.White,
    primaryContainer = NeoPrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = NeoSecondary,
    onSecondary = Color.White,
    secondaryContainer = NeoSecondaryBackground,
    onSecondaryContainer = NeoPrimaryText,
    tertiary = NeoSuccess,
    onTertiary = Color.White,
    tertiaryContainer = NeoSuccessDark,
    onTertiaryContainer = Color.White,
    background = NeoCanvas,
    onBackground = NeoHeadingText,
    surface = NeoSurface,
    onSurface = NeoPrimaryText,
    surfaceVariant = NeoSecondaryBackground,
    onSurfaceVariant = NeoSecondaryText,
    outline = NeoBorder,
    outlineVariant = NeoInputBorder,
    error = NeoDanger,
    onError = Color.White,
    errorContainer = NeoDangerDark,
    onErrorContainer = Color.White,
)

// Spacing & Radius System
// Small controls: 8.dp | Buttons/Inputs: 9-10.dp | Cards: 14.dp | Modal: 16.dp | Large panels: 18.dp
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

val LocalAppDarkTheme = staticCompositionLocalOf { false }

@Suppress("UNUSED_PARAMETER")
@Composable
fun KalaStudioTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalAppDarkTheme provides false) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

@Composable
fun neoSoftMutedColor(): Color = NeoSecondaryBackground

@Composable
fun neoSoftButtonColor(): Color = NeoSurface

@Composable
fun neoCardBorder(): BorderStroke = BorderStroke(1.dp, NeoBorder)

@Composable
fun neoControlBorder(): BorderStroke = BorderStroke(1.dp, NeoInputBorder)

@Composable
fun neoDividerColor(): Color = NeoBorder

@Composable
fun neoCardShadow(): Dp = 3.dp

@Suppress("UNUSED_PARAMETER")
@Composable
fun neoSemanticBg(lightBg: Color, accent: Color): Color = accent

// Solid semantic fills & white foregrounds — zero pastel washes
fun neoSoftTintFor(accent: Color): Color = when (accent) {
    NeoSuccess, NeoEmerald -> NeoSuccess
    NeoWarning, NeoAmber -> NeoWarning
    NeoSecondary, NeoViolet -> NeoSecondary
    NeoPrimary, NeoBlue, NeoIndigo -> NeoPrimary
    NeoDanger, NeoRed, NeoRose -> NeoDanger
    else -> accent
}

fun neoSoftInkFor(accent: Color): Color = Color.White

fun neoSoftBorderColorFor(accent: Color): Color = when (accent) {
    NeoSuccess, NeoEmerald -> NeoSuccessDark
    NeoWarning, NeoAmber -> NeoWarningDark
    NeoSecondary, NeoViolet -> NeoSecondaryDark
    NeoPrimary, NeoBlue, NeoIndigo -> NeoPrimaryDark
    NeoDanger, NeoRed, NeoRose -> NeoDangerDark
    else -> accent
}

fun neoSoftBorderFor(accent: Color): BorderStroke =
    BorderStroke(1.dp, neoSoftBorderColorFor(accent))

fun neoGradientFor(accent: Color): Brush = when (accent) {
    NeoSuccess, NeoEmerald -> EmeraldGradient
    NeoWarning, NeoAmber -> OrangeGradient
    NeoSecondary, NeoViolet -> VioletGradient
    NeoDanger, NeoRed, NeoRose -> RedGradient
    else -> PrimaryBlueGradient
}
