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


internal class AutoPlayVideoWebViewClient : WebViewClient() {
    override fun onPageFinished(view: WebView, url: String) {
        super.onPageFinished(view, url)
        // mimic onClick() event on the center of the WebView
        val delta: Long = 100
        val downTime = SystemClock.uptimeMillis()
        val x = (view.left + view.width / 2).toFloat()
        val y = (view.top + view.height / 2).toFloat()
        val tapDownEvent =
            MotionEvent.obtain(downTime, downTime + delta, MotionEvent.ACTION_DOWN, x, y, 0)
        tapDownEvent.source = InputDevice.SOURCE_CLASS_POINTER
        val tapUpEvent =
            MotionEvent.obtain(downTime, downTime + delta + 2, MotionEvent.ACTION_UP, x, y, 0)
        tapUpEvent.source = InputDevice.SOURCE_CLASS_POINTER
        view.dispatchTouchEvent(tapDownEvent)
        view.dispatchTouchEvent(tapUpEvent)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeStoryletObjectView(
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean
) {
    val context = LocalContext.current
    AndroidView(factory = {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            if (isCurrent) {
                webViewClient = AutoPlayVideoWebViewClient(

                )
            } else {
                webViewClient = WebViewClient(

                )
            }
            settings.javaScriptEnabled = true
            loadUrl(storyletObject.url!! + "?autoPlay=true&jsplayerapi=1")

        }
    }, modifier = Modifier.fillMaxSize(1f))
}