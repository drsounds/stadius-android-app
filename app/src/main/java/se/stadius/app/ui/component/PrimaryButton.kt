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
import androidx.compose.material.Colors
import androidx.compose.material.Text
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
fun PrimaryButton(
    modifier: Modifier = Modifier,
    label : String = "",
    onClick : () -> Unit = {},
    disabled: Boolean = false
) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    var opacity : Float = 1f
    if (disabled) {
        opacity = 0.5f
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.clip(RoundedCornerShape(20.dp)).alpha(opacity).background(colorScheme!!.foregroundColor).clickable {
            if (!disabled) {
                onClick()
            }
        }.padding(10.dp)
    ) {
        Text(label.uppercase(), color = colorScheme!!.backgroundColor)
    }
}