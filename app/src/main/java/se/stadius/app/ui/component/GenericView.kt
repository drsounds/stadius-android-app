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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import coil.compose.rememberImagePainter
import se.stadius.app.AppState
import se.stadius.app.models.ColorScheme


@Composable
fun GenericView(
    color: Color,
    imageUrl: String?,
    height: Float = 50f,
    colorScheme: ColorScheme?,
    content: @Composable () -> Unit
) {
    var endColor = color
    if (colorScheme != null && colorScheme.secondaryColor != null){
        endColor = colorScheme.secondaryColor
    }
    var size by remember { mutableStateOf(Size.Zero)}
    var scrollState = rememberScrollState()
    var offset by remember { mutableStateOf(0f) }
    AppState.backgroundColor.value = endColor.copy(alpha = 0.5f)
    Box(
        modifier=Modifier.verticalScroll(scrollState, true).fillMaxSize(1f).onGloballyPositioned { coordinates ->
            size = coordinates.size.toSize()
        }
    ) {
        Box(
            modifier=Modifier.fillMaxSize(1f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(1f)
                    .graphicsLayer { alpha = 0.99F }
                    .drawWithContent {
                        if (imageUrl != null) {
                            val colors = listOf(Color.Black, Color.Transparent)
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors,
                                    startY = 0f,
                                    endY = size.height * 0.4f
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
                                    Color(1f, 1f, 1f, .5f),
                                    Color(1f, 1f, 1f, .3f)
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
                    }
            ) {
                if (imageUrl != null) {
                    Image(
                        painter = rememberImagePainter(imageUrl),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.aspectRatio(1f/1f)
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
                Spacer(modifier=Modifier.height(300.dp))
            }
        }
    }
}