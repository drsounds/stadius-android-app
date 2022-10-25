package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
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
    isExpanded: Boolean = false,
    onClick: () -> Unit,
    onContextMenuClick: () -> Unit,
    isPlaying : Boolean = false
) {
    Column(
        modifier= Modifier
            .fillMaxWidth(1f)
            .clickable {
                onClick()
            }
    ){
        var foregroundColor = contentColorFor(MaterialTheme.colors.surface)
        if (isPlaying) {
            foregroundColor = Color.Green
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
                    WebImage(imageUrl, modifier = Modifier
                        .fillMaxWidth(1f)
                        .aspectRatio(16f / 9f))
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
                if (published != null) {
                    DateDisplay(published)
                } else {
                    LabelText(
                        text = stringResource(id = R.string.episode),
                        maxLines = 1,
                        fontSize = 15.sp,
                        color = foregroundColor
                    )

                }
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
            HtmlText(html = substring(description, 200), modifier=Modifier.padding(horizontal = 13.dp), color= contentColorFor(
                backgroundColor = contentColorFor(backgroundColor = MaterialTheme.colors.surface.copy(0.8f))
            ))
        }
    }
}