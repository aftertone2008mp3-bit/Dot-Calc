package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.CalculatorMode
import com.example.ui.components.LocalFeedbackController
import com.example.ui.components.rememberFeedbackController
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.MoreTool
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.SecretEasterEggScreen
import com.example.ui.screens.SimpleCalculatorScreen
import com.example.ui.theme.DotCalcTheme
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.viewmodel.ConverterViewModel
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DotCalcApp(
    mainViewModel: MainViewModel,
    converterViewModel: ConverterViewModel
) {
    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val calcState by mainViewModel.calcState.collectAsStateWithLifecycle()
    val historyItems by mainViewModel.historyItems.collectAsStateWithLifecycle()
    val historyQuery by mainViewModel.historyQuery.collectAsStateWithLifecycle()
    val easterEggActive by mainViewModel.easterEggActive.collectAsStateWithLifecycle()
    val converterState by converterViewModel.uiState.collectAsStateWithLifecycle()
    val recentConversions by converterViewModel.recentConversions.collectAsStateWithLifecycle()

    val feedback = rememberFeedbackController(
        hapticsEnabled = preferences.hapticsEnabled,
        soundEnabled = preferences.soundEnabled
    )

    var selectedMoreTool by remember { mutableStateOf<MoreTool?>(null) }
    var showHistorySheet by remember { mutableStateOf(false) }

    DotCalcTheme(themeMode = preferences.themeMode) {
        CompositionLocalProvider(LocalFeedbackController provides feedback) {
            val palette = LocalCalcPalette.current

            if (easterEggActive) {
                SecretEasterEggScreen(
                    onBackToCalculator = { mainViewModel.dismissEasterEgg() }
                )
            } else {
                Scaffold(
                    containerColor = palette.background,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 640.dp)
                        ) {
                            // Top Industrial Mode Navigation Bar
                            TopModeNavigationBar(
                                currentMode = preferences.lastMode,
                                onSelectMode = { mode ->
                                    feedback.keyTap()
                                    if (mode != CalculatorMode.MORE) {
                                        selectedMoreTool = null
                                    }
                                    mainViewModel.selectMode(mode)
                                },
                                onQuickSettingsOrGrid = {
                                    feedback.keyTap()
                                    if (preferences.lastMode == CalculatorMode.MORE && selectedMoreTool == MoreTool.SETTINGS) {
                                        selectedMoreTool = null
                                    } else {
                                        mainViewModel.selectMode(CalculatorMode.MORE)
                                        selectedMoreTool = MoreTool.SETTINGS
                                    }
                                }
                            )

                            AnimatedContent(
                                targetState = preferences.lastMode,
                                transitionSpec = {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                                },
                                label = "mode_transition",
                                modifier = Modifier.weight(1f)
                            ) { mode ->
                                when (mode) {
                                    CalculatorMode.SIMPLE -> SimpleCalculatorScreen(
                                        state = calcState,
                                        hasMemory = preferences.hasMemory,
                                        onDigit = mainViewModel::onDigit,
                                        onDecimal = mainViewModel::onDecimalPoint,
                                        onOperator = mainViewModel::onOperator,
                                        onPercent = mainViewModel::onPercent,
                                        onParenthesis = mainViewModel::onParenthesis,
                                        onToggleSign = mainViewModel::onToggleSign,
                                        onBackspace = mainViewModel::onBackspace,
                                        onClearAll = mainViewModel::onClearAll,
                                        onEquals = { mainViewModel.onEquals(CalculatorMode.SIMPLE) },
                                        onMemoryClear = mainViewModel::memoryClear,
                                        onMemoryRecall = mainViewModel::memoryRecall,
                                        onMemoryAdd = mainViewModel::memoryAdd,
                                        onMemorySubtract = mainViewModel::memorySubtract,
                                        onOpenHistory = { showHistorySheet = true }
                                    )

                                    CalculatorMode.SCIENTIFIC -> ScientificCalculatorScreen(
                                        state = calcState,
                                        hasMemory = preferences.hasMemory,
                                        onDigit = mainViewModel::onDigit,
                                        onDecimal = mainViewModel::onDecimalPoint,
                                        onOperator = mainViewModel::onOperator,
                                        onPercent = mainViewModel::onPercent,
                                        onParenthesis = mainViewModel::onParenthesis,
                                        onToggleSign = mainViewModel::onToggleSign,
                                        onBackspace = mainViewModel::onBackspace,
                                        onClearAll = mainViewModel::onClearAll,
                                        onEquals = { mainViewModel.onEquals(CalculatorMode.SCIENTIFIC) },
                                        onFunction = mainViewModel::onFunction,
                                        onConstant = mainViewModel::onConstant,
                                        onPostfix = mainViewModel::onPostfixToken,
                                        onSciNotationE = mainViewModel::onScientificNotationE,
                                        onReciprocal = mainViewModel::onReciprocal,
                                        onToggleSecond = mainViewModel::onToggleSecondFn,
                                        onToggleAngleUnit = mainViewModel::onToggleAngleUnit,
                                        onAnswerInsert = mainViewModel::onAnswerInsert,
                                        onOpenHistory = { showHistorySheet = true }
                                    )

                                    CalculatorMode.CONVERTER -> ConverterScreen(
                                        state = converterState,
                                        recentConversions = recentConversions,
                                        onSelectCategory = converterViewModel::selectCategory,
                                        onSelectFromUnit = converterViewModel::selectFromUnit,
                                        onSelectToUnit = converterViewModel::selectToUnit,
                                        onSwapUnits = converterViewModel::swapUnits,
                                        onKeypadDigit = converterViewModel::onKeypadDigit,
                                        onKeypadNegative = converterViewModel::onKeypadToggleNegative,
                                        onKeypadBackspace = converterViewModel::onKeypadBackspace,
                                        onKeypadClear = converterViewModel::onKeypadClear,
                                        onRefreshCurrency = { converterViewModel.refreshCurrencyRates(true) },
                                        onSaveRecent = converterViewModel::saveCurrentToRecent,
                                        onRestoreRecent = converterViewModel::restoreRecent
                                    )

                                    CalculatorMode.MORE -> MoreScreen(
                                        selectedTool = selectedMoreTool,
                                        onSelectTool = { selectedMoreTool = it },
                                        preferences = preferences,
                                        historyItems = historyItems,
                                        historyQuery = historyQuery,
                                        onHistoryQueryChange = mainViewModel::updateHistoryQuery,
                                        onSelectHistoryItem = { item ->
                                            mainViewModel.loadFromHistory(item, loadResult = true)
                                            val targetMode = if (item.mode == CalculatorMode.SCIENTIFIC.name) {
                                                CalculatorMode.SCIENTIFIC
                                            } else {
                                                CalculatorMode.SIMPLE
                                            }
                                            selectedMoreTool = null
                                            mainViewModel.selectMode(targetMode)
                                        },
                                        onDeleteHistoryItem = mainViewModel::deleteHistoryItem,
                                        onClearHistory = mainViewModel::clearAllHistory,
                                        onRecordProgrammerHistory = { expr, res ->
                                            mainViewModel.recordCustomCalculation(expr, res, "PROGRAMMER")
                                        },
                                        onSoundChange = mainViewModel::setSoundEnabled,
                                        onHapticsChange = mainViewModel::setHapticsEnabled,
                                        onThemeChange = mainViewModel::setThemeMode,
                                        onPrecisionChange = mainViewModel::setDecimalPrecision,
                                        onDefaultAngleChange = mainViewModel::setDefaultAngleUnit
                                    )
                                }
                            }
                        }
                    }

                    if (showHistorySheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showHistorySheet = false },
                            containerColor = palette.surface,
                            contentColor = palette.textPrimary
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(480.dp)
                            ) {
                                Text(
                                    text = "CALCULATION HISTORY",
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 14.sp,
                                    color = palette.accentRed,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                                HistoryScreen(
                                    items = historyItems,
                                    query = historyQuery,
                                    onQueryChange = mainViewModel::updateHistoryQuery,
                                    onSelectHistoryItem = { item ->
                                        mainViewModel.loadFromHistory(item, loadResult = true)
                                        showHistorySheet = false
                                    },
                                    onDeleteItem = mainViewModel::deleteHistoryItem,
                                    onClearAll = mainViewModel::clearAllHistory,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopModeNavigationBar(
    currentMode: CalculatorMode,
    onSelectMode: (CalculatorMode) -> Unit,
    onQuickSettingsOrGrid: () -> Unit
) {
    val palette = LocalCalcPalette.current
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.navContainer,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(scrollState)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CalculatorMode.entries.forEach { mode ->
                    val selected = currentMode == mode
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) palette.accentRed else palette.navContainer,
                        modifier = Modifier
                            .testTag("nav_${mode.name.lowercase()}")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectMode(mode) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentRedText)
                                )
                            }
                            Text(
                                text = mode.label,
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 11.sp,
                                color = if (selected) palette.accentRedText else palette.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Compact settings/grid icon on the right
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.navContainer,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .size(48.dp)
                .testTag("nav_settings_btn")
                .clip(RoundedCornerShape(16.dp))
                .clickable { onQuickSettingsOrGrid() }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (currentMode == CalculatorMode.MORE) Icons.Outlined.GridView else Icons.Outlined.Settings,
                    contentDescription = "Settings and utility grid",
                    tint = if (currentMode == CalculatorMode.MORE) palette.accentRed else palette.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
