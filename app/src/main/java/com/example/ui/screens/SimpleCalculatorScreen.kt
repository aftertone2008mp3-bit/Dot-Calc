package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.CalculatorMode
import com.example.ui.components.KeyVariant
import com.example.ui.components.LocalFeedbackController
import com.example.ui.components.NothingCalcButton
import com.example.ui.components.NothingDisplayBox
import com.example.ui.viewmodel.CalculatorUiState

@Composable
fun SimpleCalculatorScreen(
    state: CalculatorUiState,
    hasMemory: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onParenthesis: (String) -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feedback = LocalFeedbackController.current
    val trailingOp = state.expression.lastOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Zero, Key.NumPad0 -> { onDigit("0"); true }
                    Key.One, Key.NumPad1 -> { onDigit("1"); true }
                    Key.Two, Key.NumPad2 -> { onDigit("2"); true }
                    Key.Three, Key.NumPad3 -> { onDigit("3"); true }
                    Key.Four, Key.NumPad4 -> { onDigit("4"); true }
                    Key.Five, Key.NumPad5 -> {
                        if (event.isShiftPressed) onPercent() else onDigit("5")
                        true
                    }
                    Key.Six, Key.NumPad6 -> { onDigit("6"); true }
                    Key.Seven, Key.NumPad7 -> { onDigit("7"); true }
                    Key.Eight, Key.NumPad8 -> {
                        if (event.isShiftPressed) onOperator("×") else onDigit("8")
                        true
                    }
                    Key.Nine, Key.NumPad9 -> {
                        if (event.isShiftPressed) onParenthesis("(") else onDigit("9")
                        true
                    }
                    Key.Period, Key.NumPadDot -> { onDecimal(); true }
                    Key.Plus, Key.NumPadAdd -> { onOperator("+"); true }
                    Key.Minus, Key.NumPadSubtract -> { onOperator("−"); true }
                    Key.Multiply, Key.NumPadMultiply -> { onOperator("×"); true }
                    Key.Slash, Key.NumPadDivide -> { onOperator("÷"); true }
                    Key.Equals -> {
                        if (event.isShiftPressed) onOperator("+") else onEquals()
                        true
                    }
                    Key.Enter, Key.NumPadEnter -> { onEquals(); true }
                    Key.Backspace -> { onBackspace(); true }
                    Key.Escape, Key.Delete -> { onClearAll(); true }
                    else -> false
                }
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NothingDisplayBox(
            expression = state.expression,
            result = state.liveResult,
            errorMessage = state.errorMessage,
            hasMemory = hasMemory,
            badgeLabel = CalculatorMode.SIMPLE.label,
            onCopyClick = {
                val toCopy = state.errorMessage ?: state.liveResult
                feedback?.copyToClipboard("Result", toCopy)
            },
            onHistoryClick = onOpenHistory,
            modifier = Modifier.weight(0.32f)
        )

        // Memory + Parentheses Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NothingCalcButton(
                label = "MC",
                onClick = onMemoryClear,
                variant = KeyVariant.FUNCTION,
                fontSize = 13.sp,
                cornerRadius = 12.dp,
                testTag = "btn_mc",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            NothingCalcButton(
                label = "MR",
                onClick = onMemoryRecall,
                variant = KeyVariant.FUNCTION,
                fontSize = 13.sp,
                cornerRadius = 12.dp,
                testTag = "btn_mr",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            NothingCalcButton(
                label = "M+",
                onClick = onMemoryAdd,
                variant = KeyVariant.FUNCTION,
                fontSize = 13.sp,
                cornerRadius = 12.dp,
                testTag = "btn_m_plus",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            NothingCalcButton(
                label = "M-",
                onClick = onMemorySubtract,
                variant = KeyVariant.FUNCTION,
                fontSize = 13.sp,
                cornerRadius = 12.dp,
                testTag = "btn_m_minus",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            NothingCalcButton(
                label = "(",
                onClick = { onParenthesis("(") },
                variant = KeyVariant.FUNCTION,
                fontSize = 16.sp,
                cornerRadius = 12.dp,
                testTag = "btn_paren_open",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            NothingCalcButton(
                label = ")",
                onClick = { onParenthesis(")") },
                variant = KeyVariant.FUNCTION,
                fontSize = 16.sp,
                cornerRadius = 12.dp,
                testTag = "btn_paren_close",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Main 4x5 Keypad
        Column(
            modifier = Modifier.weight(0.68f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NothingCalcButton("AC", onClearAll, Modifier.weight(1f).fillMaxHeight(), KeyVariant.CLEAR, testTag = "btn_ac", fontSize = 20.sp)
                NothingCalcButton("+/−", onToggleSign, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "btn_sign", fontSize = 19.sp)
                NothingCalcButton("%", onPercent, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "btn_percent", fontSize = 21.sp)
                NothingCalcButton(
                    "÷",
                    { onOperator("÷") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '÷') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "btn_div",
                    fontSize = 26.sp
                )
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NothingCalcButton("7", { onDigit("7") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_7", fontSize = 24.sp)
                NothingCalcButton("8", { onDigit("8") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_8", fontSize = 24.sp)
                NothingCalcButton("9", { onDigit("9") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_9", fontSize = 24.sp)
                NothingCalcButton(
                    "×",
                    { onOperator("×") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '×') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "btn_mul",
                    fontSize = 24.sp
                )
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NothingCalcButton("4", { onDigit("4") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_4", fontSize = 24.sp)
                NothingCalcButton("5", { onDigit("5") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_5", fontSize = 24.sp)
                NothingCalcButton("6", { onDigit("6") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_6", fontSize = 24.sp)
                NothingCalcButton(
                    "−",
                    { onOperator("−") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '−') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "btn_sub",
                    fontSize = 26.sp
                )
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NothingCalcButton("1", { onDigit("1") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_1", fontSize = 24.sp)
                NothingCalcButton("2", { onDigit("2") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_2", fontSize = 24.sp)
                NothingCalcButton("3", { onDigit("3") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_3", fontSize = 24.sp)
                NothingCalcButton(
                    "+",
                    { onOperator("+") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '+') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "btn_add",
                    fontSize = 26.sp
                )
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NothingCalcButton("0", { onDigit("0") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_0", fontSize = 24.sp)
                NothingCalcButton(".", onDecimal, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "btn_dot", fontSize = 24.sp)
                NothingCalcButton("DEL", onBackspace, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "btn_del", fontSize = 15.sp)
                NothingCalcButton("=", onEquals, Modifier.weight(1f).fillMaxHeight(), KeyVariant.EQUALS, testTag = "btn_equals", fontSize = 26.sp)
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
