package se.stadius.app.features.storylet

import android.annotation.SuppressLint
import android.content.res.Configuration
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
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import se.stadius.app.models.CanvasObject
import se.stadius.app.ui.views.GradientView
import se.stadius.app.utils.colorFromHTML


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HTML5CanvasObjectView(
    navController: NavController,
    canvasObject: CanvasObject,
    modifier : Modifier = Modifier,
) {
    val color = canvasObject.colorHex
    var colors = arrayOf(colorFromHTML(color), colorFromHTML(color))
    val colorScheme = canvasObject.colorScheme
    if (colorScheme != null) {
        colors = arrayOf(colorScheme.primaryColor, colorScheme.secondaryColor)
    }
    GradientView(
        colors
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
                if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                    when (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) {
                        Configuration.UI_MODE_NIGHT_YES -> {
                            WebSettingsCompat.setForceDark(this.settings, WebSettingsCompat.FORCE_DARK_ON)
                        }
                        Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_UNDEFINED -> {
                            WebSettingsCompat.setForceDark(this.settings, WebSettingsCompat.FORCE_DARK_OFF)
                        }
                        else -> {
                            //
                        }
                    }
                }
                setBackgroundColor(android.graphics.Color.TRANSPARENT);
                setLayerType(WebView.LAYER_TYPE_SOFTWARE, null);

                settings.javaScriptEnabled = true
                if (canvasObject.body != null) {
                    loadDataWithBaseURL("skyloft://${canvasObject.id}/index,html", canvasObject.body!!, "text/html", "UTF-8", "skyloft://${canvasObject.id}/index,html")
                } else if (canvasObject.url != null) {
                    loadUrl(canvasObject.url!!)
                }

            }
        }, modifier = modifier.fillMaxSize(1f).background(Color.Transparent ))
    }
}