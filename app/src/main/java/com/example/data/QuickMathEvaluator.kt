package com.example.data

import java.text.DecimalFormat

object QuickMathEvaluator {
    private val validPattern = Regex("^[0-9+\\-*/().\\s×÷]+$")

    fun evaluate(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.length < 3 || !validPattern.matches(trimmed)) return null
        val normalized = trimmed
            .replace("×", "*")
            .replace("÷", "/")
            .replace("\\s+".toRegex(), "")
        if (normalized.none { it == '+' || it == '-' || it == '*' || it == '/' }) return null

        return runCatching {
            val parser = Parser(normalized)
            val result = parser.parseExpression()
            if (parser.pos != normalized.length || result.isNaN() || result.isInfinite()) {
                null
            } else {
                val df = DecimalFormat("#.######")
                df.format(result)
            }
        }.getOrNull()
    }

    private class Parser(private val expr: String) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '+' -> {
                        pos++
                        x += parseTerm()
                    }
                    '-' -> {
                        pos++
                        x -= parseTerm()
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < expr.length) {
                when (expr[pos]) {
                    '*' -> {
                        pos++
                        x *= parseFactor()
                    }
                    '/' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < expr.length && expr[pos] == '+') {
                pos++
                return parseFactor()
            }
            if (pos < expr.length && expr[pos] == '-') {
                pos++
                return -parseFactor()
            }
            val start = pos
            return if (pos < expr.length && expr[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos >= expr.length || expr[pos] != ')') {
                    throw IllegalArgumentException("Missing closing parenthesis")
                }
                pos++
                x
            } else {
                while (pos < expr.length && (expr[pos].isDigit() || expr[pos] == '.')) {
                    pos++
                }
                if (start == pos) throw IllegalArgumentException("Expected number")
                expr.substring(start, pos).toDouble()
            }
        }
    }
}
