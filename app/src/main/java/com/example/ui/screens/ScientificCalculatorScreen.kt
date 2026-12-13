package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.KeyVariant
import com.example.ui.components.LocalFeedbackController
import com.example.ui.components.NothingCalcButton
import com.example.ui.components.NothingDisplayBox
import com.example.ui.viewmodel.CalculatorUiState

@Composable
fun ScientificCalculatorScreen(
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
    onFunction: (String) -> Unit,
    onConstant: (String) -> Unit,
    onPostfix: (String) -> Unit,
    onSciNotationE: () -> Unit,
    onReciprocal: () -> Unit,
    onToggleSecond: () -> Unit,
    onToggleAngleUnit: () -> Unit,
    onAnswerInsert: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feedback = LocalFeedbackController.current
    val trailingOp = state.expression.lastOrNull()
    val sec = state.isSecondFn

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NothingDisplayBox(
            expression = state.expression,
            result = state.liveResult,
            errorMessage = state.errorMessage,
            angleUnit = state.angleUnit,
            onToggleAngleUnit = onToggleAngleUnit,
            hasMemory = hasMemory,
            onCopyClick = {
                val toCopy = state.errorMessage ?: state.liveResult
                feedback?.copyToClipboard("Result", toCopy)
            },
            onHistoryClick = onOpenHistory,
            modifier = Modifier.weight(0.31f)
        )

        // 5-Column x 8-Row Scientific Keypad
        Column(
            modifier = Modifier.weight(0.69f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val r = 13.dp
            // Row 1: 2nd, DEG/RAD, (, ), AC
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton(
                    label = "2nd",
                    onClick = onToggleSecond,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = if (sec) KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION,
                    testTag = "sci_btn_2nd",
                    fontSize = 13.sp,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = state.angleUnit.name,
                    onClick = onToggleAngleUnit,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_angle",
                    fontSize = 13.sp,
                    cornerRadius = r
                )
                NothingCalcButton("(", { onParenthesis("(") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_open", fontSize = 15.sp, cornerRadius = r)
                NothingCalcButton(")", { onParenthesis(")") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_close", fontSize = 15.sp, cornerRadius = r)
                NothingCalcButton("AC", onClearAll, Modifier.weight(1f).fillMaxHeight(), KeyVariant.CLEAR, testTag = "sci_btn_ac", fontSize = 15.sp, cornerRadius = r)
            }

            // Row 2: sin/asin, cos/acos, tan/atan, ln/e^x, log/10^x
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton(
                    label = if (sec) "sin⁻¹" else "sin",
                    onClick = { onFunction(if (sec) "sin⁻¹(" else "sin(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_sin",
                    fontSize = 12.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = if (sec) "cos⁻¹" else "cos",
                    onClick = { onFunction(if (sec) "cos⁻¹(" else "cos(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_cos",
                    fontSize = 12.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = if (sec) "tan⁻¹" else "tan",
                    onClick = { onFunction(if (sec) "tan⁻¹(" else "tan(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_tan",
                    fontSize = 12.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = if (sec) "eˣ" else "ln",
                    onClick = { onFunction(if (sec) "e^(" else "ln(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_ln",
                    fontSize = 13.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = if (sec) "10ˣ" else "log",
                    onClick = { onFunction(if (sec) "10^(" else "log(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_log",
                    fontSize = 13.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
            }

            // Row 3: sqrt/cbrt, x^2/x^3, x^y, 1/x, |x|
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton(
                    label = if (sec) "∛" else "√",
                    onClick = { onFunction(if (sec) "cbrt(" else "sqrt(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_sqrt",
                    fontSize = 16.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = if (sec) "x³" else "x²",
                    onClick = { onPostfix(if (sec) "^3" else "^2") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_pow2",
                    fontSize = 13.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = "xʸ",
                    onClick = { onOperator("^") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = if (trailingOp == '^') KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION,
                    testTag = "sci_btn_powy",
                    fontSize = 13.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = "1/x",
                    onClick = onReciprocal,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_recip",
                    fontSize = 12.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
                NothingCalcButton(
                    label = "|x|",
                    onClick = { onFunction("abs(") },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    variant = KeyVariant.FUNCTION,
                    testTag = "sci_btn_abs",
                    fontSize = 13.sp,
                    useMonoFont = true,
                    cornerRadius = r
                )
            }

            // Row 4: pi, e, x!, EE, ÷
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("π", { onConstant("π") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_pi", fontSize = 16.sp, useMonoFont = true, cornerRadius = r)
                NothingCalcButton("e", { onConstant("e") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_e", fontSize = 15.sp, useMonoFont = true, cornerRadius = r)
                NothingCalcButton("x!", { onPostfix("!") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_fact", fontSize = 14.sp, useMonoFont = true, cornerRadius = r)
                NothingCalcButton("EE", onSciNotationE, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_ee", fontSize = 13.sp, cornerRadius = r)
                NothingCalcButton(
                    "÷",
                    { onOperator("÷") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '÷') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "sci_btn_div",
                    fontSize = 22.sp,
                    cornerRadius = r
                )
            }

            // Row 5: 7, 8, 9, %, ×
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("7", { onDigit("7") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_7", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("8", { onDigit("8") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_8", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("9", { onDigit("9") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_9", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("%", onPercent, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_pct", fontSize = 17.sp, cornerRadius = r)
                NothingCalcButton(
                    "×",
                    { onOperator("×") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '×') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "sci_btn_mul",
                    fontSize = 21.sp,
                    cornerRadius = r
                )
            }

            // Row 6: 4, 5, 6, +/−, −
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("4", { onDigit("4") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_4", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("5", { onDigit("5") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_5", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("6", { onDigit("6") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_6", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("+/−", onToggleSign, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_sign", fontSize = 15.sp, cornerRadius = r)
                NothingCalcButton(
                    "−",
                    { onOperator("−") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '−') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "sci_btn_sub",
                    fontSize = 22.sp,
                    cornerRadius = r
                )
            }

            // Row 7: 1, 2, 3, DEL, +
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("1", { onDigit("1") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_1", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("2", { onDigit("2") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_2", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("3", { onDigit("3") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_3", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("DEL", onBackspace, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_del", fontSize = 12.sp, cornerRadius = r)
                NothingCalcButton(
                    "+",
                    { onOperator("+") },
                    Modifier.weight(1f).fillMaxHeight(),
                    if (trailingOp == '+') KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR,
                    testTag = "sci_btn_add",
                    fontSize = 22.sp,
                    cornerRadius = r
                )
            }

            // Row 8: 0 (2 cols), ., ANS, =
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("0", { onDigit("0") }, Modifier.weight(2f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_0", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton(".", onDecimal, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "sci_btn_dot", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("ANS", onAnswerInsert, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "sci_btn_ans", fontSize = 12.sp, cornerRadius = r)
                NothingCalcButton("=", onEquals, Modifier.weight(1f).fillMaxHeight(), KeyVariant.EQUALS, testTag = "sci_btn_equals", fontSize = 22.sp, cornerRadius = r)
            }
        }
    }
}
