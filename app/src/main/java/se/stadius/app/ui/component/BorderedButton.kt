package se.stadius.app.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import getAccentColor
import getForegroundColor
import se.stadius.app.themeViewModel

@Composable
fun BorderedButton(
    modifier: Modifier = Modifier,
    label : String? = null,
    onClick : () -> Unit = {},
    disabled: Boolean = false,
    isActive: Boolean = false,
    content: @Composable () -> Unit = {}
) {
    var opacity : Float = 1f
    if (disabled) {
        opacity = 0.5f
    }
    var borderStrokeColor = getForegroundColor().copy(0.5f)
    if (isActive) {
        borderStrokeColor = getForegroundColor()
    }
    OutlinedButton(
        modifier = modifier,
        border = BorderStroke(2.dp, brush = SolidColor(borderStrokeColor)),
        shape = RoundedCornerShape(53.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = getForegroundColor()),
        onClick = {
            if (!disabled) {
                onClick()
            }
        }
    ) {
        if (label != null) {
            LabelText(
                text = label,//.uppercase(),
                color = getForegroundColor()
            )
        }
        content()
    }
}