package se.stadius.app.ui.component
import android.graphics.LinearGradient
import android.media.Image
import android.widget.ScrollView
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.res.painterResource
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
import se.stadius.app.AppState
import se.stadius.app.R
import se.stadius.app.models.ColorScheme
import se.stadius.app.models.ViewAction
import se.stadius.app.utils.PaletteViewModel


@ExperimentalCoilApi
@Composable
fun GenericView(
    color: Color?,
    imageUrl: String?,
    height: Float = 50f,
    colorScheme: ColorScheme?,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit = {},
    paletteViewModel: PaletteViewModel = viewModel(),
    backgroundImageBlur: Dp = 0.dp,
    onBackClicked: () -> Unit,
    onShareClicked: () -> Unit,
    actions: List<ViewAction> = mutableListOf(),
    content: @Composable () -> Unit,
) {
    var endColor by remember {mutableStateOf(Color.Gray)}
    if (colorScheme != null && colorScheme.secondaryColor != null){
        endColor = colorScheme.secondaryColor
    }
    var size by remember { mutableStateOf(Size.Zero)}
    var imageSize by remember { mutableStateOf(Size.Zero)}
    var scrollState = rememberScrollState()
    var offset by remember { mutableStateOf(0f) }
    val colors by paletteViewModel.colors.observeAsState()
    if (colors!!.containsKey(imageUrl)) {
        endColor = colors!![imageUrl]!!
    }
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier= Modifier
            .verticalScroll(scrollState, true)
            .fillMaxSize(1f)
            .onGloballyPositioned { coordinates ->
                size = coordinates.size.toSize()
            }
    ) {
        Box(
            modifier=Modifier.fillMaxSize(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(1f)
                    .requiredHeight(2800.dp)
                    .graphicsLayer { alpha = 0.90F }
                    .drawWithContent {
                        val gradientColors = listOf(
                            endColor,
                            Color.Transparent,
                        )
                        drawContent()

                        drawRect(
                            brush = Brush.verticalGradient(
                                gradientColors,
                                startY = 0f,
                                endY = 2111f
                            ),
                        )
                    }
            ) {
            }
            // Code based on https://developer.android.com/jetpack/compose/layouts/custom
            Column(modifier = Modifier
                .fillMaxHeight()
                .background(Color.Transparent)) {
                Spacer(
                    Modifier.height(30.dp)
                )
                Row(
                    modifier=Modifier.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onBackClicked() }) {
                        Icon(
                            painter = painterResource(
                                id = R.drawable.arrow_back
                            ),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                            contentDescription = "back"
                        )
                    }
                    Column(
                        modifier=Modifier.weight(1f)
                    ) {

                    }
                    for (action in actions) {
                        if (action.showOnToolbar) {
                            IconButton(onClick = action.onCommand) {
                                Icon(
                                    painter=action.icon,
                                    "more_vert",
                                    tint = contentColorFor(MaterialTheme.colors.surface),
                                    modifier = Modifier.size(18.dp)
                                )

                            }
                        }
                    }
                    IconButton(onClick = onShareClicked) {
                        Icon(
                            painter= painterResource(id = R.drawable.ic_share),
                            "share",
                            tint = contentColorFor(MaterialTheme.colors.surface),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            painter=painterResource(R.drawable.more_vert),
                            "more_vert",
                            tint = contentColorFor(MaterialTheme.colors.surface),
                            modifier = Modifier.size(18.dp)
                        )
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false}) {
                            for (action in actions) {
                                if (!action.showOnToolbar) {
                                    DropdownMenuItem(onClick = action.onCommand) {
                                        Text(action.name)
                                    }
                                }
                            }
                        }
                    }

                }
                WebImage(
                    url=imageUrl,
                    modifier = Modifier
                        .background(Color.Transparent)
                        .aspectRatio(16f / 9f)
                        .fillMaxWidth(1f)
                        .onGloballyPositioned { coordinates ->
                            imageSize = coordinates.size.toSize()
                        }
                        .graphicsLayer { alpha = 0.99f }
                        .drawWithContent {
                            val colors = listOf(
                                Color.Black,
                                Color.Transparent
                            )
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors,
                                    startY = 0f,
                                    endY = imageSize.height * 1.0f
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    ,
                    onVibrantPaletteReceived = {
                            colors ->
                        if (colors != null) {
                            endColor = Color(colors.getDarkVibrantColor(endColor.value.toInt())).copy(alpha=0.5f)
                        }
                        onVibrantColorPaletteGenerated(colors)
                    }
                )
                content()
                Box(modifier=Modifier.height(20.dp))
            }
        }
    }
}