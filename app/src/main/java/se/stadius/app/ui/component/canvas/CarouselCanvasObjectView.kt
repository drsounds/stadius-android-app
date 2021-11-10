package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject

@ExperimentalAnimationApi
@Composable
fun CarouselCanvasObjectView(
    navController: NavController, canvasObject : CanvasObject,
    delay: Long = 0
) {
    var horizontalScrollState = rememberScrollState()
    Box(
        modifier=Modifier.horizontalScroll(horizontalScrollState)
    ) {
        Row {
            for (obj in canvasObject.objects) {
                Box(modifier = Modifier.padding(13.dp)) {
                    CanvasObjectView(navController, canvasObject = obj, delay = delay + 10)
                }
            }
        }
    }
}