package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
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
import se.stadius.app.R

@ExperimentalCoilApi
@Composable
fun WebImage(
    url: String?,
    modifier: Modifier = Modifier,
    onVibrantPaletteReceived: (Palette?) -> Unit = {},
    scrollY: Float = 0f,
    paletteViewModel: PaletteViewModel = viewModel(),
    contentScale : ContentScale = ContentScale.Crop,
    iconPainter: Painter = painterResource(id = R.drawable.image),
    tint: Color = getForegroundColor()
) {
    val context = LocalContext.current

    if (url != null) {
        val imageRequest = ImageRequest.Builder(context)
            .data(url)
            .allowHardware(false)
            .build()
        val painter = rememberImagePainter(imageRequest)
       // if (painter.state is ImagePainter.State.Success || painter.state is ImagePainter.State.Loading) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = contentScale,
                modifier = modifier
                    .shadow(15.dp)
            )
       /* } else {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                modifier = modifier,
                tint = tint
            )
        }*/
        var color = getForegroundColor()
        /*if (paletteViewModel.palettes.value!!.containsKey(url)) {
            val colors = paletteViewModel.palettes.value!![url]
            onVibrantPaletteReceived(colors)
        } else {
            (painter.state as? ImagePainter.State.Success)?.let { successState ->
                val image = successState.result.drawable
                val bitmap = image.toBitmap(image.intrinsicWidth, image.intrinsicHeight)
                val colors = Palette.Builder(bitmap).generate()
                color = Color(colors.getDarkMutedColor(color.toArgb()))
                //ppState.backgroundColor.value = color.copy(alpha = 0.2f)
                paletteViewModel.put(url, colors)
                onVibrantPaletteReceived(colors)
            }
        }*/
    } else {
        Icon(
            painter = iconPainter,
            contentDescription = "",
            tint = tint,
            modifier = modifier
        )
    }
}