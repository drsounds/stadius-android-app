package se.stadius.app.ui.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import getAccentColor
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.Creator
import se.stadius.app.models.Node
import se.stadius.app.utils.formatDate
import se.stadius.app.utils.substring
import se.stadius.app.models.Enclosure
import se.stadius.app.utils.stringByResource

import java.util.*

@Composable
fun getDescription(published: Date?, type: String?, creators: List<Node>?, collection: Node?) : String {
    val texts : MutableList<String> = MutableList(0 ) { index -> ""}
    if (published != null) {
        texts.add(formatDate(published))
    }
    if (type != null) {
        texts.add(stringByResource(type))
    }
    if (creators != null) {
        for (creator in creators) {
            texts.add(creator.name)
        }
    }
    if (collection?.name != null) {
        texts.add(collection.name)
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
    onContextMenuClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    showContextMenuButton: Boolean = true,
    isPlaying : Boolean = false
) {

    Column(
        modifier= modifier
            .fillMaxWidth(1f)
            .combinedClickable(onLongClick = onLongClick, onClick = onClick)
    ){
        var foregroundColor = getForegroundColor()
        if (isPlaying) {
            foregroundColor = getAccentColor()
        }
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(15.dp),

            ) {
            Column(
                modifier=Modifier.width(56.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(1f)
                        .aspectRatio(1f / 1f)
                ) {
                    WebImage(imageUrl, modifier = Modifier
                        .fillMaxWidth(1f)
                        .aspectRatio(1f / 1f))
                    if (type == "episode") {
                        WatchProgressBar(
                            uri = uri,
                            height = 3.dp,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                if (name != null) {
                    LabelText(
                        text = name,
                        maxLines = 1,
                        fontSize = 13.sp,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold,
                        color = foregroundColor
                    )
                }
                LabelText(
                    text = getDescription(
                        published = published,
                        type = type,
                        creators = creators,
                        collection = collection,
                    ),
                    fontSize = 13.sp,
                    maxLines = 1,
                    color = foregroundColor,
                    modifier = Modifier.alpha(0.75f)
                )

            }

            if (showContextMenuButton) {
                IconButton(onClick = onContextMenuClick) {
                    Icon(
                        painter = painterResource(R.drawable.more_vert),
                        "more_vert",
                        tint = getForegroundColor(),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (description != null && isExpanded) {

            HtmlText(
                html = substring(description, 200),
                modifier = Modifier.padding(horizontal = 13.dp),
                color = getForegroundColor().copy(0.9f)
            )
        }
    }
}