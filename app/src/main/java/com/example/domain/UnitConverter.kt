package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

enum class ConversionDirection {
    MM_TO_INCHES,
    INCHES_TO_MM
}

enum class FractionPrecision(val denominator: Int, val label: String) {
    SIXTEENTH(16, "1/16\""),
    THIRTY_SECOND(32, "1/32\""),
    SIXTY_FOURTH(64, "1/64\"")
}

data class LengthConversionResult(
    val isValid: Boolean,
    val mm: Double = 0.0,
    val inches: Double = 0.0,
    val mmFormatted: String = "0",
    val decimalInchesFormatted: String = "0",
    val fractionInchesFormatted: String = "0\"",
    val isFractionExact: Boolean = true,
    val inchesWithBracket: String = "0 in (0\")",
    val feetAndInches: String = ""
)

object UnitConverter {
    const val MM_PER_INCH = 25.4

    fun convertMmToInches(
        mmInput: String,
        precision: FractionPrecision = FractionPrecision.SIXTEENTH
    ): LengthConversionResult {
        val mm = mmInput.trim().toDoubleOrNull()
        if (mm == null || mm < 0.0) {
            return LengthConversionResult(isValid = false)
        }
        val inches = mm / MM_PER_INCH
        return buildResult(mm = mm, inches = inches, precision = precision)
    }

    fun convertInchesToMm(
        inchesInput: String,
        precision: FractionPrecision = FractionPrecision.SIXTEENTH
    ): LengthConversionResult {
        val inches = parseInchesInput(inchesInput)
        if (inches == null || inches < 0.0) {
            return LengthConversionResult(isValid = false)
        }
        val mm = inches * MM_PER_INCH
        return buildResult(mm = mm, inches = inches, precision = precision)
    }

    /**
     * Parses decimal ("0.5", "1.25") or fractional ("1/2", "1 1/2", "3/8\"") inches.
     */
    fun parseInchesInput(raw: String): Double? {
        val cleaned = raw.trim().replace("\"", "").trim()
        if (cleaned.isEmpty()) return null

        // Plain decimal
        cleaned.toDoubleOrNull()?.let { return it }

        // Mixed fraction like "1 1/2" or simple fraction like "1/2"
        val parts = cleaned.split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when (parts.size) {
            1 -> parseSimpleFraction(parts[0])
            2 -> {
                val whole = parts[0].toDoubleOrNull() ?: return null
                val frac = parseSimpleFraction(parts[1]) ?: return null
                if (whole < 0 || frac < 0) null else whole + frac
            }
            else -> null
        }
    }

    private fun parseSimpleFraction(token: String): Double? {
        val slashIdx = token.indexOf('/')
        if (slashIdx == -1) return token.toDoubleOrNull()
        val num = token.substring(0, slashIdx).toDoubleOrNull() ?: return null
        val den = token.substring(slashIdx + 1).toDoubleOrNull() ?: return null
        if (den == 0.0) return null
        return num / den
    }

    private fun buildResult(
        mm: Double,
        inches: Double,
        precision: FractionPrecision
    ): LengthConversionResult {
        val mmFormatted = formatCleanDecimal(mm, scale = 3)
        val decInchesFormatted = formatCleanDecimal(inches, scale = 2)
        val (fractionStr, isExact) = formatFractionalInches(inches, precision.denominator)

        val bracketFraction = if (isExact) {
            "($fractionStr)"
        } else {
            "(≈ $fractionStr)"
        }
        val inchesWithBracket = "$decInchesFormatted in $bracketFraction"

        val feetSummary = if (inches >= 12.0) {
            val feet = floor(inches / 12.0).toLong()
            val remInches = inches - feet * 12.0
            val (remFrac, remExact) = formatFractionalInches(remInches, precision.denominator)
            val prefix = if (remExact) "" else "≈ "
            "$feet ft $prefix$remFrac"
        } else {
            ""
        }

        return LengthConversionResult(
            isValid = true,
            mm = mm,
            inches = inches,
            mmFormatted = mmFormatted,
            decimalInchesFormatted = decInchesFormatted,
            fractionInchesFormatted = fractionStr,
            isFractionExact = isExact,
            inchesWithBracket = inchesWithBracket,
            feetAndInches = feetSummary
        )
    }

    fun formatFractionalInches(inches: Double, denominator: Int): Pair<String, Boolean> {
        if (inches <= 0.0) return "0\"" to true

        var whole = floor(inches).toLong()
        val remainder = inches - whole
        var numerator = (remainder * denominator).roundToLong()

        if (numerator >= denominator.toLong()) {
            whole += 1
            numerator = 0
        }

        val (reducedNum, reducedDen) = if (numerator > 0L) {
            val divisor = gcd(numerator, denominator.toLong())
            (numerator / divisor) to (denominator.toLong() / divisor)
        } else {
            0L to 1L
        }

        val approxValue = whole.toDouble() + (reducedNum.toDouble() / reducedDen.toDouble())
        val isExact = abs(inches - approxValue) < 0.0005

        val formatted = when {
            whole == 0L && reducedNum == 0L -> "0\""
            whole > 0L && reducedNum == 0L -> "$whole\""
            whole == 0L -> "$reducedNum/$reducedDen\""
            else -> "$whole $reducedNum/$reducedDen\""
        }
        return formatted to isExact
    }

    private fun formatCleanDecimal(value: Double, scale: Int): String {
        if (value == 0.0) return "0"
        val bd = BigDecimal.valueOf(value)
            .setScale(scale, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return if (bd.compareTo(BigDecimal.ZERO) == 0) "0" else bd.toPlainString()
    }

    private fun gcd(a: Long, b: Long): Long {
        var x = a
        var y = b
        while (y != 0L) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0L) 1L else x
    }
}
