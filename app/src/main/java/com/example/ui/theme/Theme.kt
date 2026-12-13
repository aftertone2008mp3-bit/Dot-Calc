package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.data.preferences.AppThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = NothingRed,
    onPrimary = NothingTextPrimaryDark,
    secondary = NothingEqualsLight,
    onSecondary = NothingEqualsTextDark,
    tertiary = NothingRedBright,
    background = NothingBlack,
    onBackground = NothingTextPrimaryDark,
    surface = NothingSurface,
    onSurface = NothingTextPrimaryDark,
    surfaceVariant = NothingSurfaceElevated,
    onSurfaceVariant = NothingTextSecondaryDark,
    outline = NothingBorderDark,
    error = NothingRedBright,
    onError = NothingTextPrimaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = NothingRed,
    onPrimary = NothingKeyLight,
    secondary = NothingEqualsDark,
    onSecondary = NothingKeyLight,
    tertiary = NothingRed,
    background = NothingPaperLight,
    onBackground = NothingTextPrimaryLight,
    surface = NothingSurfaceLight,
    onSurface = NothingTextPrimaryLight,
    surfaceVariant = NothingKeyLight,
    onSurfaceVariant = NothingTextSecondaryLight,
    outline = NothingBorderLight,
    error = NothingRed,
    onError = NothingKeyLight
)

@Composable
fun DotCalcTheme(
    themeMode: AppThemeMode = AppThemeMode.AMOLED_DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.AMOLED_DARK -> true
        AppThemeMode.HIGH_CONTRAST_LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val palette = if (useDark) DarkCalcPalette else LightCalcPalette
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalCalcPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
