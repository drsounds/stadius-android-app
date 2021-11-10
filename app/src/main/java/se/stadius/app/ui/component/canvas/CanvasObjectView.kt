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
import se.stadius.app.ui.component.canvas.DrawingCanvasObjectView
import se.stadius.app.ui.component.canvas.ImageCanvasObjectView
import se.stadius.app.utils.colorFromHTML

@Composable
fun CanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    fillSize: Float = 0f
) {
    if (canvasObject.type != null) {
        when (canvasObject.type) {
            "card" -> {
                CardCanvasObjectView(navController, canvasObject)
            }
            "blurb" -> {
                BlurbCanvasObjectView(navController, canvasObject)
            }
            "carousel" -> {
                CarouselCanvasObjectView(navController, canvasObject)
            }
            "block" -> {
                BlockCanvasObjectView(navController, canvasObject)
            }
            "image" -> {
                ImageCanvasObjectView(navController, canvasObject)
            }
            "button" -> {
                ButtonCanvasObjectView(navController, canvasObject)
            }
            "drawing" -> {
                DrawingCanvasObjectView(navController, canvasObject)
            }
        }
    }

 }