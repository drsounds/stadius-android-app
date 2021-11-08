package se.stadius.app.ui.views

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject
import se.stadius.app.utils.colorFromHTML

@Composable
fun CanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    fillSize: Float = 0f
) {
    if (canvasObject.type != null) {
        if (canvasObject.type == "card") {
            CardCanvasObjectView(navController, canvasObject)
        } else if (canvasObject.type == "blurb") {
            BlurbCanvasObjectView(navController, canvasObject)
        } else if (canvasObject.type == "carousel") {
            CarouselCanvasObjectView(navController, canvasObject)
        } else if (canvasObject.type == "block") {
            BlockCanvasObjectView(navController, canvasObject)
        }
    }

 }