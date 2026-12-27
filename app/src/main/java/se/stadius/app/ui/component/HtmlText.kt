package se.stadius.app.ui.component

import android.annotation.SuppressLint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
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
    fontSize: Dp = 10.dp,
    // Clamp to this many lines, ending in "…" (Int.MAX_VALUE = no clamp).
    maxLines: Int = Int.MAX_VALUE,
    // Told after layout whether the clamp cut the text short.
    onOverflowChanged: ((Boolean) -> Unit)? = null
) {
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
            it.maxLines = maxLines
            it.ellipsize = if (maxLines == Int.MAX_VALUE) null else TextUtils.TruncateAt.END
            if (onOverflowChanged != null) {
                val view = it
                view.post {
                    val layout = view.layout ?: return@post
                    val last = layout.lineCount - 1
                    onOverflowChanged(last >= 0 && layout.getEllipsisCount(last) > 0)
                }
            }
        },
    )
}