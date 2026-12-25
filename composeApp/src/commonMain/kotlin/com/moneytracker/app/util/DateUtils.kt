package com.moneytracker.app.util

import com.moneytracker.app.platform.PlatformDateFormat
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

object DateUtils {
    private val zone: TimeZone get() = TimeZone.currentSystemDefault()

    fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

    fun today(): LocalDate = Clock.System.todayIn(zone)

    fun toLocalDateTime(epochMillis: Long): LocalDateTime =
        Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(zone)

    fun toEpochMillis(dateTime: LocalDateTime): Long =
        dateTime.toInstant(zone).toEpochMilliseconds()

    fun toLocalDate(epochMillis: Long): LocalDate = toLocalDateTime(epochMillis).date

    fun startOfDayMillis(date: LocalDate): Long = date.atStartOfDayIn(zone).toEpochMilliseconds()

    /** Material date pickers work in UTC midnight milliseconds — these convert to and from a local date. */
    fun toPickerMillis(date: LocalDate): Long = date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    fun fromPickerMillis(utcMillis: Long): LocalDate =
        Instant.fromEpochMilliseconds(utcMillis).toLocalDateTime(TimeZone.UTC).date

    fun formatDayHeader(epochMillis: Long): String = formatDayHeader(toLocalDate(epochMillis))

    fun formatTime(epochMillis: Long): String = PlatformDateFormat.shortTime(epochMillis)

    /** e.g. "December 2026" for any date in that month. */
    fun formatMonth(dateInMonth: LocalDate): String =
        PlatformDateFormat.pattern(startOfDayMillis(firstDayOfMonth(dateInMonth)), "MMMM yyyy")

    fun firstDayOfMonth(date: LocalDate): LocalDate = LocalDate(date.year, date.month, 1)

    fun lastDayOfMonth(date: LocalDate): LocalDate =
        firstDayOfMonth(date).plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)

    /** Monday of the ISO week containing [date]. */
    fun startOfWeek(date: LocalDate): LocalDate =
        date.minus(date.dayOfWeek.isoDayNumber - DayOfWeek.MONDAY.isoDayNumber, DateTimeUnit.DAY)

    fun monthRangeMillis(dateInMonth: LocalDate): Pair<Long, Long> =
        dateRangeMillis(firstDayOfMonth(dateInMonth), lastDayOfMonth(dateInMonth))

    fun dateRangeMillis(start: LocalDate, end: LocalDate): Pair<Long, Long> {
        val startMillis = startOfDayMillis(start)
        val endMillis = startOfDayMillis(end.plus(DatePeriod(days = 1))) - 1
        return startMillis to endMillis
    }

    fun formatDayHeader(date: LocalDate): String {
        val today = today()
        return when {
            date == today -> "Today"
            date == today.minus(1, DateTimeUnit.DAY) -> "Yesterday"
            else -> PlatformDateFormat.mediumDate(startOfDayMillis(date))
        }
    }

    fun formatDateRange(start: LocalDate, end: LocalDate): String {
        if (start == end) return formatDayHeader(start)
        val startPattern = if (start.year == end.year) "MMM d" else "MMM d, yyyy"
        val startText = PlatformDateFormat.pattern(startOfDayMillis(start), startPattern)
        val endText = PlatformDateFormat.pattern(startOfDayMillis(end), "MMM d, yyyy")
        return "$startText – $endText"
    }
}
