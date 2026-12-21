package se.stadius.app.ui.component

import android.annotation.SuppressLint
import android.text.method.LinkMovementMethod
import android.util.Log
import android.widget.TextView
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.core.text.HtmlCompat
import getForegroundColor
import se.stadius.app.ui.theme.LocalAppFont
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.colorToHTML

@SuppressLint("ResourceAsColor")
@Composable
fun HtmlText(
    modifier: Modifier = Modifier,
    html: String,
    color: Color? = null,
    fontSize: Dp = 10.dp
) {
    Log.v("html", html)
    val appFont = LocalAppFont.current
    var foregroundColor = getForegroundColor()
    var textColor = foregroundColor
    if (color != null) {
        textColor = color
    }
    AndroidView(
        modifier = modifier,
        factory = { context -> TextView(context) },
        update = {
            it.typeface = ResourcesCompat.getFont(it.context, appFont.regular)
            it.setTextColor(textColor.toArgb())
            it.text = HtmlCompat.fromHtml(
                "<p style=\"color: white; font-size: " + fontSize.toString() + "dp\">" + html + "</p>",
                HtmlCompat.FROM_HTML_MODE_LEGACY
            )
            it.movementMethod = LinkMovementMethod.getInstance()
            it.setLinkTextColor(foregroundColor.toArgb())
        },
    )
}