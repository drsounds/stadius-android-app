package se.stadius.app.ui.component

import android.graphics.LinearGradient
import android.media.Image
import android.widget.ScrollView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.Layout


@Composable
fun GenericView(
    color: Color,
    image: ImageBitmap?,
    height: Float = 50f,
    content: @Composable () -> Unit
) {
    var offset by remember { mutableStateOf(0f) }
    Box(
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(1f)
                .graphicsLayer { alpha = 0.99F }
                .drawWithContent {
                    val colors = listOf(Color.Black, Color.Transparent)
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(colors),
                        blendMode = BlendMode.DstIn
                    )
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
        Column {
            content()
        }

    }
}