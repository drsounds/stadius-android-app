package se.stadius.app.ui.component

import android.graphics.LinearGradient
import android.media.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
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
    Box(

    ) {
        Box(
            modifier = Modifier.fillMaxWidth(height)
            .graphicsLayer { alpha = 0.99F }
                .drawWithContent {
                    val colors = listOf(Color.Transparent, Color.Black)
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
                    modifier = Modifier.fillMaxWidth(height).background(
                        color
                    )
                ) {

                }
            }
        }
        // Code based on https://developer.android.com/jetpack/compose/layouts/custom
        Layout(
            content = content
        ) { measurables, constraints ->
            // Don't constrain child views further, measure them with given constraints
            // List of measured children
            val placeables = measurables.map { measurable ->
                // Measure each children
                measurable.measure(constraints)
            }

            // Set the size of the layout as big as it can
            layout(constraints.maxWidth, constraints.maxHeight) {
                // Track the y co-ord we have placed children up to
                var yPosition = 0

                // Place children in the parent layout
                placeables.forEach { placeable ->
                    // Position item on the screen
                    placeable.placeRelative(x = 0, y = yPosition)

                    // Record the y co-ord placed up to
                    yPosition += placeable.height
                }
            }
        }

    }
}