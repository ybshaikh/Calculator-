package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ConversionDirection
import com.example.domain.FractionPrecision
import com.example.domain.UnitConverter
import com.example.model.LocalizedLabels
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.UnitConverterUiState

private data class WorkshopPreset(
    val mmString: String,
    val labelMm: String
)

private val WORKSHOP_PRESETS = listOf(
    WorkshopPreset("3.175", "3.175 mm"),
    WorkshopPreset("6", "6 mm"),
    WorkshopPreset("6.35", "6.35 mm"),
    WorkshopPreset("10", "10 mm"),
    WorkshopPreset("12", "12 mm"),
    WorkshopPreset("12.7", "12.7 mm"),
    WorkshopPreset("16", "16 mm"),
    WorkshopPreset("19.05", "19.05 mm"),
    WorkshopPreset("20", "20 mm"),
    WorkshopPreset("25", "25 mm"),
    WorkshopPreset("25.4", "25.4 mm"),
    WorkshopPreset("38.1", "38.1 mm"),
    WorkshopPreset("50", "50 mm"),
    WorkshopPreset("50.8", "50.8 mm")
)

@Composable
fun UnitConverterScreen(
    state: UnitConverterUiState,
    labels: LocalizedLabels,
    onInputChange: (String) -> Unit,
    onDirectionChange: (ConversionDirection) -> Unit,
    onSwapDirection: () -> Unit,
    onPrecisionChange: (FractionPrecision) -> Unit,
    onApplyPresetMm: (String) -> Unit,
    onCopyResult: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Reference Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Straighten,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = labels.convSubtitle,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Input & Direction Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Direction Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DirectionButton(
                            label = labels.convMmToInches,
                            selected = state.direction == ConversionDirection.MM_TO_INCHES,
                            onClick = { onDirectionChange(ConversionDirection.MM_TO_INCHES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("conv_dir_mm_to_in")
                        )

                        IconButton(
                            onClick = onSwapDirection,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("conv_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = "Swap units",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        DirectionButton(
                            label = labels.convInchesToMm,
                            selected = state.direction == ConversionDirection.INCHES_TO_MM,
                            onClick = { onDirectionChange(ConversionDirection.INCHES_TO_MM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("conv_dir_in_to_mm")
                        )
                    }

                    // Input TextField
                    val isMmInput = state.direction == ConversionDirection.MM_TO_INCHES
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = onInputChange,
                        singleLine = true,
                        label = {
                            Text(
                                text = if (isMmInput) labels.convInputMmLabel else labels.convInputInchesLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        placeholder = {
                            Text(
                                text = if (isMmInput) "e.g. 12.7" else labels.convInputInchesHint,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        suffix = {
                            Text(
                                text = if (isMmInput) "mm" else "in",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (isMmInput) KeyboardType.Decimal else KeyboardType.Text
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.45f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("conv_input_field")
                    )

                    // Fraction Step Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = labels.convFractionPrecision,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FractionPrecision.entries.forEach { precision ->
                                FilterChip(
                                    selected = state.precision == precision,
                                    onClick = { onPrecisionChange(precision) },
                                    label = {
                                        Text(
                                            text = precision.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    modifier = Modifier.testTag("conv_precision_${precision.denominator}")
                                )
                            }
                        }
                    }

                    // Validation Banner
                    AnimatedVisibility(visible = state.inputText.isNotBlank() && !state.result.isValid) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = labels.convInvalidInput,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Hero Result Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(
                    1.5.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("conv_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val res = state.result
                    val isMmToIn = state.direction == ConversionDirection.MM_TO_INCHES

                    Text(
                        text = if (isMmToIn) labels.convResultInchesLabel else labels.convResultMmLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    if (res.isValid) {
                        if (isMmToIn) {
                            // Primary display: e.g. "0.5 in (1/2")"
                            Text(
                                text = res.inchesWithBracket,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("conv_primary_result_text")
                            )
                        } else {
                            // Primary display: mm, plus bracketed inches right below
                            Text(
                                text = "${res.mmFormatted} mm",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.testTag("conv_primary_result_text")
                            )
                            Text(
                                text = res.inchesWithBracket,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Exact / Approximate badge + Feet & Inches if >= 12"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            ) {
                                Text(
                                    text = if (res.isFractionExact) labels.convExactLabel else labels.convApproxLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (res.isFractionExact) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            if (res.feetAndInches.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                ) {
                                    Text(
                                        text = res.feetAndInches,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Visual Fractional Ruler Gauge (0" .. 1")
                        InchFractionGauge(
                            fractionalPartInches = (res.inches - kotlin.math.floor(res.inches)).toFloat()
                        )

                        val copyValue = if (isMmToIn) res.inchesWithBracket else "${res.mmFormatted} mm"
                        OutlinedButton(
                            onClick = { onCopyResult(copyValue) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("conv_copy_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(labels.convCopyResult)
                        }
                    } else {
                        Text(
                            text = "—",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Workshop Reference Chart
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                val presetRows = remember(state.precision) {
                    WORKSHOP_PRESETS.map { preset ->
                        val converted = UnitConverter.convertMmToInches(
                            mmInput = preset.mmString,
                            precision = state.precision
                        )
                        preset to converted.inchesWithBracket
                    }
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = labels.convQuickChartTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    presetRows.forEachIndexed { index, (preset, inchDisplay) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onApplyPresetMm(preset.mmString) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("conv_preset_${preset.mmString}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = preset.labelMm,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = inchDisplay,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (index < presetRows.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DirectionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InchFractionGauge(
    fractionalPartInches: Float,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val majorTickColor = MaterialTheme.colorScheme.secondary
    val needleColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(trackColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val steps = 16
            for (i in 0..steps) {
                val x = (i.toFloat() / steps) * w
                val isMajor = i % 4 == 0
                val isHalf = i == 8
                val tickTop = when {
                    isHalf -> h * 0.20f
                    isMajor -> h * 0.30f
                    i % 2 == 0 -> h * 0.45f
                    else -> h * 0.60f
                }
                drawLine(
                    color = if (isMajor) majorTickColor else tickColor,
                    start = Offset(x, tickTop),
                    end = Offset(x, h),
                    strokeWidth = if (isMajor) 2.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val markerX = fractionalPartInches.coerceIn(0f, 1f) * w
            drawLine(
                color = needleColor,
                start = Offset(markerX, 2.dp.toPx()),
                end = Offset(markerX, h - 2.dp.toPx()),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = needleColor,
                radius = 4.dp.toPx(),
                center = Offset(markerX, 6.dp.toPx())
            )
        }
    }
}
