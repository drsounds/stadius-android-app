package se.stadius.app.ui.component

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import se.stadius.app.features.node.NodeContextDialog
import se.stadius.app.features.player.VideoPlayerActivity
import se.stadius.app.models.Episode
import se.stadius.app.models.Node
import se.stadius.app.playerViewModel
import java.util.*

@Composable
fun GenericRow(
    modifier : Modifier = Modifier,
    navController: NavController,
    node: Node,
    isExpanded: Boolean = false,
    position: Long = 0,
    type: String = "node",
    onClick: () -> Boolean
) {
    var openDialog by remember {
        mutableStateOf(false)
    }
    val context = LocalContext.current
    if (type == "episode") {
        val e : Episode = node as Episode
        EpisodeRow(
            name=node.name,
            onClick = {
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
                }
            },
            description = node.description,
            url = node.url,
            showUrl = "",
            published = node.published,
            position = position,
            navController = navController,
            isExpanded = isExpanded,
            imageUrl = node.imageUrl,
            id = node.id,
            duration = node.duration,
            onContextMenuClick = {
                openDialog = true
            }
        )
    }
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
        uri = node.uri!!,
        url = node.url,
        onClick = {
            if (node.type == "episode") {

            } else {
                if (node.slug != null) {
                    if (!onClick()) {
                        Log.v("Item navigate", "${node.type}/${node.slug}")

                        navController.navigate(
                            "${node.type}/${node.slug}"
                        )
                    }
                }
            }
        },
        onContextMenuClick = {
            openDialog = true
        }
    )

    if (openDialog) {
        NodeContextDialog(
            navController = navController,
            node = node,
            onDismissRequest = {openDialog = false}
        )
    }
}