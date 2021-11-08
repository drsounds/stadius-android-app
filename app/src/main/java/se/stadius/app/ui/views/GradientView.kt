package se.stadius.app.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject

@Composable
fun GradientView(colors: Array<Color>, start: Offset = Offset(0f, 0f), end: Offset = Offset(0f, Float.POSITIVE_INFINITY), content : @Composable () -> Unit) {
    var scrollState = rememberScrollState(0)
    var brush = Brush.linearGradient(colors.toList(), start = start, end = end)
    Box(modifier=Modifier.background(brush).fillMaxSize(1f)
        .scrollable(scrollState, orientation = Orientation.Vertical)) {
        content()
    }
}