package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberImagePainter

@Composable
fun WebImage(url: String, modifier : Modifier = Modifier.aspectRatio(1f/1f)) {
    Image(
        painter = rememberImagePainter(url),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}