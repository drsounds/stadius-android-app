package se.stadius.app.ui.component.canvas

import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.Role.Companion.Button
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject

@Composable
fun ButtonCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject
) {
    Button(onClick = {}) {
        if (canvasObject.name != null) {
            Text(canvasObject.name)
        }
    }
}