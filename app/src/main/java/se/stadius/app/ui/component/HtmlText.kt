package se.stadius.app.ui.component

import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

@Composable
fun HtmlText(
    html: String,
    modifier: Modifier = Modifier,
    color: String = "#ffffff",
    fontSize: Dp = 10.dp
) {
    AndroidView(
        modifier = modifier,
        factory = { context -> TextView(context) },
        update = {
            it.setTextColor(android.R.color.white)
            it.text = HtmlCompat.fromHtml(
            "<span style=\"color: " + color + "; font-size: " + fontSize.toString() + "dp\">" + html + "</span>",
            HtmlCompat.FROM_HTML_MODE_COMPACT
        ) }
    )
}