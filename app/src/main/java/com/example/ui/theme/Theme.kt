package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = NeoObsidian,
    onPrimary = Color.White,
    primaryContainer = NeoSurfaceButton,
    onPrimaryContainer = NeoTextPrimary,
    secondary = NeoTextSecondary,
    onSecondary = Color.White,
    secondaryContainer = NeoSurfaceMuted,
    onSecondaryContainer = NeoTextPrimary,
    tertiary = NeoEmerald,
    onTertiary = Color.White,
    tertiaryContainer = NeoEmeraldBg,
    onTertiaryContainer = NeoEmerald,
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
    onErrorContainer = NeoRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = NeoObsidian,
    primaryContainer = NeoDarkSurfaceMuted,
    onPrimaryContainer = NeoDarkTextPrimary,
    secondary = NeoDarkTextSecondary,
    onSecondary = NeoDarkCanvas,
    secondaryContainer = NeoDarkSurfaceMuted,
    onSecondaryContainer = NeoDarkTextPrimary,
    tertiary = Color(0xFF10B981),
    onTertiary = NeoObsidian,
    background = NeoDarkCanvas,
    onBackground = NeoDarkTextPrimary,
    surface = NeoDarkSurface,
    onSurface = NeoDarkTextPrimary,
    surfaceVariant = NeoDarkSurfaceMuted,
    onSurfaceVariant = NeoDarkTextSecondary,
    outline = NeoDarkBorder,
    outlineVariant = NeoDarkSurfaceMuted,
    error = Color(0xFFF87171),
    onError = NeoDarkCanvas,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LocalAppDarkTheme = staticCompositionLocalOf { false }

@Composable
fun KalaStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalAppDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}

@Composable
fun neoSoftMutedColor(): Color {
    return if (LocalAppDarkTheme.current) NeoDarkSurfaceMuted else NeoSurfaceMuted
}

@Composable
fun neoSoftButtonColor(): Color {
    return if (LocalAppDarkTheme.current) NeoDarkSurfaceMuted else NeoSurfaceButton
}

@Composable
fun neoCardBorder(): BorderStroke {
    return BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
}

@Composable
fun neoControlBorder(): BorderStroke {
    return BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
}

@Composable
fun neoCardShadow(): Dp {
    return if (LocalAppDarkTheme.current) 0.dp else 2.dp
}

@Composable
fun neoSemanticBg(lightBg: Color, accent: Color): Color {
    if (!LocalAppDarkTheme.current) return lightBg
    return when (accent) {
        NeoEmerald -> Color(0xFF0E3326)
        NeoViolet -> Color(0xFF281A45)
        NeoAmber -> Color(0xFF3A240A)
        NeoRed -> Color(0xFF3B1519)
        NeoBlue -> Color(0xFF0E2B3D)
        else -> NeoDarkSurfaceMuted
    }
}
