package se.stadius.app.ui.component

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.ProgressBar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.models.Creator
import se.stadius.app.models.Node
import se.stadius.app.utils.formatDate
import se.stadius.app.utils.substring
import androidx.compose.ui.window.Dialog
import se.stadius.app.features.add_to_playlist.AddToPlaylistScreen
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.models.Enclosure
import se.stadius.app.playerViewModel

import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

fun getDescription(published: Date?, type: String?, creators: List<Node>?, collection: Node?) : String {
    val texts : MutableList<String> = MutableList(0 ) { index -> ""}
    if (published != null) {
        texts.add(formatDate(published))
    }
    if (type != null) {
        texts.add(type.capitalize())
    }
    if (creators != null) {
        for (creator in creators) {
            if (creator.name != null) {
                texts.add(creator.name!!)
            }
        }
    }
    if (collection?.name != null) {
        texts.add(collection.name!!)
    }
    return texts.joinToString( " · ")
}

@ExperimentalCoilApi
@Composable
fun ItemRow(
    modifier: Modifier = Modifier,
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
    creators: MutableList<Creator> = mutableListOf(),
    collection: Node?,
    playlist: Node?,
    showUrl: String?,
    enclosure: Enclosure?,
    isExpanded: Boolean = false,
    onClick: () -> Unit,
    onContextMenuClick: () -> Unit
) {
    if (type == "episode") {
        EpisodeRow(
            name=name,
            onClick = onClick,
            description = description,
            url = url,
            showUrl = showUrl,
            published = published,
            position = position,
            navController = navController,
            isExpanded = isExpanded,
            imageUrl = imageUrl,
            id = id,
            duration = duration,
            onContextMenuClick = onContextMenuClick
        )
    }
    Column(
        modifier= modifier
            .fillMaxWidth(1f)
            .clickable {
               onClick()
            }
    ){
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),

            ) {
            Column(
                modifier=Modifier.width(56.dp)
            ) {
                    WebImage(imageUrl, modifier = Modifier
                        .fillMaxWidth(1f)
                        .aspectRatio(1f / 1f))

            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                if (name != null) {
                    Text(
                        name,
                        maxLines = 1,
                        fontSize = 13.sp,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    getDescription(
                        published = published,
                        type = type,
                        creators = creators,
                        collection = collection
                    ),
                    fontSize = 13.sp,
                    maxLines = 1,
                    modifier = Modifier.alpha(0.75f)
                )

            }

            IconButton(onClick = onContextMenuClick) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    "more_vert",
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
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
        if (description != null && isExpanded) {

            HtmlText(html = substring(description, 200), modifier=Modifier.padding(horizontal = 13.dp), color=Color(1f, 1f, 1f, 0.5f))
        }
    }
}