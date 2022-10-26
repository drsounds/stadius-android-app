package se.stadius.app.ui.component

import android.graphics.ColorFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import se.stadius.app.themeViewModel

@Composable
fun FilledButton(
    modifier: Modifier = Modifier,
    label : String? = null,
    onClick : () -> Unit = {},
    disabled: Boolean = false,
    content: @Composable () -> Unit = {}
) {
    var opacity : Float = 1f
    if (disabled) {
        opacity = 0.5f
    }
    Button(
        modifier = modifier,
        shape = RoundedCornerShape(53.dp),
        border = BorderStroke(0.dp, MaterialTheme.colorScheme.onSurface),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface, contentColor = MaterialTheme.colorScheme.surface),
        onClick = {
            if (!disabled) {
                onClick()
            }
        }
    ) {
        if (label != null) {
            Text(label.uppercase(), color = MaterialTheme.colorScheme.surface)
        }
        content()
    }
}