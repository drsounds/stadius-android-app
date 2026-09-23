package se.stadius.app.ui.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import getForegroundColor

// Same as FilledButton, but with the container at 50% opacity and a black
// drop shadow offset x 0, y 2dp.
@Composable
fun SecondaryFilledButton(
    modifier: Modifier = Modifier,
    label : String? = null,
    onClick : () -> Unit = {},
    disabled: Boolean = false,
    containerColor: Color = getForegroundColor(),
    content: @Composable () -> Unit = {}
) {
    // Button pads itself out to the minimum touch target size outside of the
    // modifier we pass in, which would make the shadow bigger than the visible
    // button. Turn that off here and restore it for the content.
    val minimumInteractiveSize = LocalMinimumInteractiveComponentSize.current
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        FilledButton(
            modifier = modifier.dropShadow(
                shape = RoundedCornerShape(53.dp),
                offsetY = 2.dp
            ),
            label = label,
            onClick = onClick,
            disabled = disabled,
            containerColor = containerColor.copy(alpha = containerColor.alpha * 0.5f)
        ) {
            CompositionLocalProvider(
                LocalMinimumInteractiveComponentSize provides minimumInteractiveSize,
                content = content
            )
        }
    }
}

// Draws a shadow behind the given shape. The shape itself is clipped out so
// the shadow does not show through a translucent container.
private fun Modifier.dropShadow(
    shape: Shape,
    shadowColor: Color = Color.Black.copy(alpha = 0.5f),
    offsetX: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    blurRadius: Dp = 4.dp
): Modifier = drawBehind {
    val path = Path().apply {
        addOutline(shape.createOutline(size, layoutDirection, this@drawBehind))
    }
    clipPath(path, ClipOp.Difference) {
        drawIntoCanvas { canvas ->
            val paint = Paint()
            paint.asFrameworkPaint().apply {
                this.color = android.graphics.Color.TRANSPARENT
                setShadowLayer(
                    blurRadius.toPx(),
                    offsetX.toPx(),
                    offsetY.toPx(),
                    shadowColor.toArgb()
                )
            }
            canvas.drawPath(path, paint)
        }
    }
}
