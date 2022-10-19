package se.stadius.app.ui.component
import android.graphics.LinearGradient
import android.media.Image
import android.widget.ScrollView
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.compose.ImagePainter
import coil.compose.rememberImagePainter
import kotlinx.coroutines.launch
import me.onebone.toolbar.CollapsingToolbarScaffold
import me.onebone.toolbar.ScrollStrategy
import me.onebone.toolbar.rememberCollapsingToolbarScaffoldState
import se.stadius.app.AppState
import se.stadius.app.models.ColorScheme
import se.stadius.app.utils.PaletteViewModel


@ExperimentalCoilApi
@Composable
fun GenericView(
    color: Color,
    imageUrl: String?,
    height: Float = 50f,
    colorScheme: ColorScheme?,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit = {},
    paletteViewModel: PaletteViewModel = viewModel(),
    backgroundImageBlur: Dp = 0.dp,
    scrollY: Float = 0f,
    content: @Composable () -> Unit,
) {
    val firstColor = Color(color.red, color.green, color.blue, 0.1f)
    var endColor by remember {mutableStateOf(firstColor)}
    if (colorScheme != null && colorScheme.secondaryColor != null){
        endColor = colorScheme.secondaryColor
    }
    var size by remember { mutableStateOf(Size.Zero)}
    var scrollState = rememberScrollState()
    var offset by remember { mutableStateOf(0f) }
    val colors by paletteViewModel.colors.observeAsState()
    if (colors!!.containsKey(imageUrl)) {
        endColor = colors!![imageUrl]!!
    }
    val state = rememberCollapsingToolbarScaffoldState()

    var enabled by remember { mutableStateOf(true) }

    Box(
        modifier= Modifier
            .verticalScroll(scrollState, true)
            .fillMaxSize(1f)
            .onGloballyPositioned { coordinates ->
                size = coordinates.size.toSize()
            }
    ) {
        CollapsingToolbarScaffold(
            state = rememberCollapsingToolbarScaffoldState(), // provide the state of the scaffold
            toolbar = {
                // contents of toolbar go here...
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
                if (imageUrl != null) {
                    WebImage(
                        url = imageUrl,
                        modifier = Modifier
                            .parallax(0.5f)
                            .height(300.dp)
                            .graphicsLayer {
                                // change alpha of Image as the toolbar expands
                                alpha = state.toolbarState.progress

                            }
                            .drawWithContent {
                                val colors = listOf(
                                    Color.Black,
                                    Color.Transparent,
                                )
                                drawContent()

                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    )
                }
            },
            modifier = Modifier,
            scrollStrategy = ScrollStrategy.EnterAlways
        ) {
            Box(
                modifier = Modifier.fillMaxSize(1f)
            ) {
                Box(
                    modifier = Modifier

                        .height(800.dp)
                        .graphicsLayer { alpha = 0.10F }
                        .drawWithContent {
                            if (imageUrl != null) {
                                val colors = listOf(Color.Black, Color.Transparent)
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors,
                                        startY = 0f,
                                        endY = 1433f
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            } else {
                                if (colorScheme != null) {
                                    val startColor = colorScheme.primaryColor
                                    val colors = listOf(startColor, endColor)
                                    drawContent()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors,
                                            startY = 0f,
                                            endY = size.height * 12f
                                        ),
                                    )
                                } else {

                                    val colors = listOf(
                                        Color.Black,
                                        Color.Transparent,
                                    )
                                    drawContent()

                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                            }
                        }.blur(backgroundImageBlur)
                ) {
                    if (imageUrl != null) {
                        WebImage(
                            url = imageUrl,
                            scrollY = scrollY,
                            modifier = Modifier.aspectRatio(1f / 1f),
                            onVibrantPaletteReceived = { colors ->
                                if (colors != null) {
                                    endColor =
                                        Color(colors.getDarkVibrantColor(endColor.value.toInt())).copy(
                                            alpha = 0.5f
                                        )
                                }
                                onVibrantColorPaletteGenerated(colors)
                            }
                        )

                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(1f)
                                .background(
                                    color
                                )
                        ) {

                        }
                    }
                }
                // Code based on https://developer.android.com/jetpack/compose/layouts/custom
                Column(modifier = Modifier.fillMaxHeight()) {
                    content()
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}