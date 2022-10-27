package se.stadius.app.features.browse

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.Hub
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.canvas.CanvasObjectView
import se.stadius.app.utils.colorFromHTML

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun BrowseView(navController: NavController, hub: Hub) {
    var scrollState = rememberScrollState(0)
    val colorHex = hub.colorHex
    var colors = arrayOf(colorFromHTML(colorHex), colorFromHTML(colorHex))
    val colorScheme = hub.colorScheme
    if (colorScheme != null) {
        colors = arrayOf(colorScheme.primaryColor, colorScheme.secondaryColor)
    }
    Column {
        Row(horizontalArrangement = Arrangement.Start, modifier=Modifier.padding(13.dp)) {
            LabelText(
                text = hub.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(1f, 1f, 1f, .8f),
                modifier = Modifier.padding(vertical=20.dp)
            )
        }
        LabelText(text = hub.description, color = Color(1f, 1f, 1f, 0.5f))
        var i : Long = 0
        for (subObj in hub.hubs) {
            CanvasObjectView(
                navController = navController,
                canvasObject = subObj,
                fillSize = 0.5f,
                color= MaterialTheme.colorScheme.onSurface,
                delay = 10 * i
            )
            i += 1
        }
    }
}
