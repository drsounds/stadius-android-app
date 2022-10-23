package se.stadius.app.ui.component

import android.graphics.ColorFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import se.stadius.app.themeViewModel

@Composable
fun SecondaryButton(
    modifier: Modifier = Modifier,
    label : String? = null,
    onClick : () -> Unit = {},
    disabled: Boolean = false,
    content: @Composable () -> Unit = {}
) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    var opacity : Float = 1f
    if (disabled) {
        opacity = 0.5f
    }
    OutlinedButton(
        modifier = modifier,
        border = BorderStroke(2.dp, brush = SolidColor(contentColorFor(MaterialTheme.colors.surface).copy(0.5f))),
        shape = RoundedCornerShape(53.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColorFor(backgroundColor = MaterialTheme.colors.surface)),
        onClick = {
            if (!disabled) {
                onClick()
            }
        }
    ) {
        if (label != null) {
            Text(
                label.uppercase(),
                color = contentColorFor(backgroundColor = MaterialTheme.colors.surface)
            )
        }
        content()
    }
}