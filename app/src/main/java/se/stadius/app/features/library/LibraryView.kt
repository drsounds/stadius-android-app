package se.stadius.app.features.library

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.Favorite
import se.stadius.app.models.Episode
import se.stadius.app.models.Hub
import se.stadius.app.models.Playlist
import se.stadius.app.models.WatchHistoryEntry
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.ui.component.LabelText
import androidx.compose.ui.res.stringResource
import se.stadius.app.R

@ExperimentalCoilApi
@ExperimentalFoundationApi
@Composable
fun LibraryView(
    navController : NavController,
    favorites : List<Favorite>,
    playlists: List<Playlist>,
    hubs: List<Hub> = listOf(),
    history: List<WatchHistoryEntry> = listOf(),
    // Space Play's uploaded videos; null hides the "uploads" tab.
    uploads: List<Episode>? = null,
    onFavoriteClicked: (Favorite) -> Unit,
    onSearch: (String) -> Unit,
    status: Int = 100
) {
    val horizontalScrollState = rememberScrollState()
    //var q by remember { mutableStateOf("") }
    val verticalScrollState = rememberScrollState()
    val types = listOfNotNull("playlist", "hub", "episode", "history", if (uploads != null) "uploads" else null)
    //val context = LocalContext.current
    var selectedNodeType by remember {
        mutableStateOf("playlist")
    }
    Column(modifier= Modifier.fillMaxSize(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.size(50.dp))
        /*Box(
            modifier = Modifier.padding(13.dp)
        ) {
            TextField(
                value = q,
                onValueChange = { value ->
                    q = value
                    onSearch(value)
                },
                singleLine = true,
            )
        }
        val itemSize: Dp = LocalConfiguration.current.screenWidthDp.dp / 3*/
        if (status == 100) {
            Box(modifier= Modifier.fillMaxSize(1f)) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
        Column(
            modifier = Modifier
                .verticalScroll(verticalScrollState)
                .fillMaxHeight(1f)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                modifier = Modifier.horizontalScroll(horizontalScrollState).padding(13.dp)
            ) {
                for (subType in types) {
                    if (subType == selectedNodeType) {
                        PrimaryButton(
                            label = subType,
                            onClick = {
                                selectedNodeType = subType
                            }
                        )
                    } else {
                        BorderedButton(
                            label = subType,
                            onClick = {
                                selectedNodeType = subType
                            }
                        )
                    }
                }
            }
            if (selectedNodeType == "playlist") {
                for (item in playlists) {
                    GenericRow(
                        navController = navController,
                        node = item,
                        onClick = {
                            false
                        },
                        position = 0,
                        isExpanded = false
                    )
                }
            }
            if (selectedNodeType == "hub") {
                for (item in hubs) {
                    GenericRow(
                        navController = navController,
                        node = item,
                        type = "hub",
                        onClick = {
                            false
                        },
                        position = 0,
                        isExpanded = false
                    )
                }
            }
            if (selectedNodeType == "episode") {
                for (item in favorites) {
                    if (item.node != null) {
                        GenericRow(
                            navController = navController,
                            node = item.node!!,
                            onClick = {
                                false
                            },
                            position = 0,
                            isExpanded = false
                        )
                    }
                }
            }
            if (selectedNodeType == "history") {
                for (entry in history) {
                    GenericRow(
                        navController = navController,
                        node = entry.toEpisode(),
                        onClick = {
                            false
                        },
                        type = "episode",
                        isVideo = entry.isVideo,
                        isExpanded = false
                    )
                }
            }
            if (selectedNodeType == "uploads") {
                val videos = uploads.orEmpty()
                if (videos.isEmpty() && status != 100) {
                    LabelText(
                        text = stringResource(id = R.string.library_no_uploads),
                        modifier = Modifier.padding(13.dp)
                    )
                }
                for (item in videos) {
                    GenericRow(
                        navController = navController,
                        node = item,
                        onClick = {
                            false
                        },
                        type = "episode",
                        isVideo = true,
                        isExpanded = false
                    )
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// Just enough of an Episode for GenericRow to render and navigate to it.
private fun WatchHistoryEntry.toEpisode(): Episode {
    val episode = Episode()
    episode.uri = uri
    episode.name = name
    episode.type = type.ifEmpty { "episode" }
    episode.slug = slug.ifEmpty { uri.substringAfterLast(":") }
    if (!imageUrl.isNullOrEmpty()) {
        episode.imageUrl = imageUrl
    }
    episode.isVideo = isVideo
    return episode
}
