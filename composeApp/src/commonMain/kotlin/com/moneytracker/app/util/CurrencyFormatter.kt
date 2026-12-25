package com.moneytracker.app.util

import kotlin.math.abs
import kotlin.math.roundToLong

/** Amounts are stored as millimes (amount * 1000) to keep TND's 3 decimal places exact. */
object CurrencyFormatter {
    private const val MILLIMES_PER_UNIT = 1000L

    fun format(amountMillimes: Long, showSign: Boolean = false): String {
        val sign = when {
            showSign && amountMillimes > 0 -> "+"
            amountMillimes < 0 -> "-"
            else -> ""
        }
        val whole = abs(amountMillimes) / MILLIMES_PER_UNIT
        val fraction = abs(amountMillimes) % MILLIMES_PER_UNIT
        return "$sign${groupThousands(whole)}.${fraction.toString().padStart(3, '0')} DT"
    }

    /** Inverse of [parseInputToMillimes] — renders a raw amount back into an editable numeric string, e.g. 12500 -> "12.5". */
    fun toInputString(amountMillimes: Long): String {
        val whole = abs(amountMillimes) / MILLIMES_PER_UNIT
        val fraction = abs(amountMillimes) % MILLIMES_PER_UNIT
        if (fraction == 0L) return whole.toString()
        val fractionDigits = fraction.toString().padStart(3, '0').trimEnd('0')
        return "$whole.$fractionDigits"
    }

    fun parseInputToMillimes(input: String): Long? {
        val normalized = input.trim().replace(",", ".")
        if (normalized.isEmpty()) return null
        val value = normalized.toDoubleOrNull() ?: return null
        return (value * MILLIMES_PER_UNIT).roundToLong()
    }

    /** 1234567 -> "1,234,567" (US-style grouping, matching the previous `%,d` output). */
    private fun groupThousands(value: Long): String =
        value.toString().reversed().chunked(3).joinToString(",").reversed()
}
