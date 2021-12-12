package se.stadius.app.utils

import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.ExperimentalTime

@ExperimentalTime
fun formatDuration(duration: Long) : String {
    val totalSeconds = duration / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds  % 3600) / 60
    val seconds = (totalSeconds) % 60
    val days = 0

    var output = seconds.toString().padStart(2, '0');
    if (hours > 0) {
        output = minutes.toString().padStart(2, '0') + ":" + output
        if (days > 0) {
            output = hours.toString().padStart(2, '0') + ":" + output
        } else {
            output = "$hours:$output"
        }
    } else {
        output = "$minutes:$output"
    }
    return output
}