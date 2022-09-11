package se.stadius.app.ui.component.canvas

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.AnimatedComponent
import se.stadius.app.ui.views.BlockCanvasObjectView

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
    AnimatedComponent(delay) {
        if (canvasObject.type != null) {
            when (canvasObject.type) {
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
                    BlockCanvasObjectView(navController, canvasObject, color,delay + 10)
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
            }
        }
    }
 }