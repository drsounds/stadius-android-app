package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import coil.compose.rememberImagePainter

@ExperimentalCoilApi
@Composable
fun GenericHeader(
    name: String?,
    imageUrl: String?,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit = {},
) {

        Spacer(modifier = Modifier.height(30.dp))
        if (imageUrl != null) {
            Column(modifier = Modifier.padding(0.dp)) {
                WebImage(
                    url = imageUrl,
                    onVibrantPaletteReceived = {
                        colors ->
                        onVibrantColorPaletteGenerated(colors)
                    },
                    modifier = Modifier.shadow(20.dp).clip(RoundedCornerShape(0.dp)).aspectRatio(16f/9f)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(350.dp))
        }
        if (name != null && false) {
            Row(
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    name,
                    modifier = Modifier.padding(13.dp),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
}
