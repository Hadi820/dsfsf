package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Master Prompt — Modern Solid Color & Bold Gradient Design Language
// Primary Brand — Royal Blue
val NeoPrimary = Color(0xFF3046D3)
val NeoPrimaryDark = Color(0xFF2035AE)
val NeoPrimaryLight = Color(0xFF6A8DFF)
val PrimaryBlueGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF3046D3), Color(0xFF6A8DFF))
)

// Secondary — Violet
val NeoSecondary = Color(0xFF7138D8)
val NeoSecondaryDark = Color(0xFF5423B5)
val NeoSecondaryLight = Color(0xFFA16BFF)
val VioletGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF7138D8), Color(0xFFA16BFF))
)

// Success — Emerald Green
val NeoSuccess = Color(0xFF00A982)
val NeoSuccessDark = Color(0xFF008568)
val NeoSuccessLight = Color(0xFF35D6AE)
val EmeraldGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF008568), Color(0xFF35D6AE))
)

// Warning — Orange
val NeoWarning = Color(0xFFF5A623)
val NeoWarningDark = Color(0xFFD98212)
val NeoWarningLight = Color(0xFFFF7C30)
val OrangeGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFF5A623), Color(0xFFFF7C30))
)

// Danger — Red
val NeoDanger = Color(0xFFE74747)
val NeoDangerDark = Color(0xFFC52D3A)
val NeoDangerLight = Color(0xFFFF7777)
val RedGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFC52D3A), Color(0xFFFF7777))
)

// Neutral Color System (slightly grayer background canvas for perfect card contrast)
val NeoCanvas = Color(0xFFECEFF5)
val NeoSurface = Color(0xFFFFFFFF)
val NeoSurfaceMuted = Color(0xFFE6EBF5)
val NeoSurfaceButton = Color(0xFFDCE2EF)
val NeoBorderSubtle = Color(0xFFD5DBEC)

val NeoHeadingText = Color(0xFF172554)
val NeoPrimaryText = Color(0xFF26334D)
val NeoSecondaryText = Color(0xFF64748B)
val NeoMutedText = Color(0xFF8491A5)
val NeoDisabled = Color(0xFFA0A9B8)

// Backward Compatibility Aliases for Existing Codebase Components
val NeoIndigo = NeoPrimary
val NeoIndigoPressed = NeoPrimaryDark
val NeoIndigoBg = Color(0xFFE6EBF8)
val NeoIndigoPill = Color(0xFFD4E0FF)
val NeoIndigoBorder = Color(0xFF6A8DFF)
val NeoIndigoInk = NeoPrimaryDark

val NeoTextPrimary = NeoPrimaryText
val NeoTextSecondary = NeoSecondaryText
val NeoTextMuted = NeoMutedText

val NeoMetallicInkPrimary = Color(0xFF172554)
val NeoMetallicInkSecondary = Color(0xFF64748B)

val NeoEmerald = NeoSuccess
val NeoEmeraldBg = Color(0xFFE6F7F2)
val NeoEmeraldBorder = Color(0xFF35D6AE)
val NeoEmeraldInk = NeoSuccessDark

val NeoAmber = NeoWarning
val NeoAmberBg = Color(0xFFFEF7E6)
val NeoAmberBorder = Color(0xFFF5A623)
val NeoAmberInk = NeoWarningDark

val NeoViolet = NeoSecondary
val NeoVioletBg = Color(0xFFF3EEFC)
val NeoVioletBorder = Color(0xFFA16BFF)
val NeoVioletInk = NeoSecondaryDark

val NeoRed = NeoDanger
val NeoRedBg = Color(0xFFFDF2F2)
val NeoRedBorder = Color(0xFFE74747)
val NeoRedInk = NeoDangerDark

val NeoBlue = Color(0xFF3046D3)
val NeoBlueBg = Color(0xFFE6EBF8)
val NeoBlueBorder = Color(0xFF6A8DFF)
val NeoBlueInk = NeoPrimaryDark

val NeoRose = Color(0xFFE74747)
val NeoRoseBg = Color(0xFFFDF2F2)
val NeoRoseBorder = Color(0xFFFF7777)

val NeoSealCoral = Color(0xFFE74747)
val NeoSealAmber = Color(0xFFF5A623)

// Jewel Bank & Cash Card Gradients
val CardPlatinumTop = NeoPrimary
val CardPlatinumBottom = NeoPrimaryDark
val CardEmeraldTop = Color(0xFF00A982)
val CardEmeraldBottom = Color(0xFF008568)
val CardVioletTop = NeoSecondary
val CardVioletBottom = NeoSecondaryDark
val CardCashTop = NeoWarning
val CardCashBottom = NeoWarningDark

val HeroGradientLight = PrimaryBlueGradient
val AccentGradientViolet = VioletGradient
val AccentGradientEmerald = EmeraldGradient
val AccentGradientBlue = PrimaryBlueGradient
