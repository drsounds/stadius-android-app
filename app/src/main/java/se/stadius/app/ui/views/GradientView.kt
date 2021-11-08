package se.stadius.app.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import se.stadius.app.models.CanvasObject

@Composable
fun GradientView(colors: Array<Color>, content : @Composable () -> Unit) {

    var brush = Brush.linearGradient(colors.toList(), start = Offset(0f,0f), end = Offset(1111f, 1111f))
    Box(modifier=Modifier.background(brush).fillMaxSize(1f)) {
        content()
    }
}