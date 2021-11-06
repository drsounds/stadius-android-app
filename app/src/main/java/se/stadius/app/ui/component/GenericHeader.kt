package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberImagePainter

@Composable
fun GenericHeader(name: String?, imageUrl: String?) {
    if (imageUrl != null) {
        Image(
            painter = rememberImagePainter(imageUrl),
            contentDescription = null,
            modifier = Modifier.aspectRatio(16f/9f)
        )
    } else {
        Spacer(modifier = Modifier.height(20.dp))
    }
    if (name != null) {
        Text(name, modifier=Modifier.padding(13.dp))
    }
}
