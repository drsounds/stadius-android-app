package se.stadius.app.ui.views

import android.content.Context
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Storylet
import se.stadius.app.service.BrowseService
import se.stadius.app.service.StoryletService
import se.stadius.app.ui.component.GenericView
import se.stadius.app.utils.colorFromHTML

@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun BrowseView(navController: NavController, canvasObject: CanvasObject) {
    var scrollState = rememberScrollState(0)
    val color = canvasObject.color
    var colors = arrayOf(colorFromHTML(color), colorFromHTML(color))
    val colorScheme = canvasObject.colorScheme
    if (colorScheme != null) {
        colors = arrayOf(colorScheme.primaryColor, colorScheme.secondaryColor)
    }
    GenericView(
        color = colors[0],
        imageUrl = null,
        height = 50f,
        colorScheme = null,
        onVibrantColorPaletteGenerated = {},
        backgroundImageBlur = 0.dp
    ) {
        if (canvasObject != null) {
            val canvasObject = canvasObject
            if (canvasObject.name != null) {
                Row(horizontalArrangement = Arrangement.Start, modifier=Modifier.padding(13.dp)) {
                    Text(
                        canvasObject.name!!,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color= Color(1f, 1f, 1f, .8f),
                        modifier = Modifier.padding(vertical=20.dp)
                    )
                }
            }
            if (canvasObject.description != null) {
                Text(canvasObject.description!!, color= Color(1f, 1f, 1f, 0.5f))
            }
            var i : Long = 0
            for (subObj in canvasObject.objects) {
                CanvasObjectView(
                    navController = navController,
                    canvasObject = subObj,
                    fillSize = 0.5f,
                    color=Color.White,
                    delay = 10 * i
                )
                i += 1
            }
        }
    }
}
