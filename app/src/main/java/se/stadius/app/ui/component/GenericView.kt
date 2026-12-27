package se.stadius.app.ui.component
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import getBackgroundColor
import getForegroundColor
import getShimmerColor
import se.stadius.app.R
import se.stadius.app.models.ColorScheme
import se.stadius.app.models.ViewAction
import se.stadius.app.utils.PaletteViewModel


@ExperimentalCoilApi
@Composable
fun GenericView(
    color: Color?,
    imageUrl: String?,
    headerImageUrl: String?,
    height: Float = 50f,
    colorScheme: ColorScheme?,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit = {},
    paletteViewModel: PaletteViewModel = viewModel(),
    backgroundImageBlur: Dp = 0.dp,
    onBackClicked: () -> Unit,
    onShareClicked: () -> Unit,
    actions: List<ViewAction> = mutableListOf(),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    // Drawn over the bottom edge of the view's main image (the header image
    // if there is one, else the cover image) - e.g. a playback progress bar.
    imageOverlay: @Composable BoxScope.() -> Unit = {},
    // When true, the header image fades out to transparent towards the
    // bottom, with the fade starting halfway down the image.
    fadeHeaderImageBottom: Boolean = false,
    // When false, the page background is not tinted with the gradient
    // derived from the image colors.
    imageBackgroundTint: Boolean = true,
    // When true, the header area scrolls at half speed (parallax) and fades
    // out and shrinks as the page is scrolled down.
    headerImageParallax: Boolean = false,
    content: @Composable () -> Unit
) {
    val shimmerColor = getShimmerColor()
    var endColor by remember {mutableStateOf(shimmerColor)}
    if (colorScheme != null && colorScheme.secondaryColor != null){
        endColor = colorScheme.secondaryColor
    }
    var size by remember { mutableStateOf(Size.Zero)}
    var headerImageSize by remember { mutableStateOf(Size.Zero)}
    var imageSize by remember { mutableStateOf(Size.Zero)}
    var scrollState = rememberScrollState()
    var offset by remember { mutableStateOf(0f) }
    val colors by paletteViewModel.colors.observeAsState()
    if (colors!!.containsKey(imageUrl)) {
        endColor = colors!![imageUrl]!!
    }
    var expanded by remember { mutableStateOf(false) }
    // The top bar (back, share, menu) keeps the app's own background, the one
    // the theme and colour settings give every other screen; the image tint
    // starts under it.
    var headerBarHeight by remember { mutableStateOf(0f) }
    val headerBarColor = getBackgroundColor()
    Box(
        modifier= Modifier
            .verticalScroll(scrollState, true)
            .fillMaxSize(1f)
            .onGloballyPositioned { coordinates ->
                size = coordinates.size.toSize()
            },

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
                        //if (isDarkTheme) {
                        if (imageBackgroundTint) drawRect(
                            brush = Brush.verticalGradient(
                                gradientColors,
                                startY = headerBarHeight + scrollState.value.toFloat(),
                                endY = headerBarHeight + 2111f + scrollState.value.toFloat()
                            ),
                            topLeft = Offset(0f, headerBarHeight),
                            size = Size(this.size.width, (this.size.height - headerBarHeight).coerceAtLeast(0f))
                        )
                        //}
                    }
            ) {
            }
            // Code based on https://developer.android.com/jetpack/compose/layouts/custom
            Column(modifier = Modifier
                .fillMaxHeight()
                .background(Color.Transparent)) {
                Row(
                    modifier=Modifier
                        .fillMaxWidth()
                        .background(headerBarColor)
                        .onGloballyPositioned { headerBarHeight = it.size.height.toFloat() }
                        .padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onBackClicked() }) {
                        Icon(
                            painter = painterResource(
                                id = R.drawable.arrow_back
                            ),
                            tint = getForegroundColor(),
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
                                    tint = contentColorFor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.size(18.dp)
                                )

                            }
                        }
                    }
                    IconButton(onClick = onShareClicked) {
                        Icon(
                            painter= painterResource(id = R.drawable.ic_share),
                            "share",
                            tint = contentColorFor(MaterialTheme.colorScheme.onPrimaryContainer),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            painter=painterResource(R.drawable.more_vert),
                            "more_vert",
                            tint = contentColorFor(MaterialTheme.colorScheme.onPrimaryContainer),
                            modifier = Modifier.size(18.dp)
                        )
                        // The view's other actions (e.g. managing your own show or episode).
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            for (action in actions) {
                                if (!action.showOnToolbar) {
                                    DropdownMenuItem(
                                        text = { Text(action.name) },
                                        leadingIcon = {
                                            Icon(
                                                painter = action.icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        },
                                        onClick = {
                                            expanded = false
                                            action.onCommand()
                                        }
                                    )
                                }
                            }
                        }
                    }

                }
                Box(
                    modifier = Modifier
                        .aspectRatio(16f / 9f)
                        .fillMaxWidth(1f)
                        .graphicsLayer {
                            if (headerImageParallax && size.height > 0f) {
                                // Read the scroll offset here, in the draw
                                // phase, so scrolling doesn't recompose.
                                val scroll = scrollState.value.toFloat()
                                val progress = (scroll / size.height).coerceIn(0f, 1f)
                                translationY = scroll * 0.5f
                                alpha = 1f - progress
                                val scale = 1f - 0.3f * progress
                                scaleX = scale
                                scaleY = scale
                            }
                        }
                ) {
                    if (headerImageUrl != null) {
                        WebImage(
                            url = headerImageUrl,
                            modifier = Modifier
                                .background(Color.Transparent)
                                .aspectRatio(16f / 9f)
                                .fillMaxWidth(1f)
                                .onGloballyPositioned { coordinates ->
                                    headerImageSize = coordinates.size.toSize()
                                }
                                .headerImageMask(
                                    fadeBottom = fadeHeaderImageBottom,
                                    isDarkTheme = isDarkTheme
                                ),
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
                        imageOverlay()
                    }
                    if (imageUrl != null) {
                        // Without a separate header image the cover image is
                        // the page's header, so it gets the bottom fade.
                        val fadeCover = fadeHeaderImageBottom && headerImageUrl == null
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(1f)
                                .padding(13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .padding(top = 20.dp)
                                    .shadow(if (fadeCover) 0.dp else 15.dp)
                                    .background(Color.Transparent)
                                    .aspectRatio(1f / 1f)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                WebImage(
                                    url = imageUrl,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .onGloballyPositioned { coordinates ->
                                            imageSize = coordinates.size.toSize()
                                        }
                                        .headerImageMask(fadeBottom = fadeCover),
                                    onVibrantPaletteReceived = { colors ->
                                        if (colors != null) {
                                            endColor =
                                                Color(colors.getDarkVibrantColor(endColor.value.toInt())).copy(
                                                    alpha = 0.8f
                                                )
                                        }
                                        onVibrantColorPaletteGenerated(colors)
                                    }
                                )
                                if (headerImageUrl == null) {
                                    imageOverlay()
                                }
                            }
                        }
                    }
                }
                content()
                Box(modifier=Modifier.height(20.dp))
            }
        }
    }
}

// Masks an image with a vertical alpha gradient. With fadeBottom the image
// is fully opaque down to 50 % of its height and fades to transparent at the
// bottom; otherwise, in dark theme, it fades over its full height.
private fun Modifier.headerImageMask(
    fadeBottom: Boolean,
    isDarkTheme: Boolean = false
): Modifier = when {
    fadeBottom -> fadingEdge(
        Brush.verticalGradient(0.5f to Color.Black, 1f to Color.Transparent)
    )
    isDarkTheme -> fadingEdge(
        Brush.verticalGradient(listOf(Color.Black, Color.Transparent))
    )
    else -> this
}
