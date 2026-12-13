package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit {
    DEG,
    RAD
}

sealed class MathResult {
    data class Success(val value: Double, val formatted: String) : MathResult()
    data class Error(val message: String) : MathResult()
}

object MathExpressionEngine {

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Constant(val name: String, val value: Double) : Token()
        data class Function(val name: String) : Token()
        data class Operator(val symbol: Char) : Token()
        data object LeftParen : Token()
        data object RightParen : Token()
        data object Factorial : Token()
        data object Percent : Token()
    }

    fun isEasterEggTrigger(rawExpression: String): Boolean {
        return rawExpression.trim() == "01092009"
    }

    fun evaluate(
        expression: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        precision: Int = 10
    ): MathResult {
        val cleaned = expression.trim()
        if (cleaned.isEmpty()) {
            return MathResult.Success(0.0, "0")
        }

        return try {
            val tokens = insertImplicitMultiplication(tokenize(cleaned))
            if (tokens.isEmpty()) {
                return MathResult.Success(0.0, "0")
            }
            val parser = Parser(tokens, angleUnit)
            val result = parser.parseExpression()
            if (parser.hasRemaining()) {
                return MathResult.Error("SYNTAX ERROR")
            }
            if (result.isNaN() || result.isInfinite()) {
                return MathResult.Error("MATH ERROR")
            }
            val formatted = formatNumber(result, precision)
            MathResult.Success(result, formatted)
        } catch (e: ArithmeticException) {
            MathResult.Error(e.message ?: "MATH ERROR")
        } catch (e: IllegalArgumentException) {
            MathResult.Error(e.message ?: "SYNTAX ERROR")
        } catch (_: Exception) {
            MathResult.Error("ERROR")
        }
    }

    fun formatNumber(value: Double, precision: Int = 10): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"

        // Snap near-zero values from trig/floating-point noise (e.g., sin(180°))
        val snapped = if (abs(value) < 1e-13) 0.0 else value
        if (snapped == 0.0) return "0"

        val clampedPrecision = precision.coerceIn(2, 12)
        val absVal = abs(snapped)

        // Use scientific notation for extreme magnitudes
        if (absVal >= 1e12 || (absVal > 0.0 && absVal < 1e-7)) {
            val bd = BigDecimal.valueOf(snapped)
                .round(MathContext(clampedPrecision.coerceAtMost(8), RoundingMode.HALF_UP))
            val sci = String.format(java.util.Locale.US, "%.${(clampedPrecision - 1).coerceIn(1, 7)}E", bd.toDouble())
            // Clean trailing zeros before E
            val parts = sci.split("E")
            val mantissa = parts[0].trimEnd('0').trimEnd('.')
            val exp = parts[1].replace("+", "")
            return "${mantissa}E$exp"
        }

        val bd = BigDecimal.valueOf(snapped)
            .setScale(clampedPrecision, RoundingMode.HALF_UP)
            .stripTrailingZeros()

        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val n = input.length

        while (i < n) {
            val ch = input[i]
            when {
                ch.isWhitespace() || ch == ',' -> {
                    i++
                }
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var hasDot = ch == '.'
                    i++
                    while (i < n) {
                        val c = input[i]
                        if (c.isDigit()) {
                            i++
                        } else if (c == '.' && !hasDot) {
                            hasDot = true
                            i++
                        } else if ((c == 'E' || c == 'e') && isScientificExponent(input, i)) {
                            i++
                            if (i < n && (input[i] == '+' || input[i] == '-')) {
                                i++
                            }
                            if (i >= n || !input[i].isDigit()) {
                                throw IllegalArgumentException("SYNTAX ERROR")
                            }
                            while (i < n && input[i].isDigit()) {
                                i++
                            }
                            break
                        } else {
                            break
                        }
                    }
                    val numStr = input.substring(start, i)
                    val numVal = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("SYNTAX ERROR")
                    tokens.add(Token.Number(numVal))
                }
                ch == 'π' -> {
                    tokens.add(Token.Constant("π", PI))
                    i++
                }
                ch == '√' -> {
                    tokens.add(Token.Function("sqrt"))
                    i++
                }
                ch == '∛' -> {
                    tokens.add(Token.Function("cbrt"))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < n && (input[i].isLetter() || input[i].isDigit() || input[i] == '⁻' || input[i] == '¹')) {
                        i++
                    }
                    val word = input.substring(start, i)
                    when (word.lowercase(java.util.Locale.US)) {
                        "pi" -> tokens.add(Token.Constant("π", PI))
                        "e" -> tokens.add(Token.Constant("e", Math.E))
                        "sin⁻¹", "asin" -> tokens.add(Token.Function("asin"))
                        "cos⁻¹", "acos" -> tokens.add(Token.Function("acos"))
                        "tan⁻¹", "atan" -> tokens.add(Token.Function("atan"))
                        "sin", "cos", "tan", "sqrt", "cbrt", "ln", "log", "abs", "exp" -> {
                            tokens.add(Token.Function(word.lowercase(java.util.Locale.US)))
                        }
                        else -> throw IllegalArgumentException("UNKNOWN: $word")
                    }
                }
                ch == '+' -> {
                    tokens.add(Token.Operator('+'))
                    i++
                }
                ch == '-' || ch == '−' -> {
                    tokens.add(Token.Operator('-'))
                    i++
                }
                ch == '*' || ch == '×' -> {
                    tokens.add(Token.Operator('*'))
                    i++
                }
                ch == '/' || ch == '÷' -> {
                    tokens.add(Token.Operator('/'))
                    i++
                }
                ch == '^' -> {
                    tokens.add(Token.Operator('^'))
                    i++
                }
                ch == '(' -> {
                    tokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                ch == '!' -> {
                    tokens.add(Token.Factorial)
                    i++
                }
                ch == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                else -> throw IllegalArgumentException("SYNTAX ERROR")
            }
        }
        return tokens
    }

    private fun isScientificExponent(input: String, eIndex: Int): Boolean {
        if (eIndex + 1 >= input.length) return false
        val next = input[eIndex + 1]
        if (next.isDigit()) return true
        if ((next == '+' || next == '-') && eIndex + 2 < input.length && input[eIndex + 2].isDigit()) {
            return true
        }
        return false
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.isEmpty()) return tokens
        val out = ArrayList<Token>(tokens.size + 4)
        for (i in tokens.indices) {
            val current = tokens[i]
            if (i > 0) {
                val prev = tokens[i - 1]
                val prevCanMultiply = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RightParen ||
                    prev is Token.Factorial ||
                    prev is Token.Percent

                val currCanMultiply = current is Token.Number ||
                    current is Token.Constant ||
                    current is Token.Function ||
                    current is Token.LeftParen

                if (prevCanMultiply && currCanMultiply) {
                    out.add(Token.Operator('*'))
                }
            }
            out.add(current)
        }
        return out
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit
    ) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                val op = peek()
                if (op is Token.Operator && (op.symbol == '+' || op.symbol == '-')) {
                    consume()
                    val right = parseTerm()
                    value = if (op.symbol == '+') value + right else value - right
                } else {
                    break
                }
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parseUnary()
            while (true) {
                val op = peek()
                if (op is Token.Operator && (op.symbol == '*' || op.symbol == '/')) {
                    consume()
                    val right = parseUnary()
                    if (op.symbol == '/') {
                        if (right == 0.0) throw ArithmeticException("DIV BY ZERO")
                        value /= right
                    } else {
                        value *= right
                    }
                } else {
                    break
                }
            }
            return value
        }

        private fun parseUnary(): Double {
            val op = peek()
            if (op is Token.Operator && (op.symbol == '+' || op.symbol == '-')) {
                consume()
                val operand = parseUnary()
                return if (op.symbol == '-') -operand else operand
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val op = peek()
            if (op is Token.Operator && op.symbol == '^') {
                consume()
                // Right-associative: allow unary sign in exponent, e.g. 2^-3
                val exponent = parseUnary()
                val res = base.pow(exponent)
                if (res.isNaN()) throw ArithmeticException("DOMAIN ERROR")
                return res
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    is Token.Factorial -> {
                        consume()
                        value = factorial(value)
                    }
                    is Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw IllegalArgumentException("SYNTAX ERROR")
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Constant -> {
                    consume()
                    token.value
                }
                is Token.LeftParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() is Token.RightParen) {
                        consume()
                    }
                    inner
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() is Token.LeftParen) {
                        consume()
                        val expr = parseExpression()
                        if (peek() is Token.RightParen) {
                            consume()
                        }
                        expr
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw IllegalArgumentException("SYNTAX ERROR")
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> sin(toRadiansIfNeeded(arg))
                "cos" -> cos(toRadiansIfNeeded(arg))
                "tan" -> {
                    val rad = toRadiansIfNeeded(arg)
                    val c = cos(rad)
                    if (abs(c) < 1e-15) throw ArithmeticException("UNDEFINED")
                    tan(rad)
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("DOMAIN ERROR")
                    fromRadiansIfNeeded(asin(arg))
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("DOMAIN ERROR")
                    fromRadiansIfNeeded(acos(arg))
                }
                "atan" -> fromRadiansIfNeeded(atan(arg))
                "sqrt" -> {
                    if (arg < 0.0) throw ArithmeticException("DOMAIN ERROR")
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "ln" -> {
                    if (arg <= 0.0) throw ArithmeticException("DOMAIN ERROR")
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw ArithmeticException("DOMAIN ERROR")
                    log10(arg)
                }
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw IllegalArgumentException("UNKNOWN FN")
            }
        }

        private fun toRadiansIfNeeded(value: Double): Double {
            return if (angleUnit == AngleUnit.DEG) Math.toRadians(value) else value
        }

        private fun fromRadiansIfNeeded(radians: Double): Double {
            return if (angleUnit == AngleUnit.DEG) Math.toDegrees(radians) else radians
        }

        private fun factorial(value: Double): Double {
            if (value < 0.0 || value.isNaN() || value.isInfinite()) {
                throw ArithmeticException("DOMAIN ERROR")
            }
            val rounded = value.roundToLong()
            if (abs(value - rounded.toDouble()) > 1e-9) {
                throw ArithmeticException("INTEGER ONLY")
            }
            if (rounded > 170L) {
                throw ArithmeticException("OVERFLOW")
            }
            var acc = 1.0
            for (k in 2..rounded.toInt()) {
                acc *= k
            }
            return acc
        }
    }
}
