package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.UserPreferences
import com.example.engine.AngleUnit
import com.example.ui.components.NothingChip
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSoundChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onPrecisionChange: (Int) -> Unit,
    onDefaultAngleChange: (AngleUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tactile Feedback
        SettingsSectionCard(title = "TACTILE & AUDIO") {
            SettingsSwitchRow(
                title = "Haptic Feedback",
                subtitle = "Vibrate lightly on key presses",
                checked = preferences.hapticsEnabled,
                onCheckedChange = onHapticsChange,
                testTag = "setting_haptics"
            )
            HorizontalDivider(color = palette.border)
            SettingsSwitchRow(
                title = "Key Click Sound",
                subtitle = "Play crisp industrial click audio",
                checked = preferences.soundEnabled,
                onCheckedChange = onSoundChange,
                testTag = "setting_sound"
            )
        }

        // Theme Preferences
        SettingsSectionCard(title = "APPEARANCE") {
            Text(
                text = "DISPLAY THEME",
                fontFamily = SpaceMonoFontFamily,
                fontSize = 11.sp,
                color = palette.textSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    NothingChip(
                        label = mode.label,
                        selected = preferences.themeMode == mode,
                        onClick = { onThemeChange(mode) },
                        modifier = Modifier.weight(1f),
                        testTag = "setting_theme_${mode.name.lowercase()}"
                    )
                }
            }
        }

        // Calculation Defaults
        SettingsSectionCard(title = "MATHEMATICS") {
            Text(
                text = "DEFAULT ANGLE UNIT",
                fontFamily = SpaceMonoFontFamily,
                fontSize = 11.sp,
                color = palette.textSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AngleUnit.entries.forEach { unit ->
                    NothingChip(
                        label = unit.name,
                        selected = preferences.defaultAngleUnit == unit,
                        onClick = { onDefaultAngleChange(unit) },
                        modifier = Modifier.weight(1f),
                        testTag = "setting_angle_${unit.name.lowercase()}"
                    )
                }
            }
            HorizontalDivider(color = palette.border)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DECIMAL PRECISION",
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
                Text(
                    text = "${preferences.decimalPrecision} DIGITS",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 13.sp,
                    color = palette.accentRed,
                    modifier = Modifier.testTag("setting_precision_label")
                )
            }
            Slider(
                value = preferences.decimalPrecision.toFloat(),
                onValueChange = { onPrecisionChange(it.roundToInt()) },
                valueRange = 2f..12f,
                steps = 9,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accentRed,
                    activeTrackColor = palette.accentRed,
                    inactiveTrackColor = palette.border
                ),
                modifier = Modifier.testTag("setting_precision_slider")
            )
        }

        // Privacy Information
        SettingsSectionCard(title = "PRIVACY") {
            Text(
                text = "All standard, scientific, programmer, GST, percentage, date, and unit calculations execute 100% offline on your device. Calculation history and preferences remain strictly local. Network requests occur only when refreshing live Currency exchange rates.",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                color = palette.textSecondary,
                lineHeight = 18.sp
            )
        }

        // About
        SettingsSectionCard(title = "ABOUT DOT CALC") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("APPLICATION", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                Text("DOT CALC", fontFamily = DotMatrixFontFamily, fontSize = 12.sp, color = palette.textPrimary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("VERSION", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                Text("1.0.0", fontFamily = MonoFontFamily, fontSize = 12.sp, color = palette.textPrimary)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Monochrome AMOLED utility engineered for precision arithmetic, scientific analysis, and industrial clarity.",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                color = palette.textMuted,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalCalcPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                fontFamily = DotMatrixFontFamily,
                fontSize = 12.sp,
                color = palette.accentRed
            )
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalCalcPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontFamily = MonoFontFamily, fontSize = 14.sp, color = palette.textPrimary)
            Text(subtitle, fontFamily = MonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.accentRedText,
                checkedTrackColor = palette.accentRed,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.keyFunction,
                uncheckedBorderColor = palette.border
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
