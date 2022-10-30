package se.stadius.app.ui.component
import android.util.Log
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import getForegroundColor
import getShimmerColor
import se.stadius.app.R
import se.stadius.app.models.ColorScheme
import se.stadius.app.models.ViewAction
import se.stadius.app.utils.PaletteViewModel


@ExperimentalCoilApi
@Composable
fun GenericView(
    color: Color? = null,
    imageUrl: String?,
    headerImageUrl: String?,
    height: Float = 50f,
    colorScheme: ColorScheme?,
    onImageVibrantColorPaletteGenerated: (Palette?) -> Unit = {},
    onHeaderImageVibrantColorPaletteGenerated: (Palette?) -> Unit = {},
    paletteViewModel: PaletteViewModel = viewModel(),
    backgroundImageBlur: Dp = 0.dp,
    onBackClicked: () -> Unit,
    onShareClicked: () -> Unit,
    actions: List<ViewAction> = mutableListOf(),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    iconPainter : Painter = painterResource(id = R.drawable.tv),
    content: @Composable () -> Unit
) {
    val shimmerColor = getShimmerColor()
    var endColorAlpha = 0.5f
    if (isDarkTheme) {
        endColorAlpha = 0.5f
    }
    var primary = color
    if (color == null) {
        primary = shimmerColor
    }
    var endColor by remember {mutableStateOf(primary!!.copy(endColorAlpha))}
    //if (colorScheme != null && colorScheme.secondaryColor != null){
    //    endColor = colorScheme.secondaryColor
    //}
    var size by remember { mutableStateOf(Size.Zero)}
    var headerImageSize by remember { mutableStateOf(Size.Zero)}
    var imageSize by remember { mutableStateOf(Size.Zero)}
    val scrollState = rememberScrollState()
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
                        drawRect(
                            brush = Brush.verticalGradient(
                                gradientColors,
                                startY = 0f,
                                endY = 2111f
                            ),
                        )
                        //}
                    }
            ) {
            }
            // Code based on https://developer.android.com/jetpack/compose/layouts/custom
            Column(modifier = Modifier
                .fillMaxHeight()
                .background(Color.Transparent)
            ) {
                Box(
                    modifier=Modifier.height(30.dp)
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
                        /*
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false}) {
                            for (action in actions) {
                                if (!action.showOnToolbar) {
                                    DropdownMenuItem(onClick = action.onCommand) {
                                        LabelText(text = action.name)
                                    }
                                }
                            }
                        }*/
                    }

                }
                Box(
                    modifier = Modifier
                        .aspectRatio(16f / 9f)
                        .fillMaxWidth(1f)
                ) {
                    if (headerImageUrl != null) {
                        WebImage(
                            url = headerImageUrl,
                            iconPainter = iconPainter,
                            modifier = Modifier
                                .background(Color.Transparent)
                                .aspectRatio(16f / 9f)
                                .fillMaxWidth(1f)
                                .onGloballyPositioned { coordinates ->
                                    headerImageSize = coordinates.size.toSize()
                                }
                                .graphicsLayer { alpha = 0.99f }
                                .drawWithContent {
                                    val gradientColors = listOf(
                                        Color.Black,
                                        Color.Transparent
                                    )
                                    drawContent()

                                    if (isDarkTheme) {
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                gradientColors,
                                                startY = 0f,
                                                endY = headerImageSize.height * 1.0f
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                }
                            ,
                            onVibrantPaletteReceived = { colors ->
                                /*if (colors != null) {
                                    endColor =
                                        Color(colors.getDarkVibrantColor(endColor.value.toInt())).copy(
                                            alpha = 0.5f
                                        )
                                }*/
                                onHeaderImageVibrantColorPaletteGenerated(colors)
                            }
                        )
                    }
                    if (imageUrl != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(1f)
                                .padding(13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            WebImage(
                                url = imageUrl,
                                iconPainter = iconPainter,
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .padding(top = 20.dp)
                                    .background(Color.Transparent)
                                    .aspectRatio(1f / 1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .onGloballyPositioned { coordinates ->
                                        imageSize = coordinates.size.toSize()
                                    },
                                onVibrantPaletteReceived = { colors ->
                                    if (colors != null) {
                                    /*    Log.v("GenericView", "ImageUrl Vibrant color palette received")
                                        endColor =
                                            Color(colors.getDarkVibrantColor(endColor.value.toInt())).copy(
                                                alpha = 0.8f
                                            )*/
                                    }
                                    onImageVibrantColorPaletteGenerated(colors)
                                }
                            )
                        }
                    }
                }
                Spacer(
                    modifier=Modifier.height(90.dp)
                )
                content()
                Box(modifier=Modifier.height(20.dp))
            }
        }
    }
}