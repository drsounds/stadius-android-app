package se.stadius.app.features.add_to_playlist

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import se.stadius.app.models.Node
import se.stadius.app.models.Playlist
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.SecondaryButton

@Composable
fun AddToPlaylistView(
    navController: NavController,
    node: Node,
    onDismissRequest: (Playlist?) -> Unit,
    onAddToNewPlaylistClicked: () -> Unit,
    playlists: List<Playlist>?,
    onPlaylistClicked: (Playlist) -> Unit
) {
    Dialog(onDismissRequest = {
        onDismissRequest(null)
    }) {
        Column {
            SecondaryButton(
                label = "Add to new playlist",
                onClick = onAddToNewPlaylistClicked
            )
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