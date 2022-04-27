package se.stadius.app.features.storylet
import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import android.annotation.SuppressLint
import androidx.compose.ui.Modifier
import se.stadius.app.models.StoryletObject
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme.colors
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.BlendMode.Companion.Color
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.ui.component.WebImage
import se.stadius.app.ui.views.CanvasObjectView
import se.stadius.app.ui.views.GradientView
import se.stadius.app.utils.colorFromHTML


@ExperimentalCoilApi
@ExperimentalAnimationApi
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CanvasStoryletObjectView(
    modifier: Modifier = Modifier,
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean,
    onObjectFinished: () -> Unit,
) {
    val color = storyletObject.color
    /*val colors by remember {
        mutableListOf(colorFromHTML(color), colorFromHTML(color))
    }*/
    var lightVibrant by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.White)
    }
    var darkMuted by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.Black)
    }
    var lightMuted by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.White)
    }
    var darkVibrant by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.Black)
    }

    var foregroundColor = darkVibrant
    var backgroundColor = lightMuted

    if (storyletObject.theme == "dark") {
        foregroundColor = lightMuted
        backgroundColor = darkVibrant
    }


     GradientView(
        arrayOf(
            backgroundColor,
            androidx.compose.ui.graphics.Color.Transparent
        )
     ) {
         Column(
             modifier=modifier.fillMaxSize(1f),
             verticalArrangement = Arrangement.Center,
             horizontalAlignment = Alignment.CenterHorizontally
         ) {
             if (storyletObject.canvasObject != null) {
                 val canvasObject = storyletObject.canvasObject
                 if (storyletObject.imageUrl != null) {
                     WebImage(
                         storyletObject.imageUrl!!,
                         onVibrantPaletteReceived = { colors ->
                             if (colors != null) {
                                 darkMuted = Color(colors.getDarkMutedColor(darkMuted.toArgb()))
                                 lightVibrant = Color(colors.getLightVibrantColor(lightVibrant.toArgb()))
                                 lightMuted = Color(colors.getLightMutedColor(darkMuted.toArgb()))
                                 darkVibrant = Color(colors.getDarkVibrantColor(lightVibrant.toArgb()))
                             }
                         }
                     )
                 }
                    Text(canvasObject!!.name,  color=foregroundColor, fontSize = 28.sp, modifier = Modifier.padding(26.dp))
                    if (canvasObject.description != null) {
                        Text(
                            canvasObject.description!!,
                            color = foregroundColor,
                            modifier = Modifier.padding(26.dp)
                        )
                    }
                 for (subObj in canvasObject.objects) {
                     Box(
                         modifier=Modifier.padding(26.dp)
                     ) {
                         CanvasObjectView(
                             navController = navController,
                             canvasObject = subObj,
                             fillSize = 0.5f,
                             0,
                             lightVibrant,
                             onVibrantPaletteReceived = { colors ->
                                 if (colors != null) {
                                     darkMuted = Color(colors.getDarkMutedColor(darkMuted.toArgb()))
                                     lightVibrant = Color(colors.getLightVibrantColor(lightVibrant.toArgb()))
                                 }
                             }
                         )
                     }
                 }
             }
         }
     }
}

class CanvasViewModel : ViewModel() {

}