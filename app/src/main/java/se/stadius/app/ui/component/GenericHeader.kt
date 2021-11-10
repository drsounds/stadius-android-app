package se.stadius.app.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberImagePainter

@Composable
fun GenericHeader(name: String?, imageUrl: String?) {

        Spacer(modifier = Modifier.height(30.dp))
        if (imageUrl != null) {
            Column(modifier = Modifier.padding(13.dp)) {
                Image(
                    painter = rememberImagePainter(imageUrl),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(1f).aspectRatio(1f/1f).shadow(5.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(350.dp))
        }
        if (name != null && false) {
            Text(
                name,
                modifier = Modifier.padding(13.dp),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )
        }
}
