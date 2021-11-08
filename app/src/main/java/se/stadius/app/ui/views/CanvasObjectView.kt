package se.stadius.app.ui.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject
import se.stadius.app.utils.colorFromHTML

@Composable
fun CanvasObjectView(navController: NavController, canvasObject: CanvasObject) {

    Box(
        modifier=Modifier.shadow(12.dp)
    ) {
        Box(
            modifier= Modifier.fillMaxSize(1f)
        ) {
            Box(
                modifier = Modifier
                    .height(850.dp)
                    .graphicsLayer { alpha = 0.99F }
                    .drawWithContent {
                        val colors = listOf(Color.Black, Color.Transparent)
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(colors),
                            blendMode = BlendMode.DstIn
                        )
                    }
            ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize(1f)
                            .background(
                                colorFromHTML(canvasObject.color)
                            )
                    ) {

                }
            }
            // Code based on https://developer.android.com/jetpack/compose/layouts/custom
            Column(modifier = Modifier.fillMaxHeight()) {
                if (canvasObject.name != null) {
                    Text(canvasObject.name!!)
                }
                if (canvasObject.name != null) {
                    Text(canvasObject.description!!)
                }
                if (canvasObject.type == "carousel") {
                    Row {
                        canvasObject.objects.forEachIndexed { index, canvasObject -> 
                            CanvasObjectView(navController = navController, canvasObject = canvasObject)
                        }
                    }
                }
            }
        }
    }
}