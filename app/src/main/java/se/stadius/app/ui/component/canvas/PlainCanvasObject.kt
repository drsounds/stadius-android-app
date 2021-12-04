package se.stadius.app.ui.views

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.component.WebImage

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun PlainCanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    color: Color,
    delay: Long = 0,
    onVibrantPaletteReceived: (Palette?) -> Unit = {}
) {

    var lightVibrant by remember {
        mutableStateOf(Color.White)
    }
    var darkMuted by remember {
        mutableStateOf(Color.Black)
    }
    var lightMuted by remember {
        mutableStateOf(Color.White)
    }
    var darkVibrant by remember {
        mutableStateOf(Color.Black)
    }

    var foregroundColor = darkVibrant
    var backgroundColor = lightMuted

    if (canvasObject.theme == "dark") {
        foregroundColor = lightMuted
        backgroundColor = darkVibrant
    }

     // Code based on https://developer.andr oid.com/jetpack/compose/layouts/custom
    Column(modifier = Modifier.padding(13.dp).background(SolidColor(backgroundColor))) {
        if (canvasObject.imageUrl != null) {
            WebImage(
                canvasObject.imageUrl!!,
                onVibrantPaletteReceived = { colors ->
                    onVibrantPaletteReceived(colors)
                }
            )
        }
        if (canvasObject.name != null) {
            Text(canvasObject.name!!, color=foregroundColor)
        }
        if (canvasObject.description != null) {
            Text(canvasObject.description!!, color=foregroundColor)
        }
        if (canvasObject.type == "carousel") {
            if (canvasObject.subType == "row") {
                Row {
                    canvasObject.objects.forEachIndexed { index, co ->
                        CanvasObjectView(
                            navController = navController,
                            canvasObject = co,
                            delay = delay + 10 * index,
                            color = color,
                            onVibrantPaletteReceived = { colors ->
                                onVibrantPaletteReceived(colors)
                            }
                        )
                    }
                }
            } else {
                Column {
                    canvasObject.objects.forEachIndexed { index, co ->
                        CanvasObjectView(
                            navController = navController,
                            canvasObject = co,
                            color = color,
                            delay = delay + 10 * index
                        )
                    }
                }
            }
        }
    }
}