package se.stadius.app.features.add_to_playlist



import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import se.stadius.app.features.add_to_playlist.AddToPlaylistView
import se.stadius.app.features.add_to_playlist.AddToPlaylistViewModel
import se.stadius.app.features.create_playlist.CreatePlaylistScreen
import se.stadius.app.models.Node
import se.stadius.app.models.Playlist
import se.stadius.app.models.PlaylistEntry

@Composable
fun AddToPlaylistScreen(
    navController: NavController,
    onDismissRequest: (Playlist?, PlaylistEntry?) -> Unit,
    node: Node,
    model: AddToPlaylistViewModel = viewModel()
) {
    val playlists by model.playlists.observeAsState()
    var showAddToNewPlaylistDialog by remember {
        mutableStateOf(false)
    }
    val context = LocalContext.current

    AddToPlaylistView(
        navController = navController,
        onDismissRequest = {
            playlist  ->
            onDismissRequest(playlist, null)
        },
        playlists=playlists,
        onAddToNewPlaylistClicked = {
            showAddToNewPlaylistDialog = true
        },
        onPlaylistClicked = {
                playlist ->
            model.addNodeToPlaylist(node.uri!!, playlist.id, context)
        },
        node=node
    )
    if (showAddToNewPlaylistDialog) {
        CreatePlaylistScreen(
            navController = navController,
            node = node ,
            onDismissRequest = {
                playlist, playlistEntry ->
                showAddToNewPlaylistDialog = false;
                onDismissRequest(playlist, playlistEntry)
            }
        )
    }

}