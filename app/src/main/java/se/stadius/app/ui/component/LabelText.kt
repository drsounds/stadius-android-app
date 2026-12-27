package se.stadius.app.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import getForegroundColor

@Composable
fun LabelText(
    modifier: Modifier = Modifier,
    text: String,
    color: Color = getForegroundColor(),
    fontSize: TextUnit = MaterialTheme.typography.bodyMedium.fontSize,
    fontWeight: FontWeight? = MaterialTheme.typography.bodyMedium.fontWeight,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    // The theme's line height is bodyMedium's: with a bigger fontSize the lines
    // would overlap when the text wraps, so let it grow with the font.
    val baseSize = MaterialTheme.typography.bodyMedium.fontSize
    val lineHeight = if (fontSize.isSp && baseSize.isSp && fontSize.value > baseSize.value) fontSize * 1.2f else TextUnit.Unspecified
    Text(
        modifier = modifier,
        lineHeight = lineHeight,
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = overflow
    )
}