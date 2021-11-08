package se.stadius.app.ui.component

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
import androidx.navigation.NavController


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HTML5StoryletObjectView(
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean,
    onObjectFinished: () -> Unit
) {
    val context = LocalContext.current
    AndroidView(factory = {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            webViewClient = WebViewClient(

            )
            settings.javaScriptEnabled = true
            if (storyletObject.url != null) {
                loadUrl(storyletObject.url!!)
            }

        }
    }, modifier = Modifier.fillMaxSize(1f))
}