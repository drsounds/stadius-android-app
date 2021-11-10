package se.stadius.app.ui.component.canvas

import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import se.stadius.app.ui.component.GenericView


import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import se.stadius.app.models.StoryletObject
import se.stadius.app.models.StoryletSegment
import android.view.InputDevice

import android.view.MotionEvent

import android.os.SystemClock
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.ui.views.CanvasObjectView
import se.stadius.app.ui.views.GradientView
import se.stadius.app.utils.colorFromHTML


@ExperimentalAnimationApi
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CanvasStoryletObjectView(
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean,
    onObjectFinished: () -> Unit
) {
    val color = storyletObject.color
    var colors = arrayOf(colorFromHTML(color), colorFromHTML(color))
    val colorScheme = storyletObject.colorScheme
    if (colorScheme != null) {
        colors = arrayOf(colorScheme.primaryColor, colorScheme.secondaryColor)
    }
     GradientView(
        colors
     ) {
         Column(
             modifier=Modifier.fillMaxSize(1f),
             verticalArrangement = Arrangement.Center,
             horizontalAlignment = Alignment.CenterHorizontally
         ) {
             if (storyletObject.canvasObject != null) {
                 val canvasObject = storyletObject.canvasObject
                 if (canvasObject.name != null) {
                     Text(canvasObject.name!!, fontSize = 28.sp, modifier = Modifier.padding(26.dp))
                 }
                 if (canvasObject.description != null) {
                     Text(canvasObject.description!!, modifier = Modifier.padding(26.dp))
                 }
                 for (subObj in canvasObject.objects) {
                     Box(
                         modifier=Modifier.padding(26.dp)
                     ) {
                         CanvasObjectView(
                             navController = navController,
                             canvasObject = subObj,
                             fillSize = 0.5f,
                             0
                         )
                     }
                 }
             }
         }
     }
}

class CanvasViewModel : ViewModel() {

}