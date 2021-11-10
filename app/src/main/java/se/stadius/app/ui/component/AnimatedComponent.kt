/**
 * Code based on https://developer.android.com/jetpack/compose/animation
 */
package se.stadius.app.ui.component

import android.os.Handler
import android.os.Looper
import androidx.compose.animation.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@ExperimentalAnimationApi
@Composable
fun AnimatedComponent(delay: Long = 50, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    Handler(Looper.getMainLooper()).postDelayed({
        // TODO: Recompose
        visible=true
    }, delay * 10)
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            // Slide in from 40 dp from the top.
            initialOffsetY = { with(density) { -40.dp.roundToPx() } }
        ) + expandVertically(
            // Expand from the top.
            expandFrom = Alignment.Top
        ) + fadeIn(
            // Fade in with the initial alpha of 0.3f.
            initialAlpha = 0.3f
        ),

        exit = slideOutVertically() + shrinkVertically() + fadeOut()
    ) {
        content()
    }
}