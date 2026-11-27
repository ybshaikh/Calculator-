package com.example

import com.example.domain.DimensionUnit
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.LengthUnit
import com.example.domain.MaterialCalculationInput
import com.example.domain.MaterialShape
import com.example.domain.MaterialValidationError
import com.example.domain.SteelMaterialCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SteelCalculatorUnitTest {

    @Test
    fun `calculator evaluates precedence parentheses and percentages accurately`() {
        val res1 = ExpressionEvaluator.evaluate("12+3×4") as EvalResult.Success
        assertEquals("24", res1.formatted)

        val res2 = ExpressionEvaluator.evaluate("(12+3)×4") as EvalResult.Success
        assertEquals("60", res2.formatted)

        val res3 = ExpressionEvaluator.evaluate("0.1+0.2") as EvalResult.Success
        assertEquals("0.3", res3.formatted)

        val res4 = ExpressionEvaluator.evaluate("200+10%") as EvalResult.Success
        assertEquals("220", res4.formatted)

        val err = ExpressionEvaluator.evaluate("10÷0")
        assertTrue(err is EvalResult.Error)
    }

    @Test
    fun `square steel bar weight matches 7_85 g per cm3`() {
        // 10mm x 10mm x 1m -> 100 mm² * 1m * 7.85 / 1000 = 0.785 kg
        val result = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.SQUARE,
                dim1 = 10.0,
                dim2 = null,
                dim3 = null,
                length = 1.0,
                quantity = 2
            )
        )
        assertTrue(result.isValid)
        assertEquals(100.0, result.crossSectionAreaMm2, 0.001)
        assertEquals(0.785, result.weightPerMeterKg, 0.0001)
        assertEquals(0.785, result.weightPerPieceKg, 0.0001)
        assertEquals(1.57, result.totalWeightKg, 0.0001)
    }

    @Test
    fun `round steel bar weight matches standard steel table`() {
        // 12mm round bar, 1m -> pi * 144 / 4 * 7.85 / 1000 = 0.887814 kg
        val result = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.ROUND,
                dim1 = 12.0,
                dim2 = null,
                dim3 = null,
                length = 1.0,
                quantity = 1
            )
        )
        assertTrue(result.isValid)
        assertEquals(0.8878, result.weightPerMeterKg, 0.001)
    }

    @Test
    fun `flat bar steel weight matches formula`() {
        // 50mm x 6mm x 6m -> 300 * 7.85 / 1000 = 2.355 kg/m -> 14.13 kg for 6m
        val result = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.FLAT_BAR,
                dim1 = 50.0,
                dim2 = 6.0,
                dim3 = null,
                length = 6.0,
                quantity = 1
            )
        )
        assertTrue(result.isValid)
        assertEquals(2.355, result.weightPerMeterKg, 0.0001)
        assertEquals(14.13, result.totalWeightKg, 0.001)
    }

    @Test
    fun `steel pipe weight and validation work properly`() {
        // OD 48.3mm, t 3.2mm, 1m -> pi * 3.2 * (48.3 - 3.2) * 7.85 / 1000 = 3.559 kg/m
        val validPipe = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.PIPE,
                dim1 = 48.3,
                dim2 = 3.2,
                dim3 = null,
                length = 1.0,
                quantity = 1
            )
        )
        assertTrue(validPipe.isValid)
        assertEquals(3.559, validPipe.weightPerMeterKg, 0.002)

        // Invalid pipe where 2*t >= OD
        val invalidPipe = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.PIPE,
                dim1 = 20.0,
                dim2 = 10.0,
                dim3 = null,
                length = 1.0,
                quantity = 1
            )
        )
        assertFalse(invalidPipe.isValid)
        assertEquals(MaterialValidationError.PIPE_WALL_TOO_THICK, invalidPipe.error)
    }

    @Test
    fun `steel angle weight and unit conversion match formula`() {
        // 50 x 50 x 5 mm, 1m -> (50 + 50 - 5) * 5 * 7.85 / 1000 = 3.72875 kg/m
        val result = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.ANGLE,
                dim1 = 50.0,
                dim2 = 50.0,
                dim3 = 5.0,
                length = 1.0,
                quantity = 1
            )
        )
        assertTrue(result.isValid)
        assertEquals(475.0, result.crossSectionAreaMm2, 0.001)
        assertEquals(3.72875, result.weightPerMeterKg, 0.0001)

        // Inch & feet conversion check: 1 inch square bar, 10 ft
        val imperial = SteelMaterialCalculator.calculate(
            MaterialCalculationInput(
                shape = MaterialShape.SQUARE,
                dim1 = 1.0,
                dim2 = null,
                dim3 = null,
                length = 10.0,
                quantity = 1,
                dimensionUnit = DimensionUnit.INCH,
                lengthUnit = LengthUnit.FEET
            )
        )
        assertTrue(imperial.isValid)
        // 25.4^2 * 3.048 * 7.85 / 1000 = 15.436 kg
        assertEquals(15.436, imperial.totalWeightKg, 0.01)
    }
}
