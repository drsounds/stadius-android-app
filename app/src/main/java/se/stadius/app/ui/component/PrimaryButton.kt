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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import se.stadius.app.themeViewModel
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.lightenColor

@Composable
fun PrimaryButton(
    modifier: Modifier = Modifier,
    label : String = "",
    onClick : () -> Unit = {}
) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.clip(RoundedCornerShape(20.dp)).shadow(22.dp).background(
            Brush.Companion.verticalGradient(
                listOf(
                    colorFromHTML("#ede5ba"),
                    colorFromHTML("#fadc84"),
                ),
                startY = -140f,
                endY = 111f
            )
        ).clickable {
            onClick()
        }.padding(10.dp)
    ) {
        Text(label, color = Color.Black)
    }
}