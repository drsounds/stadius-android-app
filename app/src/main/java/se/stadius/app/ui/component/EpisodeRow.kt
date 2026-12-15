package se.stadius.app.ui.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import se.stadius.app.utils.stringByResource
import se.stadius.app.utils.substring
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
    showUrl: String?,
    uri: String? = null,
    isExpanded: Boolean = false,
    onClick: () -> Unit,
    onContextMenuClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    showContextMenuButton: Boolean = true,
    isPlaying : Boolean = false,
    // "Upcoming · ..." or "Expired" (see availabilityLabel), shown under the name.
    status: String? = null,
    // The node's type, named when it has no date (defaults to "episode").
    typeName: String? = null
) {
    Column(
        modifier= Modifier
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
            verticalAlignment = Alignment.CenterVertically

        ) {
            Column(
                modifier=Modifier.fillMaxWidth(0.5f),
            ) {
                if (imageUrl != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(1f)
                            .aspectRatio(16f / 9f)
                    ) {
                        WebImage(imageUrl, modifier = Modifier
                            .fillMaxWidth(1f)
                            .aspectRatio(16f / 9f))
                        WatchProgressBar(
                            uri = uri,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                } else {
                    Box(modifier = Modifier
                        .width(50.dp)
                        .aspectRatio(1f / 1f))
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                if (name != null) {
                    LabelText(text = name, color=foregroundColor, maxLines = 1, fontSize = 15.sp, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
                if (status != null) {
                    LabelText(text = status, color = getAccentColor(), maxLines = 1, fontSize = 13.sp)
                }
                if (published != null) {
                    DateDisplay(published)
                } else {
                    LabelText(
                        text = stringByResource(typeName ?: "episode"),
                        maxLines = 1,
                        fontSize = 15.sp,
                        color = foregroundColor
                    )

                }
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
                color = getForegroundColor().copy(0.8f)
            )
        }
    }
}