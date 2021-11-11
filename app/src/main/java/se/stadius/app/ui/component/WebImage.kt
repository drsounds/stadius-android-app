package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.compose.ImagePainter
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import se.stadius.app.AppState

@ExperimentalCoilApi
@Composable
fun WebImage(
    url: String,
    modifier: Modifier = Modifier.aspectRatio(1f / 1f),
    onVibrantPaletteReceived: (Palette?) -> Unit = {}
) {
    val context = LocalContext.current

    val imageRequest = ImageRequest.Builder(context)
        .data(url)
        .allowHardware(false)
        .build()
    val painter = rememberImagePainter(imageRequest)
    Image(
        painter = painter,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
    /*var color = Color.Gray
    (painter.state as? ImagePainter.State.Success)?.let {
        successState ->
        val image = successState.result.drawable
        val bitmap = image.toBitmap(image.intrinsicWidth, image.intrinsicHeight)
        val colors = Palette.Builder(bitmap).generate()
        if (colors != null) {
            color =
                Color(colors.getDarkMutedColor(color.toArgb()))
            //ppState.backgroundColor.value = color.copy(alpha = 0.2f)
            onVibrantPaletteReceived(colors)
        }
    }*/
}