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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.google.android.exoplayer2.ui.PlayerView
import se.stadius.app.R
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.playerViewModel
import se.stadius.app.utils.substring
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@ExperimentalCoilApi
@Composable
fun EpisodeRow(
    navController: NavController,
    e: Episode,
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
) {
    val context = LocalContext.current
    var openDialog by remember {
        mutableStateOf(false) // Initially dialog is closed
    }
    Column(
        modifier= Modifier
            .fillMaxWidth(1f)
            .clickable {

                if (e.enclosures.isNotEmpty()) {
                    val enclosure = e.enclosures[0]
                    val enclosureUrl = enclosure.url!!
                    val contentType = enclosure.contentType
                    Log.v("enclosureUrl", enclosureUrl)
                    when {
                        contentType.startsWith("audio/") -> {
                            Log.v("play track", e.name)
                            playerViewModel.playTrack(e, 0, context)
                            navController.navigate("player")
                        }
                        contentType.startsWith("video/") -> {

                            val i = Intent(context, VideoPlayerActivity::class.java)
                            if (enclosure.slug != null) {
                                i.data = Uri.parse("skyloft:enclosure:" + enclosure.slug!!)
                                context.startActivity(i)
                            }
                        }
                        enclosureUrl.endsWith(".json") -> {
                            navController.navigate(
                                "storylet/" + Base64.getEncoder()
                                    .encodeToString(enclosureUrl.toByteArray())
                            )

                        }
                        else -> {
                            navController.navigate(
                                "enclosure/" + Base64.getEncoder()
                                    .encodeToString(enclosureUrl.toByteArray())
                            )
                        }
                    }
                } else {
                    navController.navigate(
                        "episode/" + id!!
                    )
                }
            }
    ){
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
                    Text(name, maxLines = 1, fontSize = 15.sp, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                }
                if (published != null) {
                    DateDisplay(published)
                } else {
                    Text(
                        stringResource(id = R.string.episode),
                        maxLines = 1,
                        fontSize = 15.sp
                    )

                }
            }
            IconButton(onClick = { openDialog = true }) {
                Icon(
                    painter = painterResource(R.drawable.more_vert),
                    "more_vert",
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (openDialog) {
                Dialog(
                    onDismissRequest = { openDialog = false }
                ) {
                    Column(
                        modifier = Modifier.background(Color.DarkGray)
                    ) {
                        if (description != null) {
                            Text(
                                description,
                                modifier=Modifier.padding(13.dp)
                            )
                        }
                        ButtonRow(
                            onClick = {
                                if (id != null) {
                                    Log.v("Item navigate", "episode/$id")
                                    navController.navigate(
                                        "episode/$id"
                                    )
                                }
                            },
                            label = stringResource(id = R.string.go_to_item),
                        )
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
        if (description != null && isExpanded) {
            HtmlText(html = substring(description, 200), modifier=Modifier.padding(horizontal = 13.dp), color=Color(1f, 1f, 1f, 0.5f))
        }
    }
}