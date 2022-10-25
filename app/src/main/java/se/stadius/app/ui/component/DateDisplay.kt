package se.stadius.app.ui.component

import androidx.compose.material.MaterialTheme
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import se.stadius.app.utils.formatDate
import java.util.*

@Composable
fun DateDisplay(date : Date?, color : Color = contentColorFor(backgroundColor = MaterialTheme.colors.surface)) {
    val text = formatDate(date)
    LabelText(text = text, color = color)
}