package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.CanvasObject

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun CardCanvasObjectView(navController: NavController, canvasObject: CanvasObject, delay : Long = 0) {

    var colors = arrayOf(contentColorFor(MaterialTheme.colors.surface), Color.Transparent)
    if (canvasObject.colorScheme != null) {
        val colorScheme = canvasObject.colorScheme!!
        val startColor = colorScheme.primaryColor
        val endColor = colorScheme.secondaryColor

        colors = arrayOf(startColor, endColor)

    }
    GradientView(colors=colors, start = Offset(0f, 0f), end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)) {
        Column(modifier = Modifier.padding(13.dp)) {
            // Code based on https://developer.andr oid.com/jetpack/compose/layouts/custom

                Text(canvasObject.name, fontSize = 26.sp, modifier = Modifier.padding(13.dp))

            if (canvasObject.description != null) {
                Text(canvasObject.description!!, modifier = Modifier.padding(13.dp))
            }
            if (canvasObject.type == "carousel") {
                Row {
                    canvasObject.objects.forEachIndexed { index, co ->
                        CanvasObjectView(
                            navController = navController,
                            canvasObject = co,
                            delay = delay + index * 10,
                            color = contentColorFor(MaterialTheme.colors.surface)
                        )
                    }
                }
            }
        }
    }
}