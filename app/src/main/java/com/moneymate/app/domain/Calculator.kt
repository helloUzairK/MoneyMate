package com.moneymate.app.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Tiny calculator used by the amount keypad.
 * Supports + − × ÷ with normal precedence. Returns null for invalid input.
 */
object Calculator {

    private val operators = setOf('+', '−', '×', '÷')

    fun isOperator(c: Char) = c in operators

    fun hasOperator(expr: String): Boolean = expr.drop(1).any { it in operators }

    fun evaluate(expr: String): BigDecimal? {
        if (expr.isBlank()) return null
        val tokens = tokenize(expr) ?: return null
        if (tokens.isEmpty()) return null
        return try {
            // first pass: × ÷
            val stack = mutableListOf<Any>()
            var i = 0
            while (i < tokens.size) {
                val t = tokens[i]
                if (t is Char && (t == '×' || t == '÷')) {
                    val left = stack.removeAt(stack.lastIndex) as BigDecimal
                    val right = tokens.getOrNull(i + 1) as? BigDecimal ?: return left
                    stack += if (t == '×') left.multiply(right)
                    else {
                        if (right.signum() == 0) return null
                        left.divide(right, MathContext.DECIMAL64)
                    }
                    i += 2
                } else {
                    stack += t
                    i++
                }
            }
            // second pass: + −
            var result = stack[0] as BigDecimal
            var j = 1
            while (j < stack.size) {
                val op = stack[j] as Char
                val right = stack.getOrNull(j + 1) as? BigDecimal ?: break
                result = if (op == '+') result.add(right) else result.subtract(right)
                j += 2
            }
            val stripped = result.setScale(3, RoundingMode.HALF_UP).stripTrailingZeros()
            if (stripped.scale() < 0) stripped.setScale(0) else stripped
        } catch (_: Exception) {
            null
        }
    }

    private fun tokenize(expr: String): List<Any>? {
        val out = mutableListOf<Any>()
        val num = StringBuilder()
        expr.forEach { c ->
            if (c.isDigit() || c == '.') {
                num.append(c)
            } else if (c in operators) {
                if (num.isEmpty()) {
                    if (out.isEmpty() && c == '−') {
                        num.append('-')
                        return@forEach
                    }
                    return null
                }
                out += num.toString().toBigDecimalOrNull() ?: return null
                num.clear()
                out += c
            }
        }
        if (num.isNotEmpty() && num.toString() != "-") {
            out += num.toString().toBigDecimalOrNull() ?: return null
        }
        return out
    }
}
