package se.stadius.app.ui.component

import android.graphics.LinearGradient
import android.media.Image
import android.widget.ScrollView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.dp
import se.stadius.app.models.ColorScheme


@Composable
fun GenericView(
    color: Color,
    image: ImageBitmap?,
    height: Float = 50f,
    colorScheme: ColorScheme?,
    content: @Composable () -> Unit
) {
    var scrollState = rememberScrollState()
    var offset by remember { mutableStateOf(0f) }
    Box(
        modifier=Modifier.verticalScroll(scrollState, true).fillMaxSize(1f)
    ) {
        Box(
            modifier=Modifier.fillMaxSize(1f)
        ) {
            Box(
                modifier = Modifier
                    .height(850.dp)
                    .graphicsLayer { alpha = 0.99F }
                    .drawWithContent {
                        if (colorScheme != null) {
                            val startColor = colorScheme.primaryColor
                            val endColor = colorScheme.secondaryColor
                            val colors = listOf(startColor, endColor)
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(colors)
                            )
                        } else {

                            val colors = listOf(Color.Black, Color.Transparent)
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(colors),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
            ) {
                if (image != null) {
                    Canvas(
                        modifier = Modifier.fillMaxWidth(height)
                    ) {
                        drawImage(
                            image
                        )
                    }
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
            }
        }
    }
}