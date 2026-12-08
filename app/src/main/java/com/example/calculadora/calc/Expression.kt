package com.example.calculadora.calc

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object CalcFormat {

    private val locale = Locale("es", "ES")

    private fun formatter(maxFraction: Int, grouping: Boolean): NumberFormat =
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = maxFraction
            minimumFractionDigits = 0
            isGroupingUsed = grouping
        }

    /** Formats a result with Spanish separators (1.234,56). */
    fun number(value: Double, grouping: Boolean = true): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "∞" else "-∞"
        if (abs(value) >= 1e15 || (value != 0.0 && abs(value) < 1e-9)) {
            val text = String.format(locale, "%.8E", value)
            return text.replace(".", ",")
        }
        return formatter(10, grouping).format(value)
    }

    /** Removes grouping separators from a displayed expression. */
    fun cleanExpression(text: String): String = text.replace(".", "")

    /** Formats the raw input while keeping the comma decimal separator. */
    fun formatInput(raw: String): String {
        if (raw.isEmpty()) return ""
        val comma = raw.indexOf(',')
        val integer = if (comma >= 0) raw.substring(0, comma) else raw
        val decimals = if (comma >= 0) raw.substring(comma) else ""
        val grouped = if (integer.length > 3 && integer.all { it.isDigit() }) {
            integer.reversed().chunked(3).joinToString(".").reversed()
        } else integer
        return grouped + decimals
    }

    fun parseInput(text: String): Double? {
        val normalized = text.replace(".", "").replace(',', '.').trim()
        if (normalized.isEmpty() || normalized == "-" || normalized == ".") return null
        return normalized.toDoubleOrNull()
    }

    fun plain(value: Long): String = value.toString()

    private fun factorial(n: Double): Double {
        if (n < 0 || n != Math.floor(n) || n > 170) throw IllegalArgumentException("factorial")
        var result = 1.0
        var i = 2
        while (i <= n.toInt()) {
            result *= i
            i++
        }
        return result
    }

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Operator(val symbol: Char) : Token()
        data class Function(val name: String) : Token()
        data object LeftParen : Token()
        data object RightParen : Token()
        data object Factorial : Token()
        data object Percent : Token()
        data object Square : Token()
    }

    private fun lex(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        val text = input
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("–", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace("²", "²")
            .replace(" ", "")
        while (i < text.length) {
            val c = text[i]
            when {
                c.isDigit() || c == '.' || c == ',' -> {
                    val start = i
                    while (i < text.length && (text[i].isDigit() || text[i] == '.' || text[i] == ',')) i++
                    val raw = text.substring(start, i).replace(".", "").replace(',', '.')
                    tokens.add(Token.Number(raw.toDoubleOrNull() ?: throw IllegalArgumentException("numero")))
                }
                c.isLetter() -> {
                    val start = i
                    while (i < text.length && text[i].isLetter()) i++
                    when (val name = text.substring(start, i).lowercase(Locale.ROOT)) {
                        "pi" -> tokens.add(Token.Number(Math.PI))
                        "e" -> tokens.add(Token.Number(Math.E))
                        "sin", "cos", "tan", "asin", "acos", "atan",
                        "log", "ln", "sqrt", "abs", "exp" -> tokens.add(Token.Function(name))
                        else -> throw IllegalArgumentException("funcion $name")
                    }
                }
                c == '+' || c == '-' || c == '*' || c == '/' || c == '^' -> {
                    tokens.add(Token.Operator(c))
                    i++
                }
                c == '(' -> { tokens.add(Token.LeftParen); i++ }
                c == ')' -> { tokens.add(Token.RightParen); i++ }
                c == '!' -> { tokens.add(Token.Factorial); i++ }
                c == '%' -> { tokens.add(Token.Percent); i++ }
                c == '²' -> { tokens.add(Token.Square); i++ }
                else -> throw IllegalArgumentException("caracter $c")
            }
        }
        return tokens
    }

    private class Parser(
        private val tokens: List<Token>,
        private val degrees: Boolean
    ) {
        private var pos = 0

        fun parse(): Double {
            val value = expression()
            if (pos != tokens.size) throw IllegalArgumentException("sobra")
            return value
        }

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun expression(): Double {
            var value = term()
            while (true) {
                val t = peek()
                if (t is Token.Operator && (t.symbol == '+' || t.symbol == '-')) {
                    pos++
                    val right = term()
                    value = if (t.symbol == '+') value + right else value - right
                } else break
            }
            return value
        }

        private fun term(): Double {
            var value = unary()
            while (true) {
                val t = peek()
                if (t is Token.Operator && (t.symbol == '*' || t.symbol == '/')) {
                    pos++
                    val right = unary()
                    value = if (t.symbol == '*') value * right else {
                        if (right == 0.0) throw ArithmeticException("division")
                        value / right
                    }
                } else if (startsPrimary(t)) {
                    value *= unary()
                } else break
            }
            return value
        }

        private fun startsPrimary(t: Token?): Boolean =
            t is Token.Number || t is Token.Function || t is Token.LeftParen

        private fun unary(): Double {
            val t = peek()
            if (t is Token.Operator && (t.symbol == '-' || t.symbol == '+')) {
                pos++
                val value = unary()
                return if (t.symbol == '-') -value else value
            }
            return power()
        }

        private fun power(): Double {
            val base = postfix()
            val t = peek()
            if (t is Token.Operator && t.symbol == '^') {
                pos++
                return base.pow(unary())
            }
            return base
        }

        private fun postfix(): Double {
            var value = primary()
            while (true) {
                when (peek()) {
                    Token.Factorial -> { pos++; value = factorial(value) }
                    Token.Percent -> { pos++; value /= 100.0 }
                    Token.Square -> { pos++; value *= value }
                    else -> return value
                }
            }
        }

        private fun primary(): Double {
            val t = peek() ?: throw IllegalArgumentException("falta")
            return when (t) {
                is Token.Number -> { pos++; t.value }
                is Token.LeftParen -> {
                    pos++
                    val value = expression()
                    if (peek() !is Token.RightParen) throw IllegalArgumentException("parentesis")
                    pos++
                    value
                }
                is Token.Function -> {
                    pos++
                    val argument = if (peek() is Token.LeftParen) {
                        pos++
                        val value = expression()
                        if (peek() !is Token.RightParen) throw IllegalArgumentException("parentesis")
                        pos++
                        value
                    } else {
                        primary()
                    }
                    applyFunction(t.name, argument)
                }
                else -> throw IllegalArgumentException("inesperado")
            }
        }

        private fun applyFunction(name: String, value: Double): Double {
            val radians = if (degrees) Math.toRadians(value) else value
            return when (name) {
                "sin" -> sin(radians)
                "cos" -> cos(radians)
                "tan" -> tan(radians)
                "asin" -> {
                    val r = Math.asin(value)
                    if (degrees) Math.toDegrees(r) else r
                }
                "acos" -> {
                    val r = Math.acos(value)
                    if (degrees) Math.toDegrees(r) else r
                }
                "atan" -> {
                    val r = Math.atan(value)
                    if (degrees) Math.toDegrees(r) else r
                }
                "log" -> log10(value)
                "ln" -> ln(value)
                "sqrt" -> {
                    if (value < 0) throw ArithmeticException("raiz")
                    sqrt(value)
                }
                "abs" -> abs(value)
                "exp" -> exp(value)
                else -> throw IllegalArgumentException("funcion")
            }
        }
    }

    fun evaluate(expression: String, degrees: Boolean = true): Double? {
        if (expression.isBlank()) return null
        return try {
            val value = Parser(lex(expression), degrees).parse()
            if (value.isNaN() || value.isInfinite()) null else value
        } catch (_: Exception) {
            null
        }
    }
}
