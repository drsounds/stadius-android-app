package se.stadius.app.ui.views

import androidx.compose.material.Button
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.LabelText

@Composable
fun ButtonCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject
) {
    Button(onClick = {}) {
        LabelText(text = canvasObject.name)
    }
}