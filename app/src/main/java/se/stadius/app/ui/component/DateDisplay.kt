package se.stadius.app.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import getForegroundColor
import se.stadius.app.utils.formatDate
import java.util.*

@Composable
fun DateDisplay(date : Date?, color : Color = getForegroundColor()) {
    val text = formatDate(date)
    LabelText(text = text, color = color)
}