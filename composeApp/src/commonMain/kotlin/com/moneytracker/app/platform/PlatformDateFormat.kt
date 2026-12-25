package com.moneytracker.app.platform

/** Locale-aware date formatting, done by each platform's own formatter. All inputs are epoch milliseconds. */
expect object PlatformDateFormat {
    /** Formats with an explicit pattern such as "MMMM yyyy" (same pattern letters on both platforms). */
    fun pattern(epochMillis: Long, pattern: String): String

    /** The device's medium date style, e.g. "Dec 25, 2026". */
    fun mediumDate(epochMillis: Long): String

    /** The device's short time style, e.g. "3:42 PM" or "15:42". */
    fun shortTime(epochMillis: Long): String
}
