package se.stadius.app.ui.component.canvas

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.WebImage

@Composable
fun ImageCanvasObjectView(navController: NavController, canvasObject: CanvasObject) {
    if (canvasObject.imageUrl != null) {
        WebImage(url = canvasObject.imageUrl!!)
    } else {
        Text("Image URL missing")
    }
}