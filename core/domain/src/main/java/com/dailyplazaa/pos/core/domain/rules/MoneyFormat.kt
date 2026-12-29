package com.dailyplazaa.pos.core.domain.rules

import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

/**
 * Pure Kotlin helpers for rupee amounts supporting up to 2 decimal places.
 * Whole-rupee values display without trailing ".00" (e.g. 15.0 -> "₹15", 13.5 -> "₹13.50").
 */
object MoneyFormat {
    const val MAX_DECIMALS = 2

    fun round2(value: Double): Double = round(value * 100.0) / 100.0

    fun sanitizeDecimalInput(
        raw: String,
        maxIntegerDigits: Int = 6,
        maxDecimals: Int = MAX_DECIMALS,
    ): String {
        val sb = StringBuilder()
        var dotSeen = false
        var intCount = 0
        var decCount = 0
        for (c in raw) {
            when {
                c.isDigit() -> {
                    if (!dotSeen && intCount < maxIntegerDigits) {
                        sb.append(c)
                        intCount++
                    } else if (dotSeen && decCount < maxDecimals) {
                        sb.append(c)
                        decCount++
                    }
                }
                c == '.' && !dotSeen -> {
                    if (intCount == 0) {
                        sb.append('0')
                        intCount = 1
                    }
                    sb.append('.')
                    dotSeen = true
                }
            }
        }
        return sb.toString()
    }

    fun parseRupees(raw: String): Double? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty() || cleaned == ".") return null
        val parsed = cleaned.toDoubleOrNull() ?: return null
        return round2(parsed)
    }

    fun formatRupeeNumber(value: Double): String {
        val rounded = round2(value)
        val whole = rounded.toLong()
        return if (abs(rounded - whole) < 0.0001) {
            whole.toString()
        } else {
            String.format(Locale.US, "%.2f", rounded)
        }
    }

    fun formatRupees(value: Double): String = "₹${formatRupeeNumber(value)}"
}
