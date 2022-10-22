package se.stadius.app.features.create_playlist

import android.app.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import se.stadius.app.features.create_playlist.CreatePlaylistViewModel
import se.stadius.app.models.Node
import se.stadius.app.models.Playlist
import se.stadius.app.models.PlaylistEntry

@Composable
fun CreatePlaylistScreen(
    navController: NavController,
    node: Node? = null,
    onDismissRequest: (Playlist?, PlaylistEntry?) -> Unit,
    model: CreatePlaylistViewModel = viewModel()
) {
    val context = LocalContext.current
    val playlist by model.playlist.observeAsState()
    CreatePlaylistView(
        navController = navController,
        onDismissRequest = {
            onDismissRequest(playlist, null)
        },onCreatePlaylistClicked = {
            subNode, name, description ->
            model.createPlaylist(subNode, name, description, context)
            onDismissRequest(playlist, null)
        },
        node = node
        )
    }
}