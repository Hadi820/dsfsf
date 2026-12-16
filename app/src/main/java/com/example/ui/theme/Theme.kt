package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NeoIndigo,
    onPrimary = Color.White,
    primaryContainer = NeoIndigoBg,
    onPrimaryContainer = NeoIndigoInk,
    secondary = NeoTextSecondary,
    onSecondary = Color.White,
    secondaryContainer = NeoSurfaceMuted,
    onSecondaryContainer = NeoTextPrimary,
    tertiary = NeoEmerald,
    onTertiary = Color.White,
    tertiaryContainer = NeoEmeraldBg,
    onTertiaryContainer = NeoEmeraldInk,
    background = NeoCanvas,
    onBackground = NeoTextPrimary,
    surface = NeoSurface,
    onSurface = NeoTextPrimary,
    surfaceVariant = NeoSurfaceMuted,
    onSurfaceVariant = NeoTextSecondary,
    outline = NeoBorderSubtle,
    outlineVariant = NeoSurfaceButton,
    error = NeoRed,
    onError = Color.White,
    errorContainer = NeoRedBg,
    onErrorContainer = NeoRedInk,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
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
fun neoSoftMutedColor(): Color = NeoSurfaceMuted

@Composable
fun neoSoftButtonColor(): Color = NeoSurfaceButton

@Composable
fun neoCardBorder(): BorderStroke {
    return BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
}

@Composable
fun neoControlBorder(): BorderStroke {
    return BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
}

@Composable
fun neoDividerColor(): Color {
    return MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)
}

@Composable
fun neoCardShadow(): Dp = 2.dp

@Suppress("UNUSED_PARAMETER")
@Composable
fun neoSemanticBg(lightBg: Color, accent: Color): Color = lightBg

fun neoSoftTintFor(accent: Color): Color = when (accent) {
    NeoEmerald -> NeoEmeraldBg
    NeoAmber -> NeoAmberBg
    NeoViolet -> NeoVioletBg
    NeoBlue -> NeoBlueBg
    NeoRed -> NeoRedBg
    NeoRose -> NeoRoseBg
    NeoIndigo -> NeoIndigoBg
    else -> accent.copy(alpha = 0.16f)
}

fun neoSoftInkFor(accent: Color): Color = when (accent) {
    NeoEmerald -> NeoEmeraldInk
    NeoAmber -> NeoAmberInk
    NeoViolet -> NeoVioletInk
    NeoBlue -> NeoBlueInk
    NeoRed -> NeoRedInk
    NeoIndigo -> NeoIndigoInk
    else -> accent
}

fun neoSoftBorderColorFor(accent: Color): Color = when (accent) {
    NeoEmerald -> NeoEmeraldBorder
    NeoAmber -> NeoAmberBorder
    NeoViolet -> NeoVioletBorder
    NeoBlue -> NeoBlueBorder
    NeoRed -> NeoRedBorder
    NeoRose -> NeoRoseBorder
    NeoIndigo -> NeoIndigoBorder
    else -> accent.copy(alpha = 0.34f)
}

fun neoSoftBorderFor(accent: Color): BorderStroke =
    BorderStroke(1.dp, neoSoftBorderColorFor(accent))
