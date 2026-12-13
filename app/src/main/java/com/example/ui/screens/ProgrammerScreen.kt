package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.BitWidth
import com.example.engine.BitwiseOp
import com.example.engine.NumberBase
import com.example.engine.ProgrammerEngine
import com.example.ui.components.KeyVariant
import com.example.ui.components.LocalFeedbackController
import com.example.ui.components.NothingCalcButton
import com.example.ui.components.NothingChip
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily

@Composable
fun ProgrammerScreen(
    onRecordHistory: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current

    var activeBase by remember { mutableStateOf(NumberBase.DEC) }
    var bitWidth by remember { mutableStateOf(BitWidth.DWORD) }
    var currentValue by remember { mutableStateOf(0L) }
    var pendingOperand by remember { mutableStateOf<Long?>(null) }
    var pendingOp by remember { mutableStateOf<BitwiseOp?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun appendDigit(digitChar: Char) {
        errorMsg = null
        val digitVal = digitChar.digitToIntOrNull(activeBase.radix) ?: return
        val baseVal = if (resetOnNextDigit) 0L else currentValue
        resetOnNextDigit = false
        val next = ProgrammerEngine.maskValue(
            baseVal * activeBase.radix + digitVal,
            bitWidth
        )
        currentValue = next
    }

    fun backspace() {
        errorMsg = null
        if (resetOnNextDigit) {
            currentValue = 0L
            resetOnNextDigit = false
            return
        }
        val unsigned = ProgrammerEngine.maskValue(currentValue, bitWidth)
        currentValue = ProgrammerEngine.maskValue(unsigned / activeBase.radix, bitWidth)
    }

    fun clearAll() {
        currentValue = 0L
        pendingOperand = null
        pendingOp = null
        resetOnNextDigit = false
        errorMsg = null
    }

    fun applyOp(op: BitwiseOp) {
        errorMsg = null
        if (pendingOperand != null && pendingOp != null && !resetOnNextDigit) {
            val res = ProgrammerEngine.applyBinaryOp(pendingOperand!!, currentValue, pendingOp!!, bitWidth)
            res.fold(
                onSuccess = {
                    currentValue = it
                    pendingOperand = it
                },
                onFailure = {
                    errorMsg = it.message ?: "ERROR"
                    pendingOperand = null
                    pendingOp = null
                    return
                }
            )
        } else {
            pendingOperand = currentValue
        }
        pendingOp = op
        resetOnNextDigit = true
    }

    fun evaluate() {
        val left = pendingOperand ?: return
        val op = pendingOp ?: return
        val res = ProgrammerEngine.applyBinaryOp(left, currentValue, op, bitWidth)
        res.fold(
            onSuccess = { value ->
                val expr = "${ProgrammerEngine.formatInBase(left, activeBase, bitWidth)} ${op.symbol} ${ProgrammerEngine.formatInBase(currentValue, activeBase, bitWidth)} (${activeBase.label})"
                val out = ProgrammerEngine.formatInBase(value, activeBase, bitWidth)
                currentValue = value
                pendingOperand = null
                pendingOp = null
                resetOnNextDigit = true
                errorMsg = null
                onRecordHistory(expr, out)
            },
            onFailure = {
                errorMsg = it.message ?: "ERROR"
                pendingOperand = null
                pendingOp = null
                resetOnNextDigit = true
            }
        )
    }

    fun applyNot() {
        errorMsg = null
        currentValue = ProgrammerEngine.bitwiseNot(currentValue, bitWidth)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Bit Width Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BitWidth.entries.forEach { width ->
                NothingChip(
                    label = width.label,
                    selected = bitWidth == width,
                    onClick = {
                        bitWidth = width
                        currentValue = ProgrammerEngine.maskValue(currentValue, width)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "prog_width_${width.bits}"
                )
            }
        }

        // Synchronized HEX / DEC / OCT / BIN Readouts
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.displayBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (pendingOp != null && pendingOperand != null) {
                    Text(
                        text = "${ProgrammerEngine.formatInBase(pendingOperand!!, activeBase, bitWidth)} ${pendingOp!!.symbol}",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        color = palette.accentRed,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 16.sp,
                        color = palette.keyClearText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                NumberBase.entries.forEach { base ->
                    val selected = activeBase == base
                    val formatted = ProgrammerEngine.formatInBase(currentValue, base, bitWidth)
                    val rowScroll = rememberScrollState()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) palette.accentRedTint else palette.surface,
                        border = BorderStroke(1.dp, if (selected) palette.accentRed else palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prog_base_${base.label.lowercase()}")
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                feedback?.keyTap()
                                activeBase = base
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = base.label,
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 11.sp,
                                color = if (selected) palette.accentRed else palette.textSecondary
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 10.dp)
                                    .horizontalScroll(rowScroll),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = formatted,
                                    fontFamily = if (base == NumberBase.BIN) SpaceMonoFontFamily else MonoFontFamily,
                                    fontSize = if (base == NumberBase.BIN) 12.sp else 15.sp,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("prog_val_${base.label.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bitwise + Hex Keypad (5 columns x 6 rows)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            val r = 12.dp
            val isHex = activeBase == NumberBase.HEX
            val isDecOrHigher = activeBase.radix >= 10
            val isOctOrHigher = activeBase.radix >= 8

            // Row 1: AND, OR, XOR, NOT, AC
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("AND", { applyOp(BitwiseOp.AND) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.AND) KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION, testTag = "prog_and", fontSize = 11.sp, cornerRadius = r)
                NothingCalcButton("OR", { applyOp(BitwiseOp.OR) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.OR) KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION, testTag = "prog_or", fontSize = 11.sp, cornerRadius = r)
                NothingCalcButton("XOR", { applyOp(BitwiseOp.XOR) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.XOR) KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION, testTag = "prog_xor", fontSize = 11.sp, cornerRadius = r)
                NothingCalcButton("NOT", { applyNot() }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "prog_not", fontSize = 11.sp, cornerRadius = r)
                NothingCalcButton("AC", { clearAll() }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.CLEAR, testTag = "prog_ac", fontSize = 14.sp, cornerRadius = r)
            }
            // Row 2: A, B, <<, >>, DEL
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("A", { appendDigit('A') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isHex, testTag = "prog_A", fontSize = 16.sp, cornerRadius = r)
                NothingCalcButton("B", { appendDigit('B') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isHex, testTag = "prog_B", fontSize = 16.sp, cornerRadius = r)
                NothingCalcButton("<<", { applyOp(BitwiseOp.LSH) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.LSH) KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION, testTag = "prog_lsh", fontSize = 13.sp, cornerRadius = r)
                NothingCalcButton(">>", { applyOp(BitwiseOp.RSH) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.RSH) KeyVariant.OPERATOR_ACTIVE else KeyVariant.FUNCTION, testTag = "prog_rsh", fontSize = 13.sp, cornerRadius = r)
                NothingCalcButton("DEL", { backspace() }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "prog_del", fontSize = 12.sp, cornerRadius = r)
            }
            // Row 3: C, 7, 8, 9, ÷
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("C", { appendDigit('C') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isHex, testTag = "prog_C", fontSize = 16.sp, cornerRadius = r)
                NothingCalcButton("7", { appendDigit('7') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isOctOrHigher, testTag = "prog_7", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("8", { appendDigit('8') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isDecOrHigher, testTag = "prog_8", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("9", { appendDigit('9') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isDecOrHigher, testTag = "prog_9", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("÷", { applyOp(BitwiseOp.DIV) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.DIV) KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR, testTag = "prog_div", fontSize = 20.sp, cornerRadius = r)
            }
            // Row 4: D, 4, 5, 6, ×
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("D", { appendDigit('D') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isHex, testTag = "prog_D", fontSize = 16.sp, cornerRadius = r)
                NothingCalcButton("4", { appendDigit('4') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isOctOrHigher, testTag = "prog_4", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("5", { appendDigit('5') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isOctOrHigher, testTag = "prog_5", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("6", { appendDigit('6') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isOctOrHigher, testTag = "prog_6", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("×", { applyOp(BitwiseOp.MUL) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.MUL) KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR, testTag = "prog_mul", fontSize = 20.sp, cornerRadius = r)
            }
            // Row 5: E, 1, 2, 3, −
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("E", { appendDigit('E') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isHex, testTag = "prog_E", fontSize = 16.sp, cornerRadius = r)
                NothingCalcButton("1", { appendDigit('1') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = true, testTag = "prog_1", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("2", { appendDigit('2') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isOctOrHigher, testTag = "prog_2", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("3", { appendDigit('3') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isOctOrHigher, testTag = "prog_3", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton("−", { applyOp(BitwiseOp.SUB) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.SUB) KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR, testTag = "prog_sub", fontSize = 20.sp, cornerRadius = r)
            }
            // Row 6: F, 0, COPY, +, =
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NothingCalcButton("F", { appendDigit('F') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = isHex, testTag = "prog_F", fontSize = 16.sp, cornerRadius = r)
                NothingCalcButton("0", { appendDigit('0') }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, enabled = true, testTag = "prog_0", fontSize = 18.sp, cornerRadius = r)
                NothingCalcButton(
                    "COPY",
                    {
                        feedback?.copyToClipboard(
                            activeBase.label,
                            ProgrammerEngine.formatInBase(currentValue, activeBase, bitWidth)
                        )
                    },
                    Modifier.weight(1f).fillMaxHeight(),
                    KeyVariant.FUNCTION,
                    testTag = "prog_copy",
                    fontSize = 11.sp,
                    cornerRadius = r
                )
                NothingCalcButton("+", { applyOp(BitwiseOp.ADD) }, Modifier.weight(1f).fillMaxHeight(), if (pendingOp == BitwiseOp.ADD) KeyVariant.OPERATOR_ACTIVE else KeyVariant.OPERATOR, testTag = "prog_add", fontSize = 20.sp, cornerRadius = r)
                NothingCalcButton("=", { evaluate() }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.EQUALS, testTag = "prog_equals", fontSize = 20.sp, cornerRadius = r)
            }
        }
    }
}
