package se.stadius.app.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import getBackgroundColor
import getForegroundColor
import se.stadius.app.themeViewModel

@Composable
fun DefaultButton(
    modifier: Modifier = Modifier,
    label : String = "",
    onClick : () -> Unit = {}
) {
    val colorScheme by themeViewModel.colorScheme.observeAsState()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .background(SolidColor(getBackgroundColor()))
            .clickable {
                onClick()
            }
            .border(
                BorderStroke(2.dp, getForegroundColor().copy(0.5f))
            )
            .clip(RoundedCornerShape(20.dp))
    ) {
        Text(label, color = getForegroundColor())
    }
}