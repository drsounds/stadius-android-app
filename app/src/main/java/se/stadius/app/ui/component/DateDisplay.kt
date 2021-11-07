package se.stadius.app.ui.component

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@Composable
fun DateDisplay(date : Date?) {
    var text = "Unknown date"
    if (date != null) {
        val locale = Locale("sv")
        val dateFormat = DateTimeFormatter.ofLocalizedDate( FormatStyle.FULL ).withLocale( locale );
        text = dateFormat.format(date!!.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()!!)
    } else {
        text ="Unknown date"
    }
    Text(text, color = Color(1f, 1f, 1f, 0.8f))
}