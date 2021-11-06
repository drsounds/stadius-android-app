package se.stadius.app.ui.component

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import se.stadius.app.models.StoryletObject
import se.stadius.app.models.StoryletSegment

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeStoryletObjectView(storyletObject: StoryletObject) {
    val context = LocalContext.current
    AndroidView(factory = {
        WebView(context).apply {
            webViewClient = WebViewClient()
            loadUrl(storyletObject.url!! + "?autoPlay=true&jsplayerapi=1")
        }
    }, modifier = Modifier.fillMaxSize(1f))
}