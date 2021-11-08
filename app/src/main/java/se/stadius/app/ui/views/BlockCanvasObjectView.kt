package se.stadius.app.ui.views

import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject


@Composable
fun BlockCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject
) {
    Column {
        if (canvasObject.name != null) {
            Text(canvasObject.name!!, fontWeight=FontWeight.Bold, fontSize = 28.sp)
        }
        if (canvasObject.description != null) {
            Text(canvasObject.description!!, color= Color(1f, 1f, 1f, 0.5f))
        }
        if (canvasObject.subType == "carousel") {
            CarouselCanvasObjectView(navController, canvasObject)
        }
    }
}