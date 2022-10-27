package se.stadius.app.features.add_to_playlist

import GenericDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import getBackgroundColor
import getForegroundColor
import se.stadius.app.models.Node
import se.stadius.app.models.Playlist
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.PrimaryButton

@Composable
fun AddToPlaylistView(
    navController: NavController,
    node: Node,
    isLoadingPlaylists: Boolean = true,
    onDismissRequest: (Playlist?) -> Unit,
    onAddToNewPlaylistClicked: () -> Unit,
    playlists: List<Playlist>?,
    onPlaylistClicked: (Playlist) -> Unit
) {
    val verticalScrollState = rememberScrollState()
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)

    GenericDialog(onDismissRequest = {
        onDismissRequest(null)
    }) {
        Column(
            modifier = Modifier
                .verticalScroll(verticalScrollState)
                .heightIn(0.dp, 300.dp)
        ) {
            PrimaryButton(
                label = "Add to new playlist",
                onClick = onAddToNewPlaylistClicked
            )
            if (isLoadingPlaylists) {
                Column( modifier = Modifier.shimmer(customShimmer = shimmer), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Box(
                        modifier = Modifier
                            .shimmer()
                            .background(contentColorFor(getBackgroundColor()))
                            .height(50.dp)
                    )
                    Box(
                        modifier = Modifier
                            .shimmer()
                            .background(contentColorFor(getBackgroundColor()))
                            .height(50.dp)
                    )
                    Box(
                        modifier = Modifier
                            .shimmer()
                            .background(getBackgroundColor())
                            .height(50.dp)
                    )
                }
            }
            if (playlists != null) {
                for (playlist in playlists) {
                    GenericRow(
                        navController = navController,
                        node = playlist,
                        onClick = {
                            onPlaylistClicked(playlist)
                            onDismissRequest(playlist)
                            true
                        }
                    )
                }
            }
        }
    }

}