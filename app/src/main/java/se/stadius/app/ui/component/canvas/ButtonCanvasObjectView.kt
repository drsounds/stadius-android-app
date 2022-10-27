package se.stadius.app.ui.component.canvas

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.LabelText

@Composable
fun ButtonCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject
) {
    BorderedButton(onClick = {}) {
        LabelText(text = canvasObject.name)
    }
}