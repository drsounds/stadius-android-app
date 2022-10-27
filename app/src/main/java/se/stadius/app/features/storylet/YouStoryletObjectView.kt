package se.stadius.app.features.storylet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import se.stadius.app.models.SegmentObject

import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import se.stadius.app.ui.component.HtmlText
import se.stadius.app.ui.component.LabelText


@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouStoryletObjectView(
    navController: NavController,
    segmentObject: SegmentObject,
    isCurrent: Boolean
) {
    val context = LocalContext.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize(1f)) {
        LabelText(text = "Now it is your time to become a part of the show")
        HtmlText(html = segmentObject.description)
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
        LabelText(text = "At the moment your record will only be stored locally on your device and can't be shared with anyone else.")


    }
}