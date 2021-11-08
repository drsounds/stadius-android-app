package se.stadius.app.ui.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import se.stadius.app.ui.component.GenericView


import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import se.stadius.app.models.StoryletObject
import se.stadius.app.models.StoryletSegment
import android.view.InputDevice

import android.view.MotionEvent

import android.os.SystemClock
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import se.stadius.app.utils.colorFromHTML


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CanvasObjectView(
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean,
    onObjectFinished: () -> Unit
) {
     GenericView(color = colorFromHTML(storyletObject.color), image = null, height = 120f) {
         if (storyletObject.canvasObject != null) {
             val canvasObject = storyletObject.canvasObject
             Column(modifier=Modifier.fillMaxSize(1f), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                 for (subObj in canvasObject.objects) {
                     CanvasObjectView(navController = navController, canvasObject = canvasObject)
                 }
             }
         }
     }
}

class CanvasViewModel : ViewModel() {

}