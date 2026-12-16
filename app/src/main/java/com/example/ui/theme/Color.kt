package com.example.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ============================================================================
// MASTER PROMPT — MODERN SOLID COLOR + BOLD GRADIENT DESIGN SYSTEM
// ============================================================================

// Primary Color — Royal Blue
val NeoPrimary = Color(0xFF3046D3)
val NeoPrimaryDark = Color(0xFF2035AE)
val NeoPrimaryLight = Color(0xFF6A8DFF)

// Secondary Color — Violet
val NeoSecondary = Color(0xFF7138D8)
val NeoSecondaryDark = Color(0xFF5423B5)
val NeoSecondaryLight = Color(0xFFA16BFF)

// Success Color — Emerald Green
val NeoSuccess = Color(0xFF008F6F)
val NeoSuccessDark = Color(0xFF007358)
val NeoSuccessLight = Color(0xFF35D6AE)

// Warning Color — Orange
val NeoWarning = Color(0xFFF5A623)
val NeoWarningDark = Color(0xFFC2560A)
val NeoWarningLight = Color(0xFFFF7C30)

// Danger Color — Red
val NeoDanger = Color(0xFFD9363E)
val NeoDangerDark = Color(0xFFB82430)
val NeoDangerLight = Color(0xFFFF7777)

// Diagonal 135-deg Bold Gradients (high-contrast stops for crisp white text & numbers)
val PrimaryBlueGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF2035AE), Color(0xFF4766EA)),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

val VioletGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF5423B5), Color(0xFF814CEB)),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

val EmeraldGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF006B53), Color(0xFF009673)),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

val OrangeGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFB34700), Color(0xFFDC650E)),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

val RedGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFB32430), Color(0xFFDC3E44)),
    start = Offset(0f, 0f),
    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
)

// Neutral Color System
val NeoMainBackground = Color(0xFFDCE2EE)
val NeoSecondaryBackground = Color(0xFFEFF2F8)
val NeoCanvas = Color(0xFFDCE2EE)
val NeoSurface = Color(0xFFFFFFFF)
val NeoSurfaceMuted = NeoSecondaryBackground
val NeoSurfaceButton = Color(0xFFFFFFFF)
val NeoBorder = Color(0xFFCFD8E6)
val NeoBorderSubtle = NeoBorder
val NeoInputBorder = Color(0xFFC3CDDE)
val NeoTableHeaderBg = NeoSecondaryBackground
val NeoTableHeaderText = Color(0xFF334155)
val NeoTableSelectedRowBg = Color(0xFFEBF0FF)
val NeoSidebarText = Color(0xFF475569)

val NeoHeadingText = Color(0xFF172554)
val NeoPrimaryText = Color(0xFF26334D)
val NeoSecondaryText = Color(0xFF52627A)
val NeoMutedText = Color(0xFF6B7B93)
val NeoDisabled = Color(0xFFA0A9B8)
val NeoDraftGray = Color(0xFF334155)

// Semantic Solid Color Aliases
val NeoIndigo = NeoPrimary
val NeoIndigoPressed = NeoPrimaryDark
val NeoIndigoBg = NeoPrimary
val NeoIndigoPill = NeoPrimaryLight
val NeoIndigoBorder = NeoPrimaryDark
val NeoIndigoInk = Color.White

val NeoTextPrimary = NeoPrimaryText
val NeoTextSecondary = NeoSecondaryText
val NeoTextMuted = NeoMutedText

val NeoMetallicInkPrimary = NeoHeadingText
val NeoMetallicInkSecondary = NeoSecondaryText

val NeoEmerald = NeoSuccess
val NeoEmeraldBg = NeoSuccess
val NeoEmeraldBorder = NeoSuccessDark
val NeoEmeraldInk = Color.White

val NeoAmber = NeoWarning
val NeoAmberBg = NeoWarning
val NeoAmberBorder = NeoWarningDark
val NeoAmberInk = Color.White

val NeoViolet = NeoSecondary
val NeoVioletBg = NeoSecondary
val NeoVioletBorder = NeoSecondaryDark
val NeoVioletInk = Color.White

val NeoRed = NeoDanger
val NeoRedBg = NeoDanger
val NeoRedBorder = NeoDangerDark
val NeoRedInk = Color.White

val NeoBlue = NeoPrimary
val NeoBlueBg = NeoPrimary
val NeoBlueBorder = NeoPrimaryDark
val NeoBlueInk = Color.White

val NeoRose = NeoDanger
val NeoRoseBg = NeoDanger
val NeoRoseBorder = NeoDangerDark

val NeoSealCoral = NeoDanger
val NeoSealAmber = NeoWarning

// Bank & Cash Card Bold Gradients (rich contrast for white card numbers & balances)
val CardPlatinumTop = Color(0xFF1D31A3)
val CardPlatinumBottom = Color(0xFF4361E2)
val CardEmeraldTop = Color(0xFF006B53)
val CardEmeraldBottom = Color(0xFF009673)
val CardVioletTop = Color(0xFF5423B5)
val CardVioletBottom = Color(0xFF8148EE)
val CardCashTop = Color(0xFFB34700)
val CardCashBottom = Color(0xFFD9640A)

val HeroGradientLight = PrimaryBlueGradient
val AccentGradientViolet = VioletGradient
val AccentGradientEmerald = EmeraldGradient
val AccentGradientBlue = PrimaryBlueGradient
