package se.stadius.app.ui.component

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.formatDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@Composable
fun DateDisplay(date : Date?) {
    val text = formatDate(date)
    Text(text, color = Color(1f, 1f, 1f, 0.6f))
}