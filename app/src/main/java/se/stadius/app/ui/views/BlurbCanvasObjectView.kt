package se.stadius.app.ui.views

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import se.stadius.app.models.CanvasObject
import se.stadius.app.utils.colorFromHTML

@Composable
fun BlurbCanvasObjectView(navController: NavController, canvasObject: CanvasObject) {
    var colorScheme = canvasObject.colorScheme
    var imageUrl = canvasObject.imageUrl
    var color = "#88888"
    if (canvasObject.color != null) {
        color = color
    }
    Box {
        Box(
            modifier= Modifier.fillMaxSize(1f)
        ) {
            Box(
                modifier = Modifier
                    .height(850.dp)
                    .graphicsLayer { alpha = 0.99F }
                    .drawWithContent {
                        if (colorScheme != null) {
                            val startColor = colorScheme.primaryColor
                            val endColor = colorScheme.secondaryColor
                            val colors = listOf(startColor, endColor)
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(colors)
                            )
                        } else {

                            val colors = listOf(Color.Black, Color.Transparent)
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(colors),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            ) {
                if (imageUrl != null) {
                    Image(
                        painter = rememberImagePainter(canvasObject.imageUrl),
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth(1f).aspectRatio(1f/1f).shadow(5.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(1f)
                            .background(
                                colorFromHTML(color)
                            )
                    ) {

                    }
                }
            }
            // Code based on https://developer.android.com/jetpack/compose/layouts/custom
            Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.Bottom) {
                if (canvasObject.name != null) {
                    Text(canvasObject.name!!, fontSize=20.sp)
                }
                if (canvasObject.description != null) {
                    Text(canvasObject.description!!, color = Color(1f, 1f, 1f, 0.5f))
                }
            }
        }
    }
}