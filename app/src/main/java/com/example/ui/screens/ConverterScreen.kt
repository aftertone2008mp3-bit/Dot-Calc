package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.RecentConversionEntity
import com.example.data.repository.CurrencyRatesState
import com.example.engine.ConversionCategory
import com.example.engine.ConversionUnit
import com.example.engine.UnitConverterEngine
import com.example.ui.components.KeyVariant
import com.example.ui.components.LocalFeedbackController
import com.example.ui.components.NothingCalcButton
import com.example.ui.components.NothingChip
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.viewmodel.ConverterUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    state: ConverterUiState,
    recentConversions: List<RecentConversionEntity>,
    onSelectCategory: (ConversionCategory) -> Unit,
    onSelectFromUnit: (ConversionUnit) -> Unit,
    onSelectToUnit: (ConversionUnit) -> Unit,
    onSwapUnits: () -> Unit,
    onKeypadDigit: (String) -> Unit,
    onKeypadNegative: () -> Unit,
    onKeypadBackspace: () -> Unit,
    onKeypadClear: () -> Unit,
    onRefreshCurrency: () -> Unit,
    onSaveRecent: () -> Unit,
    onRestoreRecent: (RecentConversionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    var pickingForFrom by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Category Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(ConversionCategory.entries) { category ->
                NothingChip(
                    label = category.title,
                    selected = state.category == category,
                    onClick = { onSelectCategory(category) },
                    testTag = "conv_cat_${category.name.lowercase()}"
                )
            }
        }

        // Currency Status / Error Banner
        if (state.category == ConversionCategory.CURRENCY) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surface,
                border = BorderStroke(
                    1.dp,
                    if (state.currencyState is CurrencyRatesState.Error) palette.accentRed else palette.border
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    when (val cs = state.currencyState) {
                        is CurrencyRatesState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.accentRed
                                )
                                Text(
                                    text = "FETCHING LIVE EXCHANGE RATES...",
                                    fontFamily = SpaceMonoFontFamily,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        is CurrencyRatesState.Ready -> {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (cs.isFromCache) "RATES (CACHED)" else "LIVE EXCHANGE RATES",
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 10.sp,
                                    color = palette.accentRed
                                )
                                Text(
                                    text = "UPDATED: ${cs.lastUpdated}",
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.keyFunction,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onRefreshCurrency() }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh currency rates",
                                    tint = palette.textPrimary,
                                    modifier = Modifier.padding(6.dp).size(16.dp)
                                )
                            }
                        }
                        is CurrencyRatesState.Error -> {
                            Text(
                                text = cs.message,
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = palette.keyClearText,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = palette.accentRed,
                                modifier = Modifier
                                    .testTag("currency_retry_btn")
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onRefreshCurrency() }
                            ) {
                                Text(
                                    text = "RETRY",
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 10.sp,
                                    color = palette.accentRedText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Conversion Card: FROM -> SWAP -> TO
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.displayBg,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // FROM Row
                ConversionUnitRow(
                    tagLabel = "FROM",
                    unit = state.fromUnit,
                    valueText = state.inputText,
                    isInput = true,
                    onPickUnit = { pickingForFrom = true },
                    unitTestTag = "conv_from_unit",
                    valueTestTag = "conv_from_value"
                )

                // Divider + Swap + Save + Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.keyOperator,
                        border = BorderStroke(1.dp, palette.borderStrong),
                        modifier = Modifier
                            .testTag("conv_swap_btn")
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                feedback?.keyTap()
                                onSwapUnits()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = "Swap units",
                                tint = palette.accentRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "SWAP",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 10.sp,
                                color = palette.textPrimary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.keyFunction,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .testTag("conv_copy_btn")
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                feedback?.copyToClipboard(
                                    "${state.toUnit.name} Result",
                                    "${state.outputText} ${state.toUnit.symbol}"
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = "Copy converted result",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "COPY",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 10.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.keyFunction,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .testTag("conv_save_btn")
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                feedback?.keyTap()
                                onSaveRecent()
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = "Pin to recent conversions",
                            tint = palette.textSecondary,
                            modifier = Modifier.padding(6.dp).size(16.dp)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.weight(0.3f), color = palette.border)
                }

                // TO Row
                ConversionUnitRow(
                    tagLabel = "TO",
                    unit = state.toUnit,
                    valueText = state.outputText,
                    isInput = false,
                    onPickUnit = { pickingForFrom = false },
                    unitTestTag = "conv_to_unit",
                    valueTestTag = "conv_to_value"
                )
            }
        }

        // Recently Used Conversions Strip
        if (recentConversions.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recentConversions, key = { it.id }) { recent ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                feedback?.keyTap()
                                onRestoreRecent(recent)
                            }
                    ) {
                        Text(
                            text = "${recent.inputValue} ${recent.fromUnitId} → ${recent.outputValue} ${recent.toUnitId}",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Built-in Industrial Numeric Keypad for Converter
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NothingCalcButton("7", { onKeypadDigit("7") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_7", fontSize = 22.sp)
                NothingCalcButton("8", { onKeypadDigit("8") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_8", fontSize = 22.sp)
                NothingCalcButton("9", { onKeypadDigit("9") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_9", fontSize = 22.sp)
                NothingCalcButton("AC", onKeypadClear, Modifier.weight(1f).fillMaxHeight(), KeyVariant.CLEAR, testTag = "conv_ac", fontSize = 17.sp)
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NothingCalcButton("4", { onKeypadDigit("4") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_4", fontSize = 22.sp)
                NothingCalcButton("5", { onKeypadDigit("5") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_5", fontSize = 22.sp)
                NothingCalcButton("6", { onKeypadDigit("6") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_6", fontSize = 22.sp)
                NothingCalcButton("DEL", onKeypadBackspace, Modifier.weight(1f).fillMaxHeight(), KeyVariant.FUNCTION, testTag = "conv_del", fontSize = 15.sp)
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NothingCalcButton("1", { onKeypadDigit("1") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_1", fontSize = 22.sp)
                NothingCalcButton("2", { onKeypadDigit("2") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_2", fontSize = 22.sp)
                NothingCalcButton("3", { onKeypadDigit("3") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_3", fontSize = 22.sp)
                NothingCalcButton(
                    "+/−",
                    onKeypadNegative,
                    Modifier.weight(1f).fillMaxHeight(),
                    KeyVariant.FUNCTION,
                    enabled = state.category == ConversionCategory.TEMPERATURE,
                    testTag = "conv_sign",
                    fontSize = 17.sp
                )
            }
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NothingCalcButton("0", { onKeypadDigit("0") }, Modifier.weight(2f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_0", fontSize = 22.sp)
                NothingCalcButton(".", { onKeypadDigit(".") }, Modifier.weight(1f).fillMaxHeight(), KeyVariant.NUMERIC, testTag = "conv_dot", fontSize = 22.sp)
                NothingCalcButton("SAVE", onSaveRecent, Modifier.weight(1f).fillMaxHeight(), KeyVariant.EQUALS, testTag = "conv_save_key", fontSize = 13.sp)
            }
        }
    }

    if (pickingForFrom != null) {
        val isFrom = pickingForFrom == true
        val units = UnitConverterEngine.unitsFor(state.category)
        ModalBottomSheet(
            onDismissRequest = { pickingForFrom = null },
            containerColor = palette.surface,
            contentColor = palette.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = if (isFrom) "SELECT SOURCE UNIT" else "SELECT TARGET UNIT",
                    fontFamily = DotMatrixFontFamily,
                    fontSize = 14.sp,
                    color = palette.accentRed,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    items(units, key = { it.id }) { unit ->
                        val selected = if (isFrom) unit.id == state.fromUnit.id else unit.id == state.toUnit.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) palette.accentRedTint else palette.keyNumeric,
                            border = BorderStroke(1.dp, if (selected) palette.accentRed else palette.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    feedback?.keyTap()
                                    if (isFrom) onSelectFromUnit(unit) else onSelectToUnit(unit)
                                    pickingForFrom = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = unit.name,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 15.sp,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = unit.symbol,
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 13.sp,
                                    color = if (selected) palette.accentRed else palette.textSecondary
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
private fun ConversionUnitRow(
    tagLabel: String,
    unit: ConversionUnit,
    valueText: String,
    isInput: Boolean,
    onPickUnit: () -> Unit,
    unitTestTag: String,
    valueTestTag: String
) {
    val palette = LocalCalcPalette.current
    val scroll = rememberScrollState()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .testTag(unitTestTag)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onPickUnit() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column {
                    Text(
                        text = tagLabel,
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 9.sp,
                        color = palette.textMuted
                    )
                    Text(
                        text = unit.symbol,
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 14.sp,
                        color = palette.textPrimary
                    )
                    Text(
                        text = unit.name,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose unit",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scroll),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = valueText,
                fontFamily = DotMatrixFontFamily,
                fontSize = if (valueText.length > 10) 24.sp else 30.sp,
                color = if (isInput) palette.textPrimary else palette.accentRed,
                maxLines = 1,
                modifier = Modifier.testTag(valueTestTag)
            )
        }
    }
}
