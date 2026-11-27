package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.DimensionUnit
import com.example.domain.LengthUnit
import com.example.domain.MaterialShape
import com.example.domain.MaterialValidationError
import com.example.model.LocalizedLabels
import com.example.ui.components.BlueprintCrossSectionCard
import com.example.ui.components.ShapeThumbnailIcon
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MaterialUiState
import com.example.ui.viewmodel.formatArea
import com.example.ui.viewmodel.formatWeight

@Composable
fun MaterialCalculatorScreen(
    state: MaterialUiState,
    labels: LocalizedLabels,
    onSelectShape: (MaterialShape) -> Unit,
    onDimensionUnitChange: (DimensionUnit) -> Unit,
    onLengthUnitChange: (LengthUnit) -> Unit,
    onDim1Change: (String) -> Unit,
    onDim2Change: (String) -> Unit,
    onDim3Change: (String) -> Unit,
    onToggleEqualAngle: (Boolean) -> Unit,
    onLengthChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onStepQuantity: (Int) -> Unit,
    onResetInputs: () -> Unit,
    onCopyWeight: (Double) -> Unit,
    onAddToList: () -> Unit,
    onRemoveSavedItem: (Long) -> Unit,
    onClearSavedItems: () -> Unit,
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
            // Locked Steel Density Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("steel_density_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = labels.steelDensityBadge,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Text(
                        text = "7850 kg/m³",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Shape Selector Header + Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = labels.selectShape,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 4.dp)
                ) {
                    items(MaterialShape.entries) { shape ->
                        val isSelected = state.selectedShape == shape
                        val shapeName = shapeLabel(shape, labels)
                        val bgColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                        val fgColor = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                        val borderColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                            tonalElevation = if (isSelected) 3.dp else 0.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectShape(shape) }
                                .testTag("shape_tab_${shape.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ShapeThumbnailIcon(
                                    shape = shape,
                                    tint = fgColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = shapeName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fgColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Live Blueprint Diagram Card
            BlueprintCrossSectionCard(
                shape = state.selectedShape,
                shapeTitle = shapeLabel(state.selectedShape, labels),
                dim1 = state.dim1Input,
                dim2 = if (state.selectedShape == MaterialShape.ANGLE && state.equalAngle) state.dim1Input else state.dim2Input,
                dim3 = state.dim3Input,
                unit = state.dimensionUnit
            )

            // Inputs Card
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
                    // Section Unit & Reset Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = labels.dimUnitLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            UnitToggleRow(
                                options = DimensionUnit.entries.map { it to it.shortLabel },
                                selected = state.dimensionUnit,
                                onSelect = onDimensionUnitChange,
                                tagPrefix = "dim_unit"
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onResetInputs)
                                .testTag("material_reset_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = labels.resetInputs,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = labels.resetInputs,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Shape-specific cross-section inputs
                    val unitSuffix = state.dimensionUnit.shortLabel
                    when (state.selectedShape) {
                        MaterialShape.SQUARE -> {
                            NumericSpecField(
                                label = labels.dimSideWidth,
                                value = state.dim1Input,
                                suffix = unitSuffix,
                                onValueChange = onDim1Change,
                                testTag = "input_dim1"
                            )
                        }

                        MaterialShape.ROUND -> {
                            NumericSpecField(
                                label = labels.dimDiameter,
                                value = state.dim1Input,
                                suffix = unitSuffix,
                                onValueChange = onDim1Change,
                                testTag = "input_dim1"
                            )
                        }

                        MaterialShape.FLAT_BAR -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NumericSpecField(
                                    label = labels.dimWidth,
                                    value = state.dim1Input,
                                    suffix = unitSuffix,
                                    onValueChange = onDim1Change,
                                    modifier = Modifier.weight(1f),
                                    testTag = "input_dim1"
                                )
                                NumericSpecField(
                                    label = labels.dimThickness,
                                    value = state.dim2Input,
                                    suffix = unitSuffix,
                                    onValueChange = onDim2Change,
                                    modifier = Modifier.weight(1f),
                                    testTag = "input_dim2"
                                )
                            }
                        }

                        MaterialShape.PIPE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NumericSpecField(
                                    label = labels.dimOuterDiameter,
                                    value = state.dim1Input,
                                    suffix = unitSuffix,
                                    onValueChange = onDim1Change,
                                    modifier = Modifier.weight(1f),
                                    testTag = "input_dim1"
                                )
                                NumericSpecField(
                                    label = labels.dimWallThickness,
                                    value = state.dim2Input,
                                    suffix = unitSuffix,
                                    onValueChange = onDim2Change,
                                    modifier = Modifier.weight(1f),
                                    testTag = "input_dim2"
                                )
                            }
                        }

                        MaterialShape.SQUARE_PIPE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NumericSpecField(
                                    label = labels.dimSideWidth,
                                    value = state.dim1Input,
                                    suffix = unitSuffix,
                                    onValueChange = onDim1Change,
                                    modifier = Modifier.weight(1f),
                                    testTag = "input_dim1"
                                )
                                NumericSpecField(
                                    label = labels.dimWallThickness,
                                    value = state.dim2Input,
                                    suffix = unitSuffix,
                                    onValueChange = onDim2Change,
                                    modifier = Modifier.weight(1f),
                                    testTag = "input_dim2"
                                )
                            }
                        }

                        MaterialShape.ANGLE -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = state.equalAngle,
                                    onClick = { onToggleEqualAngle(!state.equalAngle) },
                                    label = {
                                        Text(
                                            text = labels.equalLegs,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("angle_equal_toggle")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NumericSpecField(
                                        label = labels.dimSideA,
                                        value = state.dim1Input,
                                        suffix = unitSuffix,
                                        onValueChange = onDim1Change,
                                        modifier = Modifier.weight(1f),
                                        testTag = "input_dim1"
                                    )
                                    NumericSpecField(
                                        label = labels.dimSideB,
                                        value = if (state.equalAngle) state.dim1Input else state.dim2Input,
                                        suffix = unitSuffix,
                                        onValueChange = onDim2Change,
                                        enabled = !state.equalAngle,
                                        modifier = Modifier.weight(1f),
                                        testTag = "input_dim2"
                                    )
                                    NumericSpecField(
                                        label = labels.dimThickness,
                                        value = state.dim3Input,
                                        suffix = unitSuffix,
                                        onValueChange = onDim3Change,
                                        modifier = Modifier.weight(1f),
                                        testTag = "input_dim3"
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Length & Unit row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NumericSpecField(
                            label = labels.dimLength,
                            value = state.lengthInput,
                            suffix = state.lengthUnit.shortLabel,
                            onValueChange = onLengthChange,
                            modifier = Modifier.weight(1f),
                            testTag = "input_length"
                        )

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = labels.lengthUnitLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            UnitToggleRow(
                                options = LengthUnit.entries.map { it to it.shortLabel },
                                selected = state.lengthUnit,
                                onSelect = onLengthUnitChange,
                                tagPrefix = "length_unit"
                            )
                        }
                    }

                    // Quantity Stepper Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NumericSpecField(
                            label = labels.dimQuantity,
                            value = state.quantityInput,
                            suffix = labels.piecesShort,
                            onValueChange = onQuantityChange,
                            isIntegerOnly = true,
                            modifier = Modifier.weight(1f),
                            testTag = "input_quantity"
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StepperButton(
                                icon = Icons.Outlined.Remove,
                                contentDescription = "Decrease quantity",
                                onClick = { onStepQuantity(-1) },
                                testTag = "qty_minus_button"
                            )
                            StepperButton(
                                icon = Icons.Outlined.Add,
                                contentDescription = "Increase quantity",
                                onClick = { onStepQuantity(1) },
                                testTag = "qty_plus_button"
                            )
                        }
                    }

                    // Validation Error Banner
                    AnimatedVisibility(visible = !state.result.isValid) {
                        val errMsg = when (state.result.error) {
                            MaterialValidationError.PIPE_WALL_TOO_THICK -> labels.errPipeWallTooThick
                            MaterialValidationError.SQUARE_PIPE_WALL_TOO_THICK -> labels.errSquarePipeWallTooThick
                            MaterialValidationError.ANGLE_WALL_TOO_THICK -> labels.errAngleWallTooThick
                            MaterialValidationError.NON_POSITIVE_INPUT,
                            MaterialValidationError.NONE -> labels.errInvalidPositive
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("material_validation_error")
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
                                    text = errMsg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // Total Steel Weight Hero Result Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(
                    1.5.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("material_result_card")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = labels.totalWeightLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            val displayWeight = if (state.result.isValid) {
                                formatWeight(state.result.totalWeightKg)
                            } else {
                                "0.00"
                            }
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayWeight,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("total_weight_text")
                                )
                                Text(
                                    text = "kg",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                        }

                        if (state.result.isValid && state.result.totalWeightKg >= 1000.0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${formatWeight(state.result.totalWeightKg / 1000.0)} MT",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // 3-Column Metrics Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricColumn(
                            label = labels.weightPerPiece,
                            value = if (state.result.isValid) "${formatWeight(state.result.weightPerPieceKg)} kg" else "—",
                            modifier = Modifier.weight(1f)
                        )
                        MetricColumn(
                            label = labels.weightPerMeter,
                            value = if (state.result.isValid) "${formatWeight(state.result.weightPerMeterKg)} kg/m" else "—",
                            modifier = Modifier.weight(1f)
                        )
                        MetricColumn(
                            label = labels.crossSectionArea,
                            value = if (state.result.isValid) "${formatArea(state.result.crossSectionAreaMm2)} mm²" else "—",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Actions Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onCopyWeight(state.result.totalWeightKg) },
                            enabled = state.result.isValid,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_weight_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_result),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(labels.copyWeight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = onAddToList,
                            enabled = state.result.isValid,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("add_to_list_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlaylistAdd,
                                contentDescription = stringResource(R.string.cd_add_to_list),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(labels.addToList, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Saved Material Batch List
            AnimatedVisibility(visible = state.savedItems.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("saved_materials_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${labels.materialListTitle} (${state.savedItems.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = labels.clearAll,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onClearSavedItems)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("clear_saved_materials_button")
                            )
                        }

                        state.savedItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ShapeThumbnailIcon(
                                        shape = item.shape,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${shapeLabel(item.shape, labels)} · ${item.specSummary}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.lengthSummary} × ${item.quantity} ${labels.piecesShort}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${formatWeight(item.weightKg)} kg",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { onRemoveSavedItem(item.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_remove_item),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = labels.grandTotalWeight,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${formatWeight(state.grandTotalWeightKg)} kg",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("grand_total_weight_text")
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
private fun NumericSpecField(
    label: String,
    value: String,
    suffix: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isIntegerOnly: Boolean = false,
    testTag: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        suffix = {
            Text(
                text = suffix,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        textStyle = MaterialTheme.typography.titleMedium.copy(
            fontFamily = JetBrainsMonoFontFamily
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isIntegerOnly) KeyboardType.Number else KeyboardType.Decimal
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.45f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.3f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
private fun <T> UnitToggleRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    tagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(modifier = Modifier.padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            options.forEach { (option, label) ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.surfaceContainer
                        )
                        .clickable { onSelect(option) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("${tagPrefix}_${label}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.onSecondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun shapeLabel(shape: MaterialShape, labels: LocalizedLabels): String {
    return when (shape) {
        MaterialShape.SQUARE -> labels.shapeSquare
        MaterialShape.ROUND -> labels.shapeRound
        MaterialShape.FLAT_BAR -> labels.shapeBar
        MaterialShape.PIPE -> labels.shapePipe
        MaterialShape.SQUARE_PIPE -> labels.shapeSquarePipe
        MaterialShape.ANGLE -> labels.shapeAngle
    }
}
