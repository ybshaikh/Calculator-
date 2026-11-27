package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.domain.ConversionDirection
import com.example.domain.DimensionUnit
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.FractionPrecision
import com.example.domain.LengthConversionResult
import com.example.domain.LengthUnit
import com.example.domain.MaterialCalculationInput
import com.example.domain.MaterialCalculationResult
import com.example.domain.MaterialShape
import com.example.domain.SteelMaterialCalculator
import com.example.domain.UnitConverter
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

enum class AppTab {
    CALCULATOR,
    MATERIAL,
    CONVERTER
}

data class CalcHistoryItem(
    val id: Long,
    val expression: String,
    val result: String
)

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorMessage: String? = null,
    val justEvaluated: Boolean = false,
    val history: List<CalcHistoryItem> = emptyList()
)

data class SavedMaterialItem(
    val id: Long,
    val shape: MaterialShape,
    val specSummary: String,
    val lengthSummary: String,
    val quantity: Int,
    val weightKg: Double
)

data class MaterialUiState(
    val selectedShape: MaterialShape = MaterialShape.SQUARE,
    val dimensionUnit: DimensionUnit = DimensionUnit.MM,
    val lengthUnit: LengthUnit = LengthUnit.METER,
    val dim1Input: String = "25",
    val dim2Input: String = "6",
    val dim3Input: String = "5",
    val equalAngle: Boolean = true,
    val lengthInput: String = "6",
    val quantityInput: String = "1",
    val result: MaterialCalculationResult = SteelMaterialCalculator.calculate(
        MaterialCalculationInput(
            shape = MaterialShape.SQUARE,
            dim1 = 25.0,
            dim2 = 6.0,
            dim3 = 5.0,
            length = 6.0,
            quantity = 1
        )
    ),
    val savedItems: List<SavedMaterialItem> = emptyList()
) {
    val grandTotalWeightKg: Double
        get() = savedItems.sumOf { it.weightKg }
}

data class UnitConverterUiState(
    val direction: ConversionDirection = ConversionDirection.MM_TO_INCHES,
    val precision: FractionPrecision = FractionPrecision.SIXTEENTH,
    val inputText: String = "12.7",
    val result: LengthConversionResult = UnitConverter.convertMmToInches(
        mmInput = "12.7",
        precision = FractionPrecision.SIXTEENTH
    )
)

class SteelCalcViewModel : ViewModel() {
    private val _selectedTab = MutableStateFlow(AppTab.CALCULATOR)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.ENGLISH)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _calculatorState = MutableStateFlow(CalculatorUiState())
    val calculatorState: StateFlow<CalculatorUiState> = _calculatorState.asStateFlow()

    private val _materialState = MutableStateFlow(MaterialUiState())
    val materialState: StateFlow<MaterialUiState> = _materialState.asStateFlow()

    private val _converterState = MutableStateFlow(UnitConverterUiState())
    val converterState: StateFlow<UnitConverterUiState> = _converterState.asStateFlow()

    private var nextHistoryId = 1L
    private var nextSavedMaterialId = 1L

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun toggleLanguage() {
        _language.update { current ->
            if (current == AppLanguage.ENGLISH) AppLanguage.MARATHI else AppLanguage.ENGLISH
        }
    }

    // --- Calculator Actions ---

    fun onCalcDigit(digit: String) {
        _calculatorState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            if (digit == ".") {
                val lastSegment = base.takeLastWhile { it.isDigit() || it == '.' }
                if (lastSegment.contains('.')) return@update state
                val nextExpr = if (lastSegment.isEmpty()) "${base}0." else "$base."
                return@update updateExprState(state, nextExpr, justEvaluated = false)
            }
            updateExprState(state, base + digit, justEvaluated = false)
        }
    }

    fun onCalcOperator(op: String) {
        _calculatorState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                if (op == "−") {
                    return@update updateExprState(state, "−", justEvaluated = false)
                }
                return@update state
            }
            val operators = setOf('+', '−', '×', '÷')
            val nextExpr = if (current.last() in operators) {
                current.dropLast(1) + op
            } else if (current.last() == '(' && op != "−") {
                current
            } else {
                current + op
            }
            updateExprState(state, nextExpr, justEvaluated = false)
        }
    }

    fun onCalcPercent() {
        _calculatorState.update { state ->
            val current = state.expression
            if (current.isEmpty()) return@update state
            val last = current.last()
            if (last.isDigit() || last == ')') {
                updateExprState(state, "$current%", justEvaluated = false)
            } else {
                state
            }
        }
    }

    fun onCalcParenthesis() {
        _calculatorState.update { state ->
            val current = if (state.justEvaluated) "" else state.expression
            val openCount = current.count { it == '(' }
            val closeCount = current.count { it == ')' }
            val last = current.lastOrNull()
            val shouldClose = openCount > closeCount && (last != null && (last.isDigit() || last == ')' || last == '%'))
            val next = current + if (shouldClose) ")" else "("
            updateExprState(state, next, justEvaluated = false)
        }
    }

    fun onCalcToggleSign() {
        _calculatorState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                return@update updateExprState(state, "−", justEvaluated = false)
            }
            val next = if (current.startsWith("−") && current.drop(1).all { it.isDigit() || it == '.' }) {
                current.drop(1)
            } else if (current.all { it.isDigit() || it == '.' }) {
                "−$current"
            } else {
                "−($current)"
            }
            updateExprState(state, next, justEvaluated = false)
        }
    }

    fun onCalcBackspace() {
        _calculatorState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val next = state.expression.dropLast(1)
            updateExprState(state, next, justEvaluated = false)
        }
    }

    fun onCalcClear() {
        _calculatorState.update { state ->
            state.copy(
                expression = "",
                previewResult = "",
                errorMessage = null,
                justEvaluated = false
            )
        }
    }

    fun onCalcEquals() {
        _calculatorState.update { state ->
            if (state.expression.isBlank()) return@update state
            when (val res = ExpressionEvaluator.evaluate(state.expression)) {
                is EvalResult.Success -> {
                    val item = CalcHistoryItem(
                        id = nextHistoryId++,
                        expression = state.expression,
                        result = res.formatted
                    )
                    val updatedHistory = (listOf(item) + state.history).take(20)
                    state.copy(
                        expression = res.formatted,
                        previewResult = "",
                        errorMessage = null,
                        justEvaluated = true,
                        history = updatedHistory
                    )
                }

                is EvalResult.Error -> {
                    state.copy(errorMessage = res.message)
                }

                EvalResult.Empty -> state
            }
        }
    }

    fun onReuseHistory(item: CalcHistoryItem) {
        _calculatorState.update { state ->
            updateExprState(state, item.result, justEvaluated = true)
        }
    }

    fun onClearHistory() {
        _calculatorState.update { it.copy(history = emptyList()) }
    }

    fun sendCurrentResultToMaterialLength() {
        val state = _calculatorState.value
        val candidate = state.previewResult.ifBlank { state.expression }
        val numeric = candidate.replace('−', '-').toDoubleOrNull()
        if (numeric != null && numeric > 0.0) {
            onLengthChange(candidate.replace('−', '-'))
            _selectedTab.value = AppTab.MATERIAL
        }
    }

    private fun updateExprState(
        state: CalculatorUiState,
        newExpr: String,
        justEvaluated: Boolean
    ): CalculatorUiState {
        val preview = when (val p = ExpressionEvaluator.evaluatePreview(newExpr)) {
            is EvalResult.Success -> p.formatted
            else -> ""
        }
        return state.copy(
            expression = newExpr,
            previewResult = preview,
            errorMessage = null,
            justEvaluated = justEvaluated
        )
    }

    // --- Material Calculator Actions ---

    fun onSelectShape(shape: MaterialShape) {
        _materialState.update { state ->
            val nextState = when (shape) {
                MaterialShape.SQUARE -> state.copy(
                    selectedShape = shape,
                    dim1Input = if (state.dim1Input.isBlank()) "25" else state.dim1Input
                )

                MaterialShape.ROUND -> state.copy(
                    selectedShape = shape,
                    dim1Input = if (state.dim1Input.isBlank()) "20" else state.dim1Input
                )

                MaterialShape.FLAT_BAR -> state.copy(
                    selectedShape = shape,
                    dim1Input = if (state.dim1Input.isBlank()) "50" else state.dim1Input,
                    dim2Input = if (state.dim2Input.isBlank()) "6" else state.dim2Input
                )

                MaterialShape.PIPE -> state.copy(
                    selectedShape = shape,
                    dim1Input = if (state.dim1Input.isBlank()) "48.3" else state.dim1Input,
                    dim2Input = if (state.dim2Input.isBlank()) "3.2" else state.dim2Input
                )

                MaterialShape.SQUARE_PIPE -> state.copy(
                    selectedShape = shape,
                    dim1Input = if (state.dim1Input.isBlank()) "40" else state.dim1Input,
                    dim2Input = if (state.dim2Input.isBlank()) "2" else state.dim2Input
                )

                MaterialShape.ANGLE -> {
                    val a = state.dim1Input.ifBlank { "50" }
                    val b = if (state.equalAngle) a else state.dim2Input.ifBlank { "50" }
                    val t = state.dim3Input.ifBlank { "5" }
                    state.copy(
                        selectedShape = shape,
                        dim1Input = a,
                        dim2Input = b,
                        dim3Input = t
                    )
                }
            }
            recalculateMaterial(nextState)
        }
    }

    fun onDimensionUnitChange(unit: DimensionUnit) {
        _materialState.update { state ->
            recalculateMaterial(state.copy(dimensionUnit = unit))
        }
    }

    fun onLengthUnitChange(unit: LengthUnit) {
        _materialState.update { state ->
            recalculateMaterial(state.copy(lengthUnit = unit))
        }
    }

    fun onDim1Change(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        _materialState.update { state ->
            val updatedDim2 = if (state.selectedShape == MaterialShape.ANGLE && state.equalAngle) {
                sanitized
            } else {
                state.dim2Input
            }
            recalculateMaterial(state.copy(dim1Input = sanitized, dim2Input = updatedDim2))
        }
    }

    fun onDim2Change(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        _materialState.update { state ->
            recalculateMaterial(state.copy(dim2Input = sanitized, equalAngle = false))
        }
    }

    fun onDim3Change(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        _materialState.update { state ->
            recalculateMaterial(state.copy(dim3Input = sanitized))
        }
    }

    fun onToggleEqualAngle(equal: Boolean) {
        _materialState.update { state ->
            val updatedDim2 = if (equal) state.dim1Input else state.dim2Input
            recalculateMaterial(state.copy(equalAngle = equal, dim2Input = updatedDim2))
        }
    }

    fun onLengthChange(value: String) {
        val sanitized = sanitizeDecimalInput(value)
        _materialState.update { state ->
            recalculateMaterial(state.copy(lengthInput = sanitized))
        }
    }

    fun onQuantityChange(value: String) {
        val sanitized = value.filter { it.isDigit() }.take(6)
        _materialState.update { state ->
            recalculateMaterial(state.copy(quantityInput = sanitized))
        }
    }

    fun onStepQuantity(delta: Int) {
        _materialState.update { state ->
            val current = state.quantityInput.toIntOrNull() ?: 1
            val next = (current + delta).coerceIn(1, 99999)
            recalculateMaterial(state.copy(quantityInput = next.toString()))
        }
    }

    fun onResetMaterialInputs() {
        _materialState.update { state ->
            val defaults = when (state.selectedShape) {
                MaterialShape.SQUARE -> state.copy(dim1Input = "25", lengthInput = "6", quantityInput = "1")
                MaterialShape.ROUND -> state.copy(dim1Input = "20", lengthInput = "6", quantityInput = "1")
                MaterialShape.FLAT_BAR -> state.copy(dim1Input = "50", dim2Input = "6", lengthInput = "6", quantityInput = "1")
                MaterialShape.PIPE -> state.copy(dim1Input = "48.3", dim2Input = "3.2", lengthInput = "6", quantityInput = "1")
                MaterialShape.SQUARE_PIPE -> state.copy(dim1Input = "40", dim2Input = "2", lengthInput = "6", quantityInput = "1")
                MaterialShape.ANGLE -> state.copy(dim1Input = "50", dim2Input = "50", dim3Input = "5", equalAngle = true, lengthInput = "6", quantityInput = "1")
            }
            recalculateMaterial(defaults)
        }
    }

    fun onAddCurrentMaterialToList() {
        _materialState.update { state ->
            if (!state.result.isValid) return@update state
            val unit = state.dimensionUnit.shortLabel
            val lenUnit = state.lengthUnit.shortLabel
            val qty = state.quantityInput.toIntOrNull() ?: 1
            val spec = when (state.selectedShape) {
                MaterialShape.SQUARE -> "${state.dim1Input} × ${state.dim1Input} $unit"
                MaterialShape.ROUND -> "Ø${state.dim1Input} $unit"
                MaterialShape.FLAT_BAR -> "${state.dim1Input} × ${state.dim2Input} $unit"
                MaterialShape.PIPE -> "OD ${state.dim1Input} × ${state.dim2Input} $unit"
                MaterialShape.SQUARE_PIPE -> "${state.dim1Input} × ${state.dim1Input} × ${state.dim2Input} $unit"
                MaterialShape.ANGLE -> "${state.dim1Input} × ${state.dim2Input} × ${state.dim3Input} $unit"
            }
            val lengthSummary = "${state.lengthInput} $lenUnit"
            val newItem = SavedMaterialItem(
                id = nextSavedMaterialId++,
                shape = state.selectedShape,
                specSummary = spec,
                lengthSummary = lengthSummary,
                quantity = qty,
                weightKg = state.result.totalWeightKg
            )
            state.copy(savedItems = listOf(newItem) + state.savedItems)
        }
    }

    fun onRemoveSavedMaterial(id: Long) {
        _materialState.update { state ->
            state.copy(savedItems = state.savedItems.filterNot { it.id == id })
        }
    }

    fun onClearSavedMaterials() {
        _materialState.update { state ->
            state.copy(savedItems = emptyList())
        }
    }

    private fun recalculateMaterial(state: MaterialUiState): MaterialUiState {
        val d1 = state.dim1Input.toDoubleOrNull()
        val d2 = if (state.selectedShape == MaterialShape.ANGLE && state.equalAngle) {
            d1
        } else {
            state.dim2Input.toDoubleOrNull()
        }
        val d3 = state.dim3Input.toDoubleOrNull()
        val len = state.lengthInput.toDoubleOrNull()
        val qty = state.quantityInput.toIntOrNull() ?: 0

        val result = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = state.selectedShape,
                dim1 = d1,
                dim2 = d2,
                dim3 = d3,
                length = len,
                quantity = qty,
                dimensionUnit = state.dimensionUnit,
                lengthUnit = state.lengthUnit
            )
        )
        return state.copy(result = result)
    }

    // --- mm <-> Inches Converter Actions ---

    fun onConverterInputChange(raw: String) {
        val sanitized = raw.filter { it.isDigit() || it == '.' || it == '/' || it == ' ' }.take(14)
        _converterState.update { state ->
            recalculateConverter(state.copy(inputText = sanitized))
        }
    }

    fun onConverterDirectionChange(direction: ConversionDirection) {
        _converterState.update { state ->
            if (state.direction == direction) return@update state
            val newInput = if (state.result.isValid) {
                if (direction == ConversionDirection.MM_TO_INCHES) {
                    state.result.mmFormatted
                } else {
                    state.result.decimalInchesFormatted
                }
            } else {
                if (direction == ConversionDirection.MM_TO_INCHES) "12.7" else "0.5"
            }
            recalculateConverter(state.copy(direction = direction, inputText = newInput))
        }
    }

    fun onConverterSwapDirection() {
        val nextDir = if (_converterState.value.direction == ConversionDirection.MM_TO_INCHES) {
            ConversionDirection.INCHES_TO_MM
        } else {
            ConversionDirection.MM_TO_INCHES
        }
        onConverterDirectionChange(nextDir)
    }

    fun onConverterPrecisionChange(precision: FractionPrecision) {
        _converterState.update { state ->
            recalculateConverter(state.copy(precision = precision))
        }
    }

    fun onApplyConverterPresetMm(mmValue: String) {
        _converterState.update { state ->
            recalculateConverter(
                state.copy(
                    direction = ConversionDirection.MM_TO_INCHES,
                    inputText = mmValue
                )
            )
        }
    }

    private fun recalculateConverter(state: UnitConverterUiState): UnitConverterUiState {
        val result = when (state.direction) {
            ConversionDirection.MM_TO_INCHES -> UnitConverter.convertMmToInches(
                mmInput = state.inputText,
                precision = state.precision
            )

            ConversionDirection.INCHES_TO_MM -> UnitConverter.convertInchesToMm(
                inchesInput = state.inputText,
                precision = state.precision
            )
        }
        return state.copy(result = result)
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val filtered = raw.filter { it.isDigit() || it == '.' }
        val firstDot = filtered.indexOf('.')
        if (firstDot == -1) return filtered.take(8)
        val beforeDot = filtered.substring(0, firstDot + 1)
        val afterDot = filtered.substring(firstDot + 1).replace(".", "")
        return (beforeDot + afterDot).take(9)
    }
}

fun formatWeight(kg: Double): String {
    return when {
        kg <= 0.0 -> "0.00"
        kg < 0.01 -> String.format(Locale.US, "%.4f", kg)
        kg < 100.0 -> String.format(Locale.US, "%.3f", kg)
        else -> String.format(Locale.US, "%.2f", kg)
    }
}

fun formatArea(areaMm2: Double): String {
    return when {
        areaMm2 <= 0.0 -> "0"
        areaMm2 < 100.0 -> String.format(Locale.US, "%.2f", areaMm2)
        else -> String.format(Locale.US, "%.1f", areaMm2)
    }
}
