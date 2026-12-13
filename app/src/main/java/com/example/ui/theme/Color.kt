package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val NothingBlack = Color(0xFF000000)
val NothingSurface = Color(0xFF0E0E11)
val NothingSurfaceElevated = Color(0xFF17171C)
val NothingSurfacePressed = Color(0xFF25252C)
val NothingDisplayDark = Color(0xFF070709)
val NothingGridMinorDark = Color(0xFF15151A)
val NothingGridMajorDark = Color(0xFF1F1F26)
val NothingBorderDark = Color(0xFF2A2A32)
val NothingTextPrimaryDark = Color(0xFFF5F5F7)
val NothingTextSecondaryDark = Color(0xFF93939B)
val NothingTextMutedDark = Color(0xFF5D5D66)

val NothingRed = Color(0xFFD71921)
val NothingRedBright = Color(0xFFFF3B43)
val NothingRedTintDark = Color(0xFF25090C)
val NothingEqualsLight = Color(0xFFECECF0)
val NothingEqualsTextDark = Color(0xFF0A0A0C)

val NothingPaperLight = Color(0xFFF4F4F1)
val NothingSurfaceLight = Color(0xFFE9E9E4)
val NothingKeyLight = Color(0xFFFFFFFF)
val NothingKeyPressedLight = Color(0xFFDFDFD8)
val NothingDisplayLight = Color(0xFFFAFAF7)
val NothingGridMinorLight = Color(0xFFEAEAE4)
val NothingGridMajorLight = Color(0xFFDADAD2)
val NothingBorderLight = Color(0xFFC8C8C0)
val NothingTextPrimaryLight = Color(0xFF0D0D0F)
val NothingTextSecondaryLight = Color(0xFF5A5A62)
val NothingTextMutedLight = Color(0xFF8C8C94)
val NothingRedTintLight = Color(0xFFFBE6E7)
val NothingEqualsDark = Color(0xFF121215)

@Immutable
data class CalcPalette(
    val isDark: Boolean,
    val background: Color,
    val navContainer: Color,
    val surface: Color,
    val keyNumeric: Color,
    val keyFunction: Color,
    val keyOperator: Color,
    val keyClearBg: Color,
    val keyClearBorder: Color,
    val keyClearText: Color,
    val keyEqualsBg: Color,
    val keyEqualsText: Color,
    val displayBg: Color,
    val gridMinor: Color,
    val gridMajor: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentRed: Color,
    val accentRedText: Color,
    val accentRedTint: Color
)

val DarkCalcPalette = CalcPalette(
    isDark = true,
    background = NothingBlack,
    navContainer = NothingSurface,
    surface = NothingSurface,
    keyNumeric = NothingSurfaceElevated,
    keyFunction = Color(0xFF111115),
    keyOperator = Color(0xFF1D1D23),
    keyClearBg = NothingRedTintDark,
    keyClearBorder = NothingRed,
    keyClearText = NothingRedBright,
    keyEqualsBg = NothingEqualsLight,
    keyEqualsText = NothingEqualsTextDark,
    displayBg = NothingDisplayDark,
    gridMinor = NothingGridMinorDark,
    gridMajor = NothingGridMajorDark,
    border = NothingBorderDark,
    borderStrong = Color(0xFF3D3D47),
    textPrimary = NothingTextPrimaryDark,
    textSecondary = NothingTextSecondaryDark,
    textMuted = NothingTextMutedDark,
    accentRed = NothingRed,
    accentRedText = Color.White,
    accentRedTint = NothingRedTintDark
)

val LightCalcPalette = CalcPalette(
    isDark = false,
    background = NothingPaperLight,
    navContainer = NothingSurfaceLight,
    surface = NothingSurfaceLight,
    keyNumeric = NothingKeyLight,
    keyFunction = Color(0xFFE6E6E0),
    keyOperator = Color(0xFFDCDCD5),
    keyClearBg = NothingRedTintLight,
    keyClearBorder = NothingRed,
    keyClearText = NothingRed,
    keyEqualsBg = NothingEqualsDark,
    keyEqualsText = Color.White,
    displayBg = NothingDisplayLight,
    gridMinor = NothingGridMinorLight,
    gridMajor = NothingGridMajorLight,
    border = NothingBorderLight,
    borderStrong = Color(0xFFA0A098),
    textPrimary = NothingTextPrimaryLight,
    textSecondary = NothingTextSecondaryLight,
    textMuted = NothingTextMutedLight,
    accentRed = NothingRed,
    accentRedText = Color.White,
    accentRedTint = NothingRedTintLight
)

val LocalCalcPalette = staticCompositionLocalOf { DarkCalcPalette }
