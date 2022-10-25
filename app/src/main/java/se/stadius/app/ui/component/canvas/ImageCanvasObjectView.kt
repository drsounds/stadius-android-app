package se.stadius.app.ui.component.canvas

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.WebImage

@ExperimentalCoilApi
@Composable
fun ImageCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    onVibrantPaletteReceived : (Palette?) -> Unit = {}
) {
    if (canvasObject.imageUrl != null) {
        WebImage(
            url = canvasObject.imageUrl!!,
            onVibrantPaletteReceived = { colors ->
                onVibrantPaletteReceived(colors)
            }
        )
    } else {
        LabelText(text = "Image URL missing")
    }
}