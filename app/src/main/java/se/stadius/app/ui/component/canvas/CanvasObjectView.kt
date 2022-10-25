package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.features.storylet.HTML5CanvasObjectView
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.AnimatedComponent
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.canvas.DrawingCanvasObjectView
import se.stadius.app.ui.component.canvas.ImageCanvasObjectView
import se.stadius.app.utils.colorFromHTML

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun CanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    fillSize: Float = 0f,
    delay: Long = 0,
    color : Color,
    onVibrantPaletteReceived : (Palette?) -> Unit = {}
) {
    Column(
        modifier = Modifier.padding(17.dp)
    ) {

        AnimatedComponent(delay) {
            when (canvasObject.canvasObjectType) {
                "card" -> {
                    CardCanvasObjectView(navController, canvasObject, delay * 10)
                }
                "html5" -> {
                    HTML5CanvasObjectView(navController, canvasObject)
                }
                "blurb" -> {
                    BlurbCanvasObjectView(navController, canvasObject)
                }
                "carousel" -> {
                    CarouselCanvasObjectView(navController, canvasObject, color, delay = delay + 10)
                }
                "plain" -> {
                    PlainCanvasObjectView(
                        navController,
                        canvasObject,
                        color,
                        delay = delay + 10,
                        onVibrantPaletteReceived = { colors ->
                            onVibrantPaletteReceived(colors)
                        }
                    )
                }
                "block" -> {
                    BlockCanvasObjectView(navController, canvasObject, color, delay + 10)
                }
                "image" -> {
                    ImageCanvasObjectView(
                        navController,
                        canvasObject,
                        onVibrantPaletteReceived = { colors ->
                            onVibrantPaletteReceived(colors)
                        }
                    )
                }
                "button" -> {
                    ButtonCanvasObjectView(navController, canvasObject)
                }
                "drawing" -> {
                    DrawingCanvasObjectView(navController, canvasObject)
                }
                else -> {
                    LabelText(text = canvasObject.name + " " + canvasObject.type)

                }
            }
        }
    }
 }