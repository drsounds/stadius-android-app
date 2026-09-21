package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.compose.ImagePainter
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
    if (paletteViewModel.palettes.value!!.containsKey(url)) {
        val colors = paletteViewModel.palettes.value!![url]
        onVibrantPaletteReceived(colors)
    } else {
        val successState = painter.state as? ImagePainter.State.Success
        // Palette.generate() is a synchronous, per-pixel scan of the whole
        // bitmap - running it directly in the composable body blocked the
        // main thread on every single thumbnail. A screen with many
        // thumbnails (e.g. search results) chained enough of these back to
        // back to blow past Android's 5s input-dispatch timeout and trigger
        // an ANR ("Input dispatching timed out"), which looks like a crash
        // to the user. Do the decode + Palette generation off the main
        // thread instead, once per successfully-loaded image.
        LaunchedEffect(successState, imageUrl) {
            if (successState != null && imageUrl != null) {
                val colors = withContext(Dispatchers.Default) {
                    try {
                        val image = successState.result.drawable
                        if (image.intrinsicWidth <= 0 || image.intrinsicHeight <= 0) {
                            null
                        } else {
                            val bitmap = image.toBitmap(image.intrinsicWidth, image.intrinsicHeight)
                            Palette.Builder(bitmap).generate()
                        }
                    } catch (e: Exception) {
                        // Palette generation is a visual nicety, not worth
                        // taking down the screen over.
                        null
                    }
                }
                if (colors != null) {
                    onVibrantPaletteReceived(colors)
                    paletteViewModel.put(imageUrl, colors)
                }
            }
        }
    }
}