package se.stadius.app.ui.component

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import se.stadius.app.features.node.NodeContextDialog
import se.stadius.app.features.player.EpisodeMedia
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.models.Episode
import se.stadius.app.models.Node
import se.stadius.app.playerViewModel
import se.stadius.app.utils.availabilityLabel
import java.util.*

/** Node types that hold episodes rather than play themselves. */
private val CONTAINER_TYPES = setOf("show", "season", "playlist", "hub", "channel", "podcast", "category", "user", "publisher")

@Composable
fun GenericRow(
    modifier : Modifier = Modifier,
    navController: NavController,
    node: Node,
    isExpanded: Boolean = false,
    position: Long = 0,
    type: String = "node",
    isEpisode: Boolean = false,
    onClick: () -> Boolean,
    onLongClick: (() -> Unit)? = null,
    showContextMenuButton: Boolean = true,
    isVideo: Boolean = false
) {
    val playerItem by playerViewModel.playerItem.observeAsState()
    var openDialog by remember {
        mutableStateOf(false)
    }
    val context = LocalContext.current
    var isPlaying = false

    if (playerItem != null) {
        if (playerItem!!.playable != null) {
            val playable = playerItem!!.playable!!
            if (playable.uri == node.uri) {
                isPlaying = true
            }
        }
    }
    val onRowClick = {
        if (!onClick()) {
            if (isEpisode) {
                // Audio-only episodes start in the audio player above the tab bar (no player activity);
                // a Space Play card's media file is looked up first to tell audio from video.
                EpisodeMedia.resolve(context, node as Episode) { e ->
                if (e.enclosures.isNotEmpty()) {
                    val enclosure = e.enclosures[0]
                    val enclosureUrl = enclosure.url
                    val contentType = enclosure.contentType
                    Log.v("enclosureUrl", enclosureUrl)
                    when {
                        contentType.startsWith("audio/") -> {
                            Log.v("play track", e.name)
                            playerViewModel.playTrack(e, 0, context)
                            // navController.navigate("player")
                        }
                        contentType.startsWith("video/") -> {
                            val i = Intent(context, VideoPlayerActivity::class.java)
                            i.data = Uri.parse("skyloft:enclosure:" + enclosure.slug)
                            context.startActivity(i)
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
                }
                }
            } else {
                if (!onClick()) {
                    // A generic web link (see WebSkyloftService) has no
                    // internal route - node.slug is blank and node.type
                    // ("link") names no destination - so navigating it the
                    // normal way would throw. Open it externally instead.
                    if (node.type == "link" && !node.externalUrl.isNullOrBlank()) {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(node.externalUrl)))
                    } else {
                        Log.v("Item navigate", "${node.type}/${node.slug}")

                        navController.navigate(
                            "${node.type}/${node.slug}"
                        )
                    }
                }
            }
        }
    }
    // Shows, seasons and other containers can be video too (Space Play's are), but only
    // playable things get an episode row; the rest keep their own type in an item row.
    val isContainer = node.type in CONTAINER_TYPES
    if ((type == "episode" && node.isVideo || isVideo) && !isContainer) {
        var duration : Long = 0
        if (isEpisode) {
            val e: Episode = node as Episode
            duration = e.duration
        }

        EpisodeRow(
            name=node.name,
            isPlaying = isPlaying,
            onClick = onRowClick,
            description = node.description,
            url = node.url,
            showUrl = "",
            uri = node.uri,
            published = node.published,
            position = position,
            navController = navController,
            isExpanded = isExpanded && !node.isVideo,
            imageUrl = node.imageUrl,
            id = node.id,
            duration = duration,
            onLongClick = onLongClick,
            showContextMenuButton = showContextMenuButton,
            status = availabilityLabel(context, node),
            typeName = node.type,
            onContextMenuClick = {
                openDialog = true
            }
        )
    } else {
        ItemRow(
            navController = navController,
            enclosure = null,
            collection = null,
            creators = node.creators,
            description = node.description,
            duration = 0,
            id = node.id,
            imageUrl = node.imageUrl,
            isExpanded = isExpanded,
            name = node.name,
            modifier = modifier,
            playlist = null,
            position = 0,
            published = node.published,
            showUrl = null,
            type = node.type,
            uri = node.uri,
            url = node.url,
            onClick = onRowClick,
            isPlaying = isPlaying,
            onLongClick = onLongClick,
            showContextMenuButton = showContextMenuButton,
            onContextMenuClick = {
                openDialog = true
            }
        )
    }

    if (openDialog) {
        NodeContextDialog(
            navController = navController,
            node = node,
            onDismissRequest = {openDialog = false}
        )
    }
}