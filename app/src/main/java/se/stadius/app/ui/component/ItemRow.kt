package se.stadius.app.ui.component

import android.widget.ProgressBar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Divider
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.Node
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@ExperimentalCoilApi
@Composable
fun ItemRow(
    navController: NavController,
    id: String?,
    name: String?,
    description: String?,
    imageUrl: String?,
    type: String?,
    published: Date?,
    uri: String,
    duration: Long,
    position: Long,
    url: String?,
    creators: MutableList<Node> = mutableListOf(),
    collection: Node?,
    playlist: Node?,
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
                modifier=Modifier.width(56.dp)
            ) {
                if (imageUrl != null) {
                    WebImage(imageUrl, modifier = Modifier.fillMaxWidth(1f).aspectRatio(1f / 1f))
                } else {
                    Box(modifier = Modifier.width(50.dp).aspectRatio(1f / 1f))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (name != null) {
                    Text(name, maxLines = 1, fontSize = 20.sp, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (published != null) {
                        DateDisplay(published)
                    }
                    if (type != null) {
                        Text(type.uppercase(), color=Color(1f, 1f, 1f, 0.5f))
                    }
                    for(creator in creators) {
                        Text(creator.name!!, color=Color(1f, 1f, 1f, 0.5f))
                    }
                    if (collection != null) {
                        Text(collection.name!!, color=Color(1f, 1f, 1f, 0.5f))
                    }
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