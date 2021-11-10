package se.stadius.app.ui.views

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
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject
import se.stadius.app.utils.colorFromHTML


@ExperimentalAnimationApi
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CanvasView(
    navController: NavController,
    canvasObject: CanvasObject
) {
    var scrollState = rememberScrollState(0)
    val color = canvasObject.color
    var colors = arrayOf(colorFromHTML(color), colorFromHTML(color))
    val colorScheme = canvasObject.colorScheme
    if (colorScheme != null) {
        colors = arrayOf(colorScheme.primaryColor, colorScheme.secondaryColor)
    }
    GradientView(
        colors
    ) {
        Column(
            modifier= Modifier
                .fillMaxSize(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (canvasObject != null) {
                val canvasObject = canvasObject
                if (canvasObject.name != null) {
                    Row(horizontalArrangement = Arrangement.Start, modifier=Modifier.padding(13.dp)) {
                        Text(
                            canvasObject.name!!,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color=Color(1f, 1f, 1f, .8f),
                            modifier = Modifier.padding(26.dp)
                        )
                    }
                }
                if (canvasObject.description != null) {
                    Text(canvasObject.description!!, color=Color(1f, 1f, 1f, 0.5f))
                }
                var i : Long = 0
                for (subObj in canvasObject.objects) {
                    CanvasObjectView(
                        navController = navController,
                        canvasObject = subObj,
                        fillSize = 0.5f,
                        delay = 10 * i
                    )
                    i += 1
                }
            }
        }
    }
}