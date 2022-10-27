package se.stadius.app.ui.component.canvas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Node
import se.stadius.app.ui.component.LabelText
import se.stadius.app.utils.colorFromHTML
import se.stadius.app.utils.navigateStadiusUri

@Composable
fun BlurbCanvasObjectView(navController: NavController, canvasObject: CanvasObject) {
    var colorScheme = canvasObject.colorScheme
    var imageUrl = canvasObject.imageUrl
    val context = LocalContext.current
    var color = "#888888"
    var node : Node = canvasObject
    if (canvasObject.node != null) {
        node = canvasObject.node!!
    }
    if (canvasObject.color != null) {
        color = color
    }
    Box(
        modifier=Modifier.clickable {
           navigateStadiusUri(
               navController,
               canvasObject.uri,
               context
            )
        }
    ) {

        Box(
            modifier= Modifier.width(160.dp).height(160.dp)
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer { alpha = 0.99F }
                    .drawWithContent {


                        val colors = listOf(Color.Black, Color.Transparent)
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(colors, startY = 0f, endY = 420f),
                            blendMode = BlendMode.DstIn
                        )
                    }.clip(RoundedCornerShape(43f))
            ) {
                if (imageUrl != null) {
                    Image(
                        painter = rememberImagePainter(node.imageUrl),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(1f).shadow(5.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(1f)
                            .background(
                                colorFromHTML(color)
                            )
                    ) {

                    }
                }
            }
            // Code based on https://developer.android.com/jetpack/compose/layouts/custom
            Column(modifier = Modifier.fillMaxHeight(1.2f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                LabelText(text = node.name, fontSize=15.sp, fontWeight = FontWeight.Bold)

                LabelText(text = node.description, fontSize=10.sp, color = Color(1f, 1f, 1f, 0.5f))

            }
        }
    }
}