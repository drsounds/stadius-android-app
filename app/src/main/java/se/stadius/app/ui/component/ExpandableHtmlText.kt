package se.stadius.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import getForegroundColor
import se.stadius.app.R

/**
 * A description clamped to [collapsedLines] lines with a small "Mer"/"Mindre"
 * pill under it, right-aligned, like a streaming app's programme page. The pill
 * only shows when the text is actually longer than the clamp.
 */
@Composable
fun ExpandableHtmlText(
    html: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    collapsedLines: Int = 2
) {
    if (html.isBlank()) return
    var expanded by remember(html) { mutableStateOf(false) }
    var overflows by remember(html) { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        HtmlText(
            html = html,
            color = color,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedLines,
            onOverflowChanged = { if (!expanded) overflows = it },
            modifier = Modifier.fillMaxWidth()
        )
        if (overflows) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(50),
                    color = getForegroundColor().copy(alpha = 0.1f),
                    contentColor = getForegroundColor()
                ) {
                    Row(
                        modifier = Modifier.padding(PaddingValues(horizontal = 12.dp)).height(32.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(if (expanded) R.drawable.ic_arrow_up else R.drawable.ic_arrow_down),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(if (expanded) R.string.description_less else R.string.description_more).uppercase(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}
