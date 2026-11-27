package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
    val onClick: () -> Unit
)

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    labels: LocalizedLabels,
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onPercent: () -> Unit,
    onParenthesis: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onReuseHistory: (CalcHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    onSendToMaterial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canSendToMaterial = remember(state.expression, state.previewResult) {
        val candidate = state.previewResult.ifBlank { state.expression }
        val parsed = candidate.replace('−', '-').toDoubleOrNull()
        parsed != null && parsed > 0.0
    }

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
            // History strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = labels.historyTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (state.history.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onClearHistory)
                                    .testTag("clear_history_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_clear_history),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = labels.clearAll,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.history.isEmpty()) {
                        Text(
                            text = labels.noHistoryHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(state.history, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onReuseHistory(item) }
                                        .testTag("history_item_${item.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = item.expression,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "= ${item.result}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Calculator Readout Display
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.32f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedVisibility(visible = canSendToMaterial) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onSendToMaterial)
                                    .testTag("send_to_material_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = labels.useResult,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        IconButton(
                            onClick = onBackspace,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("calc_backspace_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = stringResource(R.string.cd_backspace),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        val exprLen = state.expression.length
                        val exprFontSize = when {
                            exprLen > 18 -> 24.sp
                            exprLen > 12 -> 32.sp
                            else -> 42.sp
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
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_expression_text")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val subText = state.errorMessage ?: state.previewResult
                        val subColor = if (state.errorMessage != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                        Text(
                            text = if (state.errorMessage != null) subText else if (subText.isNotEmpty()) "= $subText" else "",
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
                                .height(28.dp)
                                .testTag("calc_preview_text")
                        )
                    }
                }
            }

            // Keypad Grid
            val rows = remember(onDigit, onOperator, onPercent, onParenthesis, onToggleSign, onClear, onEquals) {
                listOf(
                    listOf(
                        CalcKey("AC", "calc_key_ac", CalcKeyType.ACTION, onClear),
                        CalcKey("( )", "calc_key_paren", CalcKeyType.ACTION, onParenthesis),
                        CalcKey("%", "calc_key_percent", CalcKeyType.ACTION, onPercent),
                        CalcKey("÷", "calc_key_div", CalcKeyType.OPERATOR) { onOperator("÷") }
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
                        CalcKey("±", "calc_key_sign", CalcKeyType.DIGIT, onToggleSign),
                        CalcKey("0", "calc_key_0", CalcKeyType.DIGIT) { onDigit("0") },
                        CalcKey(".", "calc_key_dot", CalcKeyType.DIGIT) { onDigit(".") },
                        CalcKey("=", "calc_key_eq", CalcKeyType.EQUALS, onEquals)
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.68f),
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
}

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
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = key.onClick
            )
            .testTag(key.tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = key.label,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = if (key.type == CalcKeyType.DIGIT) JetBrainsMonoFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
                fontWeight = if (key.type == CalcKeyType.EQUALS || key.type == CalcKeyType.OPERATOR) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = if (key.label.length > 2) 19.sp else 24.sp
            ),
            color = contentColor
        )
    }
}
