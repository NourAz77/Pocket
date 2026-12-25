package com.moneytracker.app.platform

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

actual object PlatformDateFormat {
    private fun at(epochMillis: Long) = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())

    actual fun pattern(epochMillis: Long, pattern: String): String =
        at(epochMillis).format(DateTimeFormatter.ofPattern(pattern))

    actual fun mediumDate(epochMillis: Long): String =
        at(epochMillis).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    actual fun shortTime(epochMillis: Long): String =
        at(epochMillis).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
}
