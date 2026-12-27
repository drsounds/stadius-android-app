package se.stadius.app.utils

import android.content.Context
import se.stadius.app.R
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/**
 * A programme page's date: "Idag 02:00" / "Igår 14:30" / "Imorgon 20:00" near
 * today, otherwise "26 dec. 2028" in the device's language.
 */
fun formatProgrammeDate(context: Context, date: Date, now: Date = Date()): String {
    val zone = ZoneId.systemDefault()
    val locale = Locale.getDefault()
    val at = date.toInstant().atZone(zone)
    val today = now.toInstant().atZone(zone).toLocalDate()
    val time = at.format(DateTimeFormatter.ofPattern("HH:mm", locale))
    return when (at.toLocalDate()) {
        today -> context.getString(R.string.date_today_at, time)
        today.minusDays(1) -> context.getString(R.string.date_yesterday_at, time)
        today.plusDays(1) -> context.getString(R.string.date_tomorrow_at, time)
        else -> at.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    }
}

/** "58 min" or "1 h 5 min" for a duration in seconds; null when it's unknown (0). */
fun formatProgrammeDuration(context: Context, seconds: Long): String? {
    if (seconds <= 0) return null
    val minutes = ((seconds + 30) / 60).coerceAtLeast(1)
    return if (minutes < 60) {
        context.getString(R.string.duration_minutes, minutes.toInt())
    } else {
        context.getString(R.string.duration_hours_minutes, (minutes / 60).toInt(), (minutes % 60).toInt())
    }
}

/** The year of [date] in the device's time zone. */
fun yearOf(date: Date): Int = date.toInstant().atZone(ZoneId.systemDefault()).year

