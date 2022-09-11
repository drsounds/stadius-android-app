package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.canvas.CarouselCanvasObjectView


@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun BlockCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    color: Color,
    delay: Long = 0
) {
    Column {
        if (canvasObject.name != null) {
            Text(canvasObject.name, fontWeight=FontWeight.Bold, fontSize = 28.sp, modifier=Modifier.padding(13.dp))
        }
        if (canvasObject.description != null) {
            Text(canvasObject.description!!, color= Color(1f, 1f, 1f, 0.5f), modifier=Modifier.padding(13.dp))
        }
        if (canvasObject.subType == "carousel") {
            CarouselCanvasObjectView(navController, canvasObject, color, delay)
        }
    }
}