package com.example.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

sealed interface EvalResult {
    data class Success(val formatted: String, val value: BigDecimal) : EvalResult
    data class Error(val message: String) : EvalResult
    data object Empty : EvalResult
}

object ExpressionEvaluator {
    private val mathContext = MathContext(16, RoundingMode.HALF_UP)

    fun evaluate(rawExpression: String): EvalResult {
        val cleaned = rawExpression.trim()
        if (cleaned.isEmpty()) return EvalResult.Empty

        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Empty
            val result = Parser(tokens).parseExpression()
            EvalResult.Success(formatBigDecimal(result), result)
        } catch (e: ArithmeticException) {
            EvalResult.Error("Cannot divide by 0")
        } catch (e: Exception) {
            EvalResult.Error("Invalid expression")
        }
    }

    fun evaluatePreview(rawExpression: String): EvalResult {
        var trimmed = rawExpression.trim()
        if (trimmed.isEmpty()) return EvalResult.Empty

        // Strip trailing operators so live preview works mid-typing
        while (trimmed.isNotEmpty() && trimmed.last() in listOf('+', '-', '−', '×', '*', '÷', '/', '(')) {
            trimmed = trimmed.dropLast(1).trimEnd()
        }
        if (trimmed.isEmpty()) return EvalResult.Empty

        // Auto-close open parentheses for live preview
        val openCount = trimmed.count { it == '(' }
        val closeCount = trimmed.count { it == ')' }
        if (openCount > closeCount) {
            trimmed += ")".repeat(openCount - closeCount)
        }

        // Only show preview if expression actually has an operator or percent or parens
        val hasOperation = trimmed.any { it in listOf('+', '-', '−', '×', '*', '÷', '/', '%') }
        if (!hasOperation) return EvalResult.Empty

        return evaluate(trimmed)
    }

    fun formatBigDecimal(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.stripTrailingZeros()
        }
        val rounded = normalized.round(MathContext(12, RoundingMode.HALF_UP)).stripTrailingZeros()
        val absVal = rounded.abs()
        return if (absVal != BigDecimal.ZERO && (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-7"))) {
            rounded.toString()
        } else {
            rounded.toPlainString()
        }
    }

    private sealed interface Token {
        data class Number(val value: BigDecimal) : Token
        data class Operator(val symbol: Char) : Token
        data object Percent : Token
        data object LeftParen : Token
        data object RightParen : Token
    }

    private fun tokenize(input: String): List<Token> {
        val normalized = input
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace(" ", "")

        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < normalized.length) {
            val c = normalized[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var dotSeen = c == '.'
                    i++
                    while (i < normalized.length && (normalized[i].isDigit() || (normalized[i] == '.' && !dotSeen))) {
                        if (normalized[i] == '.') dotSeen = true
                        i++
                    }
                    val numStr = normalized.substring(start, i)
                    val bd = if (numStr == ".") BigDecimal.ZERO else BigDecimal(numStr)
                    // Implicit multiplication like 2(3) or (2)(3)
                    if (tokens.lastOrNull() is Token.RightParen || tokens.lastOrNull() is Token.Percent) {
                        tokens.add(Token.Operator('*'))
                    }
                    tokens.add(Token.Number(bd))
                }

                c == '(' -> {
                    val prev = tokens.lastOrNull()
                    if (prev is Token.Number || prev is Token.RightParen || prev is Token.Percent) {
                        tokens.add(Token.Operator('*'))
                    }
                    tokens.add(Token.LeftParen)
                    i++
                }

                c == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }

                c == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }

                c in listOf('+', '-', '*', '/') -> {
                    tokens.add(Token.Operator(c))
                    i++
                }

                else -> throw IllegalArgumentException("Unexpected character: $c")
            }
        }
        return tokens
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): BigDecimal {
            var left = parseTerm()
            while (true) {
                val op = peek() as? Token.Operator ?: break
                if (op.symbol != '+' && op.symbol != '-') break
                consume()
                val rightWithPercent = parseTermWithRelativePercent(left)
                left = if (op.symbol == '+') {
                    left.add(rightWithPercent, mathContext)
                } else {
                    left.subtract(rightWithPercent, mathContext)
                }
            }
            return left
        }

        private fun parseTermWithRelativePercent(baseLeft: BigDecimal): BigDecimal {
            // Check if the immediate term is a single factor followed by '%' (e.g., 200 + 10%)
            val savedPos = pos
            val maybeSingle = tryParseSimplePercentTerm()
            if (maybeSingle != null) {
                return baseLeft.multiply(maybeSingle, mathContext)
                    .divide(BigDecimal(100), mathContext)
            }
            pos = savedPos
            return parseTerm()
        }

        private fun tryParseSimplePercentTerm(): BigDecimal? {
            if (peek() is Token.Number) {
                val num = (consume() as Token.Number).value
                if (peek() is Token.Percent) {
                    consume()
                    // Make sure it's not followed by * or /
                    val nextOp = peek() as? Token.Operator
                    if (nextOp == null || nextOp.symbol == '+' || nextOp.symbol == '-') {
                        return num
                    }
                }
            }
            return null
        }

        private fun parseTerm(): BigDecimal {
            var left = parseFactor()
            while (true) {
                val op = peek() as? Token.Operator ?: break
                if (op.symbol != '*' && op.symbol != '/') break
                consume()
                val right = parseFactor()
                left = if (op.symbol == '*') {
                    left.multiply(right, mathContext)
                } else {
                    if (right.compareTo(BigDecimal.ZERO) == 0) {
                        throw ArithmeticException("Division by zero")
                    }
                    left.divide(right, mathContext)
                }
            }
            return left
        }

        private fun parseFactor(): BigDecimal {
            val token = peek() ?: throw IllegalStateException("Unexpected end of expression")
            var value = when (token) {
                is Token.Operator -> {
                    when (token.symbol) {
                        '-' -> {
                            consume()
                            parseFactor().negate()
                        }
                        '+' -> {
                            consume()
                            parseFactor()
                        }
                        else -> throw IllegalStateException("Unexpected operator: ${token.symbol}")
                    }
                }

                is Token.Number -> {
                    consume()
                    token.value
                }

                Token.LeftParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() != Token.RightParen) {
                        throw IllegalStateException("Missing closing parenthesis")
                    }
                    consume()
                    inner
                }

                else -> throw IllegalStateException("Unexpected token: $token")
            }

            while (peek() is Token.Percent) {
                consume()
                value = value.divide(BigDecimal(100), mathContext)
            }
            return value
        }
    }
}
