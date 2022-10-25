package se.stadius.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.utils.formatDuration
import java.util.*

import kotlin.time.ExperimentalTime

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
    color: Color = contentColorFor(MaterialTheme.colors.surface),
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
                    LabelText(text = formatDuration(position), modifier =Modifier.padding(horizontal=3.dp))
                    LabelText(text = "·", modifier =Modifier.padding(horizontal=3.dp))
                    if (name != null) {
                        LabelText(text = name, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier=Modifier.padding(horizontal=3.dp))
                    } else {
                        LabelText(text = "Unknown segment")
                    }
             }

            }
        }
        if (description != null && false) {

            LabelText(text = description, fontSize =12.sp, modifier =Modifier.padding(horizontal = 13.dp), color = color.copy(0.5f))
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