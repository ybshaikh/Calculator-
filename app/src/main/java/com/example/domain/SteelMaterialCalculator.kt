package com.example.domain

import kotlin.math.PI

enum class MaterialShape {
    SQUARE,
    ROUND,
    FLAT_BAR,
    PIPE,
    SQUARE_PIPE,
    ANGLE
}

enum class DimensionUnit(val shortLabel: String, val toMmFactor: Double) {
    MM("mm", 1.0),
    INCH("in", 25.4)
}

enum class LengthUnit(val shortLabel: String, val toMeterFactor: Double) {
    METER("m", 1.0),
    FEET("ft", 0.3048),
    MM("mm", 0.001)
}

enum class MaterialValidationError {
    NONE,
    NON_POSITIVE_INPUT,
    PIPE_WALL_TOO_THICK,
    SQUARE_PIPE_WALL_TOO_THICK,
    ANGLE_WALL_TOO_THICK
}

data class MaterialCalculationInput(
    val shape: MaterialShape,
    val dim1: Double?,
    val dim2: Double?,
    val dim3: Double?,
    val length: Double?,
    val quantity: Int,
    val dimensionUnit: DimensionUnit = DimensionUnit.MM,
    val lengthUnit: LengthUnit = LengthUnit.METER
)

data class MaterialCalculationResult(
    val isValid: Boolean,
    val error: MaterialValidationError = MaterialValidationError.NONE,
    val crossSectionAreaMm2: Double = 0.0,
    val weightPerMeterKg: Double = 0.0,
    val weightPerPieceKg: Double = 0.0,
    val totalWeightKg: Double = 0.0
)

object SteelMaterialCalculator {
    // Standard structural steel density: 7.85 g/cm³ (= 7850 kg/m³)
    const val STEEL_DENSITY_G_PER_CM3 = 7.85

    fun calculate(input: MaterialCalculationInput): MaterialCalculationResult {
        val lengthVal = input.length
        if (lengthVal == null || lengthVal <= 0.0 || input.quantity <= 0) {
            return MaterialCalculationResult(
                isValid = false,
                error = MaterialValidationError.NON_POSITIVE_INPUT
            )
        }

        val lengthMeters = lengthVal * input.lengthUnit.toMeterFactor
        val factor = input.dimensionUnit.toMmFactor

        val areaMm2: Double = when (input.shape) {
            MaterialShape.SQUARE -> {
                val side = input.dim1?.times(factor)
                if (side == null || side <= 0.0) {
                    return invalid(MaterialValidationError.NON_POSITIVE_INPUT)
                }
                side * side
            }

            MaterialShape.ROUND -> {
                val diameter = input.dim1?.times(factor)
                if (diameter == null || diameter <= 0.0) {
                    return invalid(MaterialValidationError.NON_POSITIVE_INPUT)
                }
                PI * (diameter * diameter) / 4.0
            }

            MaterialShape.FLAT_BAR -> {
                val width = input.dim1?.times(factor)
                val thickness = input.dim2?.times(factor)
                if (width == null || width <= 0.0 || thickness == null || thickness <= 0.0) {
                    return invalid(MaterialValidationError.NON_POSITIVE_INPUT)
                }
                width * thickness
            }

            MaterialShape.PIPE -> {
                val outerDia = input.dim1?.times(factor)
                val wallThick = input.dim2?.times(factor)
                if (outerDia == null || outerDia <= 0.0 || wallThick == null || wallThick <= 0.0) {
                    return invalid(MaterialValidationError.NON_POSITIVE_INPUT)
                }
                if (wallThick * 2.0 >= outerDia) {
                    return invalid(MaterialValidationError.PIPE_WALL_TOO_THICK)
                }
                // Cross-sectional area of hollow cylinder: pi * t * (OD - t)
                PI * wallThick * (outerDia - wallThick)
            }

            MaterialShape.SQUARE_PIPE -> {
                val outerSide = input.dim1?.times(factor)
                val wallThick = input.dim2?.times(factor)
                if (outerSide == null || outerSide <= 0.0 || wallThick == null || wallThick <= 0.0) {
                    return invalid(MaterialValidationError.NON_POSITIVE_INPUT)
                }
                if (wallThick * 2.0 >= outerSide) {
                    return invalid(MaterialValidationError.SQUARE_PIPE_WALL_TOO_THICK)
                }
                // Cross-sectional area of square hollow section: a² - (a - 2t)² = 4 * t * (a - t)
                4.0 * wallThick * (outerSide - wallThick)
            }

            MaterialShape.ANGLE -> {
                val sideA = input.dim1?.times(factor)
                val sideB = input.dim2?.times(factor)
                val thickness = input.dim3?.times(factor)
                if (sideA == null || sideA <= 0.0 || sideB == null || sideB <= 0.0 || thickness == null || thickness <= 0.0) {
                    return invalid(MaterialValidationError.NON_POSITIVE_INPUT)
                }
                if (thickness >= sideA || thickness >= sideB) {
                    return invalid(MaterialValidationError.ANGLE_WALL_TOO_THICK)
                }
                // L-angle cross-sectional area: (A + B - t) * t
                (sideA + sideB - thickness) * thickness
            }
        }

        // Weight (kg) = Area (mm²) * Length (m) * Density (g/cm³) / 1000
        val weightPerMeter = (areaMm2 * STEEL_DENSITY_G_PER_CM3) / 1000.0
        val weightPerPiece = weightPerMeter * lengthMeters
        val totalWeight = weightPerPiece * input.quantity

        return MaterialCalculationResult(
            isValid = true,
            error = MaterialValidationError.NONE,
            crossSectionAreaMm2 = areaMm2,
            weightPerMeterKg = weightPerMeter,
            weightPerPieceKg = weightPerPiece,
            totalWeightKg = totalWeight
        )
    }

    private fun invalid(error: MaterialValidationError) = MaterialCalculationResult(
        isValid = false,
        error = error
    )
}
