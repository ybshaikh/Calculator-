package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LocalizedLabels
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CalcHistoryItem
import com.example.ui.viewmodel.CalculatorUiState

private enum class CalcKeyType {
    DIGIT,
    OPERATOR,
    ACTION,
    EQUALS
}

private data class CalcKey(
    val label: String,
    val tag: String,
    val type: CalcKeyType,
    val isBackspace: Boolean = false,
    val subHint: String? = null,
    val onLongClick: (() -> Unit)? = null,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    labels: LocalizedLabels,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onReuseHistory: (CalcHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHistorySheet by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calculator Readout Display
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.36f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        val exprLen = state.expression.length
                        val exprFontSize = when {
                            exprLen > 18 -> 26.sp
                            exprLen > 12 -> 34.sp
                            else -> 44.sp
                        }
                        Text(
                            text = state.expression.ifEmpty { "0" },
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = exprFontSize,
                                lineHeight = exprFontSize * 1.15f
                            ),
                            color = if (state.expression.isEmpty()) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.End,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_expression_text")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val subText = state.errorMessage ?: state.previewResult
                        val subColor = if (state.errorMessage != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                        Text(
                            text = if (state.errorMessage != null) {
                                subText
                            } else if (subText.isNotEmpty()) {
                                "= $subText"
                            } else {
                                ""
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = subColor,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .testTag("calc_preview_text")
                        )
                    }
                }
            }

            // 4x5 Keypad Grid (no bracket button, Backspace at top-right corner, Long-press AC for history)
            val rows = remember(onDigit, onOperator, onPercent, onToggleSign, onBackspace, onClear, onEquals) {
                listOf(
                    listOf(
                        CalcKey(
                            label = "AC",
                            tag = "calc_key_ac",
                            type = CalcKeyType.ACTION,
                            subHint = "HOLD",
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showHistorySheet = true
                            },
                            onClick = onClear
                        ),
                        CalcKey("%", "calc_key_percent", CalcKeyType.ACTION, onClick = onPercent),
                        CalcKey("÷", "calc_key_div", CalcKeyType.OPERATOR) { onOperator("÷") },
                        CalcKey(
                            label = "⌫",
                            tag = "calc_key_backspace",
                            type = CalcKeyType.ACTION,
                            isBackspace = true,
                            onClick = onBackspace
                        )
                    ),
                    listOf(
                        CalcKey("7", "calc_key_7", CalcKeyType.DIGIT) { onDigit("7") },
                        CalcKey("8", "calc_key_8", CalcKeyType.DIGIT) { onDigit("8") },
                        CalcKey("9", "calc_key_9", CalcKeyType.DIGIT) { onDigit("9") },
                        CalcKey("×", "calc_key_mul", CalcKeyType.OPERATOR) { onOperator("×") }
                    ),
                    listOf(
                        CalcKey("4", "calc_key_4", CalcKeyType.DIGIT) { onDigit("4") },
                        CalcKey("5", "calc_key_5", CalcKeyType.DIGIT) { onDigit("5") },
                        CalcKey("6", "calc_key_6", CalcKeyType.DIGIT) { onDigit("6") },
                        CalcKey("−", "calc_key_sub", CalcKeyType.OPERATOR) { onOperator("−") }
                    ),
                    listOf(
                        CalcKey("1", "calc_key_1", CalcKeyType.DIGIT) { onDigit("1") },
                        CalcKey("2", "calc_key_2", CalcKeyType.DIGIT) { onDigit("2") },
                        CalcKey("3", "calc_key_3", CalcKeyType.DIGIT) { onDigit("3") },
                        CalcKey("+", "calc_key_add", CalcKeyType.OPERATOR) { onOperator("+") }
                    ),
                    listOf(
                        CalcKey("±", "calc_key_sign", CalcKeyType.DIGIT, onClick = onToggleSign),
                        CalcKey("0", "calc_key_0", CalcKeyType.DIGIT) { onDigit("0") },
                        CalcKey(".", "calc_key_dot", CalcKeyType.DIGIT) { onDigit(".") },
                        CalcKey("=", "calc_key_eq", CalcKeyType.EQUALS, onClick = onEquals)
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.64f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowKeys.forEach { key ->
                            CalculatorPadButton(
                                key = key,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.testTag("calc_history_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = labels.historyTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (state.history.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onClearHistory)
                                .testTag("clear_history_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_clear_history),
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = labels.clearAll,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                if (state.history.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = labels.noHistoryHint,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        items(state.history, key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onReuseHistory(item)
                                        showHistorySheet = false
                                    }
                                    .testTag("history_item_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.expression,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalculatorPadButton(
    key: CalcKey,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "calc_key_scale"
    )

    val containerColor: Color
    val contentColor: Color
    val borderColor: Color

    when (key.type) {
        CalcKeyType.DIGIT -> {
            containerColor = MaterialTheme.colorScheme.surface
            contentColor = MaterialTheme.colorScheme.onSurface
            borderColor = MaterialTheme.colorScheme.outlineVariant
        }

        CalcKeyType.OPERATOR -> {
            containerColor = MaterialTheme.colorScheme.secondaryContainer
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)
        }

        CalcKeyType.ACTION -> {
            containerColor = MaterialTheme.colorScheme.surfaceVariant
            contentColor = if (key.label == "AC") {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        }

        CalcKeyType.EQUALS -> {
            containerColor = MaterialTheme.colorScheme.primary
            contentColor = MaterialTheme.colorScheme.onPrimary
            borderColor = MaterialTheme.colorScheme.primary
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onLongClick = key.onLongClick,
                onClick = key.onClick
            )
            .testTag(key.tag),
        contentAlignment = Alignment.Center
    ) {
        if (key.isBackspace) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        } else if (key.subHint != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = key.label,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = contentColor
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = contentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = key.subHint,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = contentColor.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            Text(
                text = key.label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = if (key.type == CalcKeyType.DIGIT) JetBrainsMonoFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
                    fontWeight = if (key.type == CalcKeyType.EQUALS || key.type == CalcKeyType.OPERATOR) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 24.sp
                ),
                color = contentColor
            )
        }
    }
}
