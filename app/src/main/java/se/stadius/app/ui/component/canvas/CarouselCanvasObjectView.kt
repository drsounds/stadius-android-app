package se.stadius.app.ui.component.canvas

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.LabelText

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun CarouselCanvasObjectView(
    navController: NavController, canvasObject : CanvasObject,
    color : Color,
    delay: Long = 0,
) {
    var horizontalScrollState = rememberScrollState()
    Column {
        LabelText(
            text = canvasObject.name,
            fontSize = 6.em
        )
        LabelText(
            text = canvasObject.description,
            modifier = Modifier.alpha(0.8f)
        )

        Box(
            modifier = Modifier.horizontalScroll(horizontalScrollState)
        ) {
            Row {
                for (obj in canvasObject.objects) {
                    Box(modifier = Modifier.padding(0.dp)) {
                        CanvasObjectView(
                            navController,
                            canvasObject = obj,
                            delay = delay + 10,
                            color = color
                        )
                    }
                }
            }
        }
    }
}