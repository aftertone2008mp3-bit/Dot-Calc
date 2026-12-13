package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CalculationHistoryEntity
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.UserPreferences
import com.example.engine.AngleUnit
import com.example.ui.components.LocalFeedbackController
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily

enum class MoreTool(
    val title: String,
    val subtitle: String,
    val code: String,
    val icon: ImageVector
) {
    PROGRAMMER("PROGRAMMER", "BIN / OCT / DEC / HEX", "01", Icons.Outlined.Code),
    PERCENTAGE("PERCENTAGE", "RATES & CHANGE %", "02", Icons.Outlined.Percent),
    GST("GST CALC", "INDIAN TAX SLABS", "03", Icons.Outlined.ReceiptLong),
    DATE("DATE CALC", "DIFF & DAY OFFSET", "04", Icons.Outlined.CalendarMonth),
    HISTORY("HISTORY", "SEARCH & REUSE", "05", Icons.Outlined.History),
    SETTINGS("SETTINGS", "SOUND, THEME & PRECISION", "06", Icons.Outlined.Settings)
}

@Composable
fun MoreScreen(
    selectedTool: MoreTool?,
    onSelectTool: (MoreTool?) -> Unit,
    preferences: UserPreferences,
    historyItems: List<CalculationHistoryEntity>,
    historyQuery: String,
    onHistoryQueryChange: (String) -> Unit,
    onSelectHistoryItem: (CalculationHistoryEntity) -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onRecordProgrammerHistory: (String, String) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onPrecisionChange: (Int) -> Unit,
    onDefaultAngleChange: (AngleUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current

    if (selectedTool != null) {
        BackHandler {
            onSelectTool(null)
        }
        Column(modifier = modifier.fillMaxSize()) {
            // Industrial Back Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .testTag("more_back_btn")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            feedback?.keyTap()
                            onSelectTool(null)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to utilities",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("MORE", fontFamily = DotMatrixFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                    }
                }
                Text(
                    text = selectedTool.title,
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 16.sp,
                    color = palette.textPrimary
                )
            }

            when (selectedTool) {
                MoreTool.PROGRAMMER -> ProgrammerScreen(
                    onRecordHistory = onRecordProgrammerHistory,
                    modifier = Modifier.weight(1f)
                )
                MoreTool.PERCENTAGE -> PercentageCalculatorScreen(
                    precision = preferences.decimalPrecision,
                    modifier = Modifier.weight(1f)
                )
                MoreTool.GST -> GstCalculatorScreen(
                    modifier = Modifier.weight(1f)
                )
                MoreTool.DATE -> DateCalculatorScreen(
                    modifier = Modifier.weight(1f)
                )
                MoreTool.HISTORY -> HistoryScreen(
                    items = historyItems,
                    query = historyQuery,
                    onQueryChange = onHistoryQueryChange,
                    onSelectHistoryItem = onSelectHistoryItem,
                    onDeleteItem = onDeleteHistoryItem,
                    onClearAll = onClearHistory,
                    modifier = Modifier.weight(1f)
                )
                MoreTool.SETTINGS -> SettingsScreen(
                    preferences = preferences,
                    onSoundChange = onSoundChange,
                    onHapticsChange = onHapticsChange,
                    onThemeChange = onThemeChange,
                    onPrecisionChange = onPrecisionChange,
                    onDefaultAngleChange = onDefaultAngleChange,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "UTILITY MODULES",
                fontFamily = SpaceMonoFontFamily,
                fontSize = 11.sp,
                color = palette.textSecondary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(MoreTool.entries, key = { it.name }) { tool ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .testTag("more_card_${tool.name.lowercase()}")
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                feedback?.keyTap()
                                onSelectTool(tool)
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.keyNumeric,
                                    border = BorderStroke(1.dp, palette.border)
                                ) {
                                    Icon(
                                        imageVector = tool.icon,
                                        contentDescription = tool.title,
                                        tint = palette.accentRed,
                                        modifier = Modifier.padding(8.dp).size(20.dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentRed)
                                    )
                                    Text(
                                        text = tool.code,
                                        fontFamily = SpaceMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = palette.textMuted
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = tool.title,
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 14.sp,
                                    color = palette.textPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tool.subtitle,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
