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
import se.stadius.app.utils.formatDuration
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*
import kotlin.time.Duration

import kotlin.time.DurationUnit
import kotlin.time.ExperimentalTime
import kotlin.time.minutes

@ExperimentalTime
@ExperimentalCoilApi
@Composable
fun SegmentRow(
    navController: NavController,
    id: String?,
    name: String?,
    description: String?,
    imageUrl: String?,
    currentPosition: Long = 0,
    duration: Long,
    position: Long,
    color: Color = Color.White,
    onClick: (Long) -> Unit
) {    Column(
        modifier=Modifier.fillMaxWidth(1f).clickable {
           onClick(position)
        }
    ){
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),

            ) {
            /* Column(
                 modifier=Modifier.width(128.dp)
             ) {
                 if (imageUrl != null && imageUrl.isNotEmpty()) {
                     WebImage(imageUrl, modifier = Modifier.fillMaxWidth(1f).aspectRatio(1f / 1f))
                 }
            }*/
            Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier=Modifier.fillMaxWidth(1f)) {
                Row {
                    Text(formatDuration(position), color = color.copy(0.5f), modifier=Modifier.padding(horizontal=3.dp))
                    Text("·", modifier=Modifier.padding(horizontal=3.dp))
                    if (name != null) {
                        Text(name, color = color, maxLines = 1, fontSize = 20.sp, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, modifier=Modifier.padding(horizontal=3.dp))
                    } else {
                        Text("Unknown segment")
                    }
             }

            }
        }
        if (description != null && false) {

            Text(description,  fontSize=12.sp, modifier=Modifier.padding(horizontal = 13.dp), color = color.copy(0.5f))
        }
        if (currentPosition > 0 && duration > 0) {
            Row(
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(currentPosition.toFloat() / duration.toFloat())
                        .background(Color.Green)
                ) {

                }
            }
        }
    }
}