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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.compose.ImagePainter
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import getForegroundColor
import kotlinx.coroutines.launch
import se.stadius.app.AppState
import se.stadius.app.utils.PaletteViewModel

@ExperimentalCoilApi
@Composable
fun WebImage(
    url: String?,
    modifier: Modifier = Modifier,
    onVibrantPaletteReceived: (Palette?) -> Unit = {},
    scrollY: Float = 0f,
    paletteViewModel: PaletteViewModel = viewModel(),
    contentScale : ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    var imageUrl = url
    if (url == null) {
        imageUrl = "https://picsum.photos/id/870/200/300?grayscale&blur=2"
    }
    val imageRequest = ImageRequest.Builder(context)
        .data(imageUrl)
        .allowHardware(false)
        .build()
    val painter = rememberImagePainter(imageRequest)

    Image(
        painter = painter,
        contentDescription = null,
        contentScale = contentScale,
        modifier = modifier
    )
    var color = getForegroundColor()
    if (paletteViewModel.palettes.value!!.containsKey(url)) {
        val colors = paletteViewModel.palettes.value!![url]
        onVibrantPaletteReceived(colors)
    } else {
        (painter.state as? ImagePainter.State.Success)?.let { successState ->
            val image = successState.result.drawable
            val bitmap = image.toBitmap(image.intrinsicWidth, image.intrinsicHeight)
            val colors = Palette.Builder(bitmap).generate()
            color = Color(colors.getDarkMutedColor(color.toArgb()))
            //ppState.backgroundColor.value = color.copy(alpha = 0.2f)
            onVibrantPaletteReceived(colors)
            paletteViewModel.put(imageUrl!!, colors)
        }
    }
}