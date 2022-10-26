package se.stadius.app.utils

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.ExperimentalTime

fun substring(str: String, length: Int) : String {
    if (str.length <= length) {
        return str
    }
    return str.substring(0, length) + "..."
}

@ExperimentalTime
fun formatDuration(duration: Long) : String {
    val totalSeconds = duration / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds  % 3600) / 60
    val seconds = (totalSeconds) % 60
    val days = 0

    var output = seconds.toString().padStart(2, '0');
    if (true) {
        output = minutes.toString().padStart(2, '0') + ":" + output
        if (hours > 0) {
            output = hours.toString().padStart(2, '0') + ":" + output
        } else {
            output = "$hours:$output"
        }
    } else {
        output = "$minutes:$output"
    }
    return output
}

fun formatDate(date: Date?) : String {
    var text = ""
    if (date != null) {
        val locale = Locale("sv")
        val dateFormat = DateTimeFormatter.ofLocalizedDate( FormatStyle.FULL ).withLocale( locale );
        text = dateFormat.format(date!!.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()!!)
    } else {
        text ="Unknown date"
    }
    return text
}