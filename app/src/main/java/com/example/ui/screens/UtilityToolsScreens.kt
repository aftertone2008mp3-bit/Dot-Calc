package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MathExpressionEngine
import com.example.engine.SimpleDate
import com.example.engine.UtilityCalculatorsEngine
import com.example.ui.components.LocalFeedbackController
import com.example.ui.components.NothingChip
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily

@Composable
fun PercentageCalculatorScreen(
    precision: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    var mode by remember { mutableStateOf(0) } // 0: X% of Y, 1: % Change, 2: X is what % of Y
    var inputA by remember { mutableStateOf("15") }
    var inputB by remember { mutableStateOf("200") }
    var applyIncrease by remember { mutableStateOf(true) }

    val a = inputA.toDoubleOrNull()
    val b = inputB.toDoubleOrNull()

    val primaryResult = when (mode) {
        0 -> if (a != null && b != null) MathExpressionEngine.formatNumber(UtilityCalculatorsEngine.percentOf(a, b), precision) else "—"
        1 -> if (a != null && b != null) {
            val pct = UtilityCalculatorsEngine.percentChangeBetween(a, b)
            if (pct == null) "UNDEFINED" else "${if (pct >= 0) "+" else ""}${MathExpressionEngine.formatNumber(pct, precision)}%"
        } else "—"
        2 -> if (a != null && b != null) {
            val pct = UtilityCalculatorsEngine.whatPercentOf(a, b)
            if (pct == null) "UNDEFINED" else "${MathExpressionEngine.formatNumber(pct, precision)}%"
        } else "—"
        else -> "—"
    }

    val secondaryResult = when (mode) {
        0 -> if (a != null && b != null) {
            val adjusted = UtilityCalculatorsEngine.applyPercentChange(b, a, applyIncrease)
            "${if (applyIncrease) "ADD" else "SUB"} $a%: ${MathExpressionEngine.formatNumber(adjusted, precision)}"
        } else null
        1 -> if (a != null && b != null) {
            "NET DIFFERENCE: ${MathExpressionEngine.formatNumber(b - a, precision)}"
        } else null
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NothingChip("X% OF Y", mode == 0, { mode = 0 }, Modifier.weight(1f), testTag = "pct_mode_0")
            NothingChip("% CHANGE", mode == 1, { mode = 1 }, Modifier.weight(1f), testTag = "pct_mode_1")
            NothingChip("X / Y %", mode == 2, { mode = 2 }, Modifier.weight(1f), testTag = "pct_mode_2")
        }

        NothingNumberField(
            label = when (mode) {
                0 -> "PERCENTAGE (%)"
                1 -> "INITIAL VALUE (FROM)"
                else -> "PART VALUE (X)"
            },
            value = inputA,
            onValueChange = { inputA = it },
            testTag = "pct_input_a"
        )

        NothingNumberField(
            label = when (mode) {
                0 -> "TOTAL VALUE (Y)"
                1 -> "FINAL VALUE (TO)"
                else -> "WHOLE VALUE (Y)"
            },
            value = inputB,
            onValueChange = { inputB = it },
            testTag = "pct_input_b"
        )

        if (mode == 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NothingChip("+ INCREASE", applyIncrease, { applyIncrease = true }, Modifier.weight(1f))
                NothingChip("− DECREASE", !applyIncrease, { applyIncrease = false }, Modifier.weight(1f))
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.displayBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RESULT",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { feedback?.copyToClipboard("Percentage", primaryResult) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, null, tint = palette.textSecondary, modifier = Modifier.size(13.dp))
                            Text("COPY", fontFamily = DotMatrixFontFamily, fontSize = 10.sp, color = palette.textSecondary)
                        }
                    }
                }
                Text(
                    text = primaryResult,
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 32.sp,
                    color = palette.accentRed,
                    modifier = Modifier.testTag("pct_result")
                )
                if (secondaryResult != null) {
                    HorizontalDivider(color = palette.border)
                    Text(
                        text = secondaryResult,
                        fontFamily = MonoFontFamily,
                        fontSize = 13.sp,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun GstCalculatorScreen(
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    var amountText by remember { mutableStateOf("1000") }
    var selectedRate by remember { mutableStateOf(18.0) }
    var customRateText by remember { mutableStateOf("") }
    var isInclusive by remember { mutableStateOf(false) }

    val presets = listOf(0.0, 3.0, 5.0, 12.0, 18.0, 28.0)
    val effectiveRate = customRateText.toDoubleOrNull() ?: selectedRate
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val breakdown = UtilityCalculatorsEngine.calculateGst(amount, effectiveRate, isInclusive)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NothingChip("ADD GST (+)", !isInclusive, { isInclusive = false }, Modifier.weight(1f), testTag = "gst_add")
            NothingChip("REMOVE GST (−)", isInclusive, { isInclusive = true }, Modifier.weight(1f), testTag = "gst_remove")
        }

        NothingNumberField(
            label = if (isInclusive) "TOTAL AMOUNT (INCL. GST)" else "BASE AMOUNT (EXCL. GST)",
            value = amountText,
            onValueChange = { amountText = it },
            testTag = "gst_amount_input"
        )

        Text(
            text = "INDIAN GST SLAB",
            fontFamily = SpaceMonoFontFamily,
            fontSize = 11.sp,
            color = palette.textSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { rate ->
                val active = customRateText.isBlank() && selectedRate == rate
                NothingChip(
                    label = "${rate.toInt()}%",
                    selected = active,
                    onClick = {
                        selectedRate = rate
                        customRateText = ""
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "gst_rate_${rate.toInt()}"
                )
            }
        }

        NothingNumberField(
            label = "CUSTOM GST RATE % (OPTIONAL)",
            value = customRateText,
            onValueChange = { customRateText = it },
            testTag = "gst_custom_rate"
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.displayBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GstSummaryRow("NET AMOUNT", MathExpressionEngine.formatNumber(breakdown.netAmount, 2), testTag = "gst_net")
                GstSummaryRow("GST (${MathExpressionEngine.formatNumber(effectiveRate, 2)}%)", MathExpressionEngine.formatNumber(breakdown.gstAmount, 2), highlight = true, testTag = "gst_tax")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CGST: ${MathExpressionEngine.formatNumber(breakdown.cgstAmount, 2)}",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "SGST: ${MathExpressionEngine.formatNumber(breakdown.sgstAmount, 2)}",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
                HorizontalDivider(color = palette.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOTAL AMOUNT", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                        Text(
                            text = MathExpressionEngine.formatNumber(breakdown.totalAmount, 2),
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 28.sp,
                            color = palette.textPrimary,
                            modifier = Modifier.testTag("gst_total")
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                feedback?.copyToClipboard(
                                    "GST Total",
                                    MathExpressionEngine.formatNumber(breakdown.totalAmount, 2)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, null, tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                            Text("COPY", fontFamily = DotMatrixFontFamily, fontSize = 10.sp, color = palette.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GstSummaryRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    testTag: String? = null
) {
    val palette = LocalCalcPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = SpaceMonoFontFamily, fontSize = 12.sp, color = palette.textSecondary)
        Text(
            text = value,
            fontFamily = DotMatrixFontFamily,
            fontSize = 18.sp,
            color = if (highlight) palette.accentRed else palette.textPrimary,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateCalculatorScreen(
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    var tab by remember { mutableStateOf(0) } // 0 = diff, 1 = add/sub

    var startDate by remember { mutableStateOf(SimpleDate.today()) }
    var endDate by remember { mutableStateOf(UtilityCalculatorsEngine.addDays(SimpleDate.today(), 30)) }
    var offsetBaseDate by remember { mutableStateOf(SimpleDate.today()) }
    var daysOffsetText by remember { mutableStateOf("45") }
    var isAddDays by remember { mutableStateOf(true) }

    var pickingTarget by remember { mutableStateOf<String?>(null) } // "start", "end", "base"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NothingChip("DATE DIFFERENCE", tab == 0, { tab = 0 }, Modifier.weight(1f), testTag = "date_tab_diff")
            NothingChip("ADD / SUB DAYS", tab == 1, { tab = 1 }, Modifier.weight(1f), testTag = "date_tab_offset")
        }

        if (tab == 0) {
            DatePickerCard("FROM DATE", startDate, { pickingTarget = "start" }, testTag = "date_start_btn")
            DatePickerCard("TO DATE", endDate, { pickingTarget = "end" }, testTag = "date_end_btn")

            val diff = UtilityCalculatorsEngine.dateDifference(startDate, endDate)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.displayBg,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DURATION", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                    Text(
                        text = "${diff.totalDays} DAYS",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 30.sp,
                        color = palette.accentRed,
                        modifier = Modifier.testTag("date_diff_days")
                    )
                    Text(
                        text = "${diff.years} YRS  •  ${diff.months} MOS  •  ${diff.days} DAYS",
                        fontFamily = MonoFontFamily,
                        fontSize = 14.sp,
                        color = palette.textPrimary
                    )
                    HorizontalDivider(color = palette.border)
                    Text(
                        text = "≈ ${MathExpressionEngine.formatNumber(diff.totalWeeks, 2)} WEEKS  |  ${diff.totalHours} HOURS",
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            DatePickerCard("BASE DATE", offsetBaseDate, { pickingTarget = "base" }, testTag = "date_base_btn")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NothingChip("ADD DAYS (+)", isAddDays, { isAddDays = true }, Modifier.weight(1f), testTag = "date_add_chip")
                NothingChip("SUBTRACT (−)", !isAddDays, { isAddDays = false }, Modifier.weight(1f), testTag = "date_sub_chip")
            }
            NothingNumberField(
                label = "NUMBER OF DAYS",
                value = daysOffsetText,
                onValueChange = { daysOffsetText = it.filter { ch -> ch.isDigit() } },
                testTag = "date_days_input"
            )
            val delta = (daysOffsetText.toIntOrNull() ?: 0) * if (isAddDays) 1 else -1
            val targetDate = UtilityCalculatorsEngine.addDays(offsetBaseDate, delta)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.displayBg,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("RESULTING DATE", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
                        Text(
                            text = targetDate.formatIso(),
                            fontFamily = DotMatrixFontFamily,
                            fontSize = 26.sp,
                            color = palette.accentRed,
                            modifier = Modifier.testTag("date_offset_result")
                        )
                        Text(
                            text = targetDate.dayOfWeekName(),
                            fontFamily = MonoFontFamily,
                            fontSize = 13.sp,
                            color = palette.textPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { feedback?.copyToClipboard("Date", targetDate.formatIso()) }
                    ) {
                        Icon(Icons.Outlined.ContentCopy, "Copy date", tint = palette.textSecondary, modifier = Modifier.padding(8.dp).size(18.dp))
                    }
                }
            }
        }
    }

    if (pickingTarget != null) {
        val initial = when (pickingTarget) {
            "start" -> startDate
            "end" -> endDate
            else -> offsetBaseDate
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initial.toCalendar().timeInMillis)
        DatePickerDialog(
            onDismissRequest = { pickingTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val chosen = SimpleDate.fromMillis(millis)
                        when (pickingTarget) {
                            "start" -> startDate = chosen
                            "end" -> endDate = chosen
                            else -> offsetBaseDate = chosen
                        }
                    }
                    pickingTarget = null
                }) {
                    Text("SELECT", fontFamily = DotMatrixFontFamily, color = palette.accentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingTarget = null }) {
                    Text("CANCEL", fontFamily = DotMatrixFontFamily, color = palette.textSecondary)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DatePickerCard(
    label: String,
    date: SimpleDate,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalCalcPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, fontFamily = SpaceMonoFontFamily, fontSize = 10.sp, color = palette.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(date.formatIso(), fontFamily = DotMatrixFontFamily, fontSize = 20.sp, color = palette.textPrimary)
                Text(date.dayOfWeekName(), fontFamily = MonoFontFamily, fontSize = 11.sp, color = palette.textSecondary)
            }
            Icon(Icons.Outlined.CalendarToday, "Pick date", tint = palette.accentRed, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun NothingNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    testTag: String
) {
    val palette = LocalCalcPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = SpaceMonoFontFamily, fontSize = 11.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = TextStyle(fontFamily = DotMatrixFontFamily, fontSize = 20.sp, color = palette.textPrimary),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.accentRed,
            unfocusedBorderColor = palette.border,
            focusedLabelColor = palette.accentRed,
            unfocusedLabelColor = palette.textSecondary,
            cursorColor = palette.accentRed,
            focusedContainerColor = palette.surface,
            unfocusedContainerColor = palette.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
