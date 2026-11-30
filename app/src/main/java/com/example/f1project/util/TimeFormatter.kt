package com.example.f1project.util

import com.example.f1project.R
import android.content.Context
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object TimeFormatter {

    private val PL = Locale.forLanguageTag("pl-PL")

    private val SESSION_FORMATTER    = DateTimeFormatter.ofPattern("EEE, d MMM, HH:mm", PL)
    private val DATE_LONG_FORMATTER  = DateTimeFormatter.ofPattern("d MMMM yyyy", PL)
    private val DATE_SHORT_FORMATTER = DateTimeFormatter.ofPattern("d MMM", PL)
    private val TIME_FORMATTER       = DateTimeFormatter.ofPattern("HH:mm", PL)

    fun formatSessionDateTime(date: String?, time: String?): String {
        if (date == null) return "—"
        if (time == null) return formatDateOnly(date)
        return try {
            ZonedDateTime.parse("${date}T${time}")
                .withZoneSameInstant(ZoneId.systemDefault())
                .format(SESSION_FORMATTER)
        } catch (_: DateTimeParseException) { "$date $time (UTC)" }
        
    }

    fun formatDateOnly(value: String): String = try {
        java.time.LocalDate.parse(value).format(DATE_LONG_FORMATTER)
    } catch (_: DateTimeParseException) {
        value
    }

    fun formatDateLong(dt: ZonedDateTime?): String {
        if (dt == null) return "—"
        return dt.withZoneSameInstant(ZoneId.systemDefault())
            .format(DATE_LONG_FORMATTER)
    }

    fun formatDateShort(dt: ZonedDateTime?): String {
        if (dt == null) return "—"
        return dt.withZoneSameInstant(ZoneId.systemDefault())
            .format(DATE_SHORT_FORMATTER)
    }

    fun formatTime(dt: ZonedDateTime?): String {
        if (dt == null) return "—"
        return dt.withZoneSameInstant(ZoneId.systemDefault())
            .format(TIME_FORMATTER)
    }

    fun formatCountdown(context: Context, duration: Duration): String {
        if (duration.isNegative || duration.isZero) return context.getString(R.string.now)
        val days    = duration.toDays()
        val hours   = duration.toHours() % 24
        val minutes = duration.toMinutes() % 60
        return when {
            days  > 0 -> context.getString(R.string.in_days, days, hours)
            hours > 0 -> context.getString(R.string.in_hours, hours, minutes)
            minutes > 0 -> context.getString(R.string.in_minutes, minutes)
            else -> context.getString(R.string.in_seconds, duration.seconds.coerceAtLeast(1))
        }
    }

    fun formatSessionDateTime(time: ZonedDateTime): String =
        time.withZoneSameInstant(ZoneId.systemDefault()).format(SESSION_FORMATTER)
}
