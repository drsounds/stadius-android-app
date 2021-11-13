package se.stadius.app.features.storylet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color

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
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouStoryletObjectView(
    navController: NavController,
    storyletObject: StoryletObject,
    isCurrent: Boolean
) {
    val context = LocalContext.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize(1f)) {
        Text("Now it is your time to become a part of the show")
        if (storyletObject.description != null) {
            Text(storyletObject.description!!)
        }
        IconButton(
            modifier = Modifier.then(Modifier.size(28.dp)),
            onClick = {

            }
        ) {
            Icon(
                Icons.Default.AddCircle,
                "Record",
                tint = Color.Red
            )
        }
        Text("At the moment your record will only be stored locally on your device and can't be shared with anyone else.")


    }
}