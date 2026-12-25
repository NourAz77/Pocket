package com.moneytracker.app.platform

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSDateFormatterNoStyle
import platform.Foundation.NSDateFormatterShortStyle
import platform.Foundation.dateWithTimeIntervalSince1970

actual object PlatformDateFormat {
    private fun date(epochMillis: Long) = NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)

    actual fun pattern(epochMillis: Long, pattern: String): String =
        NSDateFormatter().apply { dateFormat = pattern }.stringFromDate(date(epochMillis))

    actual fun mediumDate(epochMillis: Long): String =
        NSDateFormatter().apply {
            dateStyle = NSDateFormatterMediumStyle
            timeStyle = NSDateFormatterNoStyle
        }.stringFromDate(date(epochMillis))

    actual fun shortTime(epochMillis: Long): String =
        NSDateFormatter().apply {
            dateStyle = NSDateFormatterNoStyle
            timeStyle = NSDateFormatterShortStyle
        }.stringFromDate(date(epochMillis))
}
