package se.stadius.app.ui.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

// Fades the content out using the alpha of [brush] as a mask, e.g.
// Brush.verticalGradient(0.5f to Color.Black, 1f to Color.Transparent) to
// fade the bottom half. The offscreen layer is required: without it DstIn
// blends against whatever was drawn below and the fade doesn't show.
// Based on https://stackoverflow.com/a/68738725
fun Modifier.fadingEdge(brush: Brush) = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(brush = brush, blendMode = BlendMode.DstIn)
    }
