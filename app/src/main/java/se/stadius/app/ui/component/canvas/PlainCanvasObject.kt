package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject

@ExperimentalAnimationApi
@Composable
fun PlainCanvasObjectView(navController: NavController, canvasObject: CanvasObject, delay: Long = 0) {


     // Code based on https://developer.andr oid.com/jetpack/compose/layouts/custom
    Column(modifier = Modifier.padding(13.dp)) {
        if (canvasObject.name != null) {
            Text(canvasObject.name!!)
        }
        if (canvasObject.description != null) {
            Text(canvasObject.description!!)
        }
        if (canvasObject.type == "carousel") {
            if (canvasObject.subType == "row") {
                Row {
                    canvasObject.objects.forEachIndexed { index, co ->
                        CanvasObjectView(
                            navController = navController,
                            canvasObject = co,
                            delay = delay + 10 * index
                        )
                    }
                }
            } else {
                Column {
                    canvasObject.objects.forEachIndexed { index, co ->
                        CanvasObjectView(
                            navController = navController,
                            canvasObject = co,
                            delay = delay + 10 * index
                        )
                    }
                }
            }
        }
    }
}