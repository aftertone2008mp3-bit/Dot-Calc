package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.AngleUnit
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily

enum class KeyVariant {
    NUMERIC,
    FUNCTION,
    OPERATOR,
    OPERATOR_ACTIVE,
    CLEAR,
    EQUALS
}

@Composable
fun NothingDisplayBox(
    expression: String,
    result: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    angleUnit: AngleUnit? = null,
    onToggleAngleUnit: (() -> Unit)? = null,
    hasMemory: Boolean = false,
    badgeLabel: String? = null,
    onCopyClick: (() -> Unit)? = null,
    onHistoryClick: (() -> Unit)? = null,
    resultTestTag: String = "display_result",
    expressionTestTag: String = "display_expression"
) {
    val palette = LocalCalcPalette.current
    val exprScroll = rememberScrollState()
    val resultScroll = rememberScrollState()

    LaunchedEffect(expression) {
        exprScroll.animateScrollTo(exprScroll.maxValue)
    }
    LaunchedEffect(result) {
        resultScroll.animateScrollTo(resultScroll.maxValue)
    }

    val dynamicFontSize: TextUnit = when {
        result.length <= 8 -> 42.sp
        result.length <= 12 -> 34.sp
        result.length <= 16 -> 27.sp
        else -> 22.sp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.displayBg)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .drawBehind {
                val minorStep = 14.dp.toPx()
                val majorStep = minorStep * 4f
                var x = 0f
                var col = 0
                while (x <= size.width) {
                    drawLine(
                        color = if (col % 4 == 0) palette.gridMajor else palette.gridMinor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = if (col % 4 == 0) 1.2f else 0.8f
                    )
                    x += minorStep
                    col++
                }
                var y = 0f
                var row = 0
                while (y <= size.height) {
                    drawLine(
                        color = if (row % 4 == 0) palette.gridMajor else palette.gridMinor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (row % 4 == 0) 1.2f else 0.8f
                    )
                    y += minorStep
                    row++
                }
                // Subtle corner calibration tick marks
                val tick = 8.dp.toPx()
                drawLine(palette.borderStrong, Offset(0f, tick), Offset(tick, 0f), 1.5f)
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top utility bar inside the graph-paper display
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (angleUnit != null) {
                        val isClickable = onToggleAngleUnit != null
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.borderStrong),
                            modifier = Modifier
                                .testTag("angle_unit_badge")
                                .clip(RoundedCornerShape(8.dp))
                                .then(
                                    if (isClickable) {
                                        Modifier.clickable { onToggleAngleUnit.invoke() }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(palette.accentRed)
                                )
                                Text(
                                    text = angleUnit.name,
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 11.sp,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    if (badgeLabel != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.surface,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Text(
                                text = badgeLabel,
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (hasMemory) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.accentRedTint,
                            border = BorderStroke(1.dp, palette.accentRed)
                        ) {
                            Text(
                                text = "M",
                                fontFamily = DotMatrixFontFamily,
                                fontSize = 11.sp,
                                color = palette.keyClearText,
                                modifier = Modifier
                                    .testTag("memory_indicator")
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onHistoryClick != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.surface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .testTag("display_history_button")
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onHistoryClick() }
                                .semantics { contentDescription = "View calculation history" }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "History",
                                tint = palette.textSecondary,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp)
                            )
                        }
                    }

                    if (onCopyClick != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.surface.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .testTag("display_copy_button")
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onCopyClick() }
                                .semantics { contentDescription = "Copy result" }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "COPY",
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 10.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Expression preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = expression.ifEmpty { " " },
                    style = TextStyle(
                        fontFamily = MonoFontFamily,
                        fontSize = 15.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.End
                    ),
                    maxLines = 1,
                    modifier = Modifier.testTag(expressionTestTag)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Primary dot-matrix numerical output or error state
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = TextStyle(
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 26.sp,
                        color = palette.keyClearText,
                        textAlign = TextAlign.End
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(resultTestTag)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(resultScroll),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = result.ifEmpty { "0" },
                        style = TextStyle(
                            fontFamily = DotMatrixFontFamily,
                            fontSize = dynamicFontSize,
                            color = palette.textPrimary,
                            textAlign = TextAlign.End,
                            letterSpacing = 0.5.sp
                        ),
                        maxLines = 1,
                        modifier = Modifier.testTag(resultTestTag)
                    )
                }
            }
        }
    }
}

@Composable
fun NothingCalcButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KeyVariant = KeyVariant.NUMERIC,
    testTag: String? = null,
    contentDescriptionText: String? = null,
    fontSize: TextUnit = 20.sp,
    cornerRadius: Dp = 16.dp,
    useMonoFont: Boolean = false,
    enabled: Boolean = true,
    subLabel: String? = null
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 900f),
        label = "key_scale"
    )

    val targetBg = when {
        !enabled -> palette.keyFunction.copy(alpha = 0.45f)
        variant == KeyVariant.CLEAR -> palette.keyClearBg
        variant == KeyVariant.EQUALS -> palette.keyEqualsBg
        variant == KeyVariant.OPERATOR_ACTIVE -> palette.accentRed
        variant == KeyVariant.OPERATOR -> palette.keyOperator
        variant == KeyVariant.FUNCTION -> palette.keyFunction
        else -> palette.keyNumeric
    }
    val bgColor by animateColorAsState(targetValue = targetBg, label = "key_bg")

    val borderColor = when {
        !enabled -> palette.border.copy(alpha = 0.35f)
        variant == KeyVariant.CLEAR -> palette.keyClearBorder
        variant == KeyVariant.OPERATOR_ACTIVE -> palette.accentRed
        variant == KeyVariant.EQUALS -> Color.Transparent
        else -> palette.border
    }

    val textColor = when {
        !enabled -> palette.textMuted
        variant == KeyVariant.CLEAR -> palette.keyClearText
        variant == KeyVariant.EQUALS -> palette.keyEqualsText
        variant == KeyVariant.OPERATOR_ACTIVE -> palette.accentRedText
        variant == KeyVariant.OPERATOR -> palette.textPrimary
        variant == KeyVariant.FUNCTION -> palette.textSecondary
        else -> palette.textPrimary
    }

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = if (variant == KeyVariant.EQUALS) Color.Gray else palette.textPrimary),
                role = Role.Button,
                onClick = {
                    feedback?.keyTap()
                    onClick()
                }
            )
            .semantics {
                contentDescription = contentDescriptionText ?: label
            }
    ) {
        if (subLabel != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    fontFamily = if (useMonoFont) MonoFontFamily else DotMatrixFontFamily,
                    fontSize = fontSize,
                    color = textColor,
                    maxLines = 1
                )
                Text(
                    text = subLabel,
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 9.sp,
                    color = palette.textMuted,
                    maxLines = 1
                )
            }
        } else {
            Text(
                text = label,
                fontFamily = if (useMonoFont) MonoFontFamily else DotMatrixFontFamily,
                fontSize = fontSize,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NothingChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    val shape = RoundedCornerShape(10.dp)

    Surface(
        shape = shape,
        color = if (selected) palette.accentRed else palette.keyFunction,
        border = BorderStroke(1.dp, if (selected) palette.accentRed else palette.border),
        modifier = modifier
            .clip(shape)
            .clickable {
                feedback?.keyTap()
                onClick()
            }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(palette.accentRedText)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontFamily = DotMatrixFontFamily,
                fontSize = 11.sp,
                color = if (selected) palette.accentRedText else palette.textSecondary,
                maxLines = 1
            )
        }
    }
}
