package se.stadius.app.ui.component

import android.graphics.ColorFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import getForegroundColor
import se.stadius.app.themeViewModel

@Composable
fun FilledButton(
    modifier: Modifier = Modifier,
    label : String? = null,
    onClick : () -> Unit = {},
    disabled: Boolean = false,
    containerColor: Color = getForegroundColor(),
    contentColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit = {}
) {
    var opacity : Float = 1f
    if (disabled) {
        opacity = 0.5f
    }
    Button(
        modifier = modifier,
        shape = RoundedCornerShape(53.dp),
        border = BorderStroke(0.dp, containerColor),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        onClick = {
            if (!disabled) {
                onClick()
            }
        }
    ) {
        if (label != null) {
            Text(label.uppercase(), color = contentColor)
        }
        content()
    }
}