package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CalculationHistoryEntity
import com.example.ui.components.LocalFeedbackController
import com.example.ui.theme.DotMatrixFontFamily
import com.example.ui.theme.LocalCalcPalette
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SpaceMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    items: List<CalculationHistoryEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelectHistoryItem: (CalculationHistoryEntity) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalcPalette.current
    val feedback = LocalFeedbackController.current
    var showClearDialog by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text("SEARCH HISTORY...", fontFamily = SpaceMonoFontFamily, fontSize = 12.sp, color = palette.textMuted)
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = palette.textSecondary)
                },
                singleLine = true,
                textStyle = TextStyle(fontFamily = MonoFontFamily, fontSize = 14.sp, color = palette.textPrimary),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accentRed,
                    unfocusedBorderColor = palette.border,
                    cursorColor = palette.accentRed,
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("history_search_input")
            )

            if (items.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.keyClearBg,
                    border = BorderStroke(1.dp, palette.keyClearBorder),
                    modifier = Modifier
                        .testTag("history_clear_all_btn")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showClearDialog = true }
                ) {
                    Text(
                        text = "CLEAR",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 11.sp,
                        color = palette.keyClearText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
                    )
                }
            }
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = if (query.isBlank()) "NO CALCULATIONS RECORDED YET" else "NO MATCHING ENTRIES",
                        fontFamily = DotMatrixFontFamily,
                        fontSize = 12.sp,
                        color = palette.textMuted
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                feedback?.keyTap()
                                onSelectHistoryItem(entry)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = entry.mode,
                                        fontFamily = SpaceMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = palette.accentRed
                                    )
                                    Text(
                                        text = dateFormat.format(Date(entry.timestamp)),
                                        fontFamily = SpaceMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = palette.textMuted
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = entry.expression,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 13.sp,
                                    color = palette.textSecondary
                                )
                                Text(
                                    text = "= ${entry.result}",
                                    fontFamily = DotMatrixFontFamily,
                                    fontSize = 20.sp,
                                    color = palette.textPrimary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { feedback?.copyToClipboard("History Result", entry.result) }
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, "Copy result", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteItem(entry.id) }
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, "Delete entry", tint = palette.textMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = palette.surface,
            title = {
                Text("CLEAR HISTORY?", fontFamily = DotMatrixFontFamily, fontSize = 16.sp, color = palette.textPrimary)
            },
            text = {
                Text("This permanently deletes all saved calculation records.", fontFamily = MonoFontFamily, fontSize = 13.sp, color = palette.textSecondary)
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    showClearDialog = false
                }) {
                    Text("CLEAR ALL", fontFamily = DotMatrixFontFamily, color = palette.accentRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("CANCEL", fontFamily = DotMatrixFontFamily, color = palette.textSecondary)
                }
            }
        )
    }
}
