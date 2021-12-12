package se.stadius.app.ui.component

import android.widget.ProgressBar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Divider
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@ExperimentalCoilApi
@Composable
fun EpisodeRow(
    navController: NavController,
    id: String?,
    name: String?,
    description: String?,
    imageUrl: String?,
    published: Date?,
    duration: Long,
    position: Long,
    url: String?,
    showUrl: String?
) {
    Column(
        modifier=Modifier.fillMaxWidth(1f).clickable {
            navController.navigate(
                "episode/" + id!!
            )
        }
    ){
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),

        ) {
            Column(
                modifier=Modifier.width(128.dp)
            ) {
                if (imageUrl != null) {
                    WebImage(imageUrl, modifier = Modifier.fillMaxWidth(1f).aspectRatio(1f / 1f))
                } else {
                    Box(modifier = Modifier.width(50.dp).aspectRatio(1f / 1f))
                }

                if (position > 0 && duration > 0) {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(position.toFloat() / duration.toFloat())
                                .background(Color.Green)
                        ) {

                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (name != null) {
                    Text(name, maxLines = 1, fontSize = 20.sp, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
                if (published != null) {
                    DateDisplay(published)
                }

            }
        }
        if (position > 0 && duration > 0) {
            Box(
                modifier=Modifier.padding(13.dp)
            ) {
                LinearProgressIndicator(
                    progress = position.toFloat() / duration.toFloat()
                )
            }
        }
        if (description != null && false) {

            Text(description, fontSize=12.sp, modifier=Modifier.padding(horizontal = 13.dp), color=Color(1f, 1f, 1f, 0.5f))
        }
    }
}