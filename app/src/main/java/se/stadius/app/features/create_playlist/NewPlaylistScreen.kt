package se.stadius.app.features.create_playlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

/**
 * The destination the bottom nav's create menu (NavigationItem.Create)
 * opens for "Create playlist": reuses [CreatePlaylistView], but - unlike
 * [CreatePlaylistScreen], which dismisses back into whatever screen opened
 * it as a dialog (see [se.stadius.app.features.add_to_playlist.AddToPlaylistScreen])
 * - takes you to the new playlist once it's created, per the create flow's
 * "create a playlist, then go set its name/description/contents" shape.
 */
@Composable
fun NewPlaylistScreen(
    navController: NavController,
    model: CreatePlaylistViewModel = viewModel()
) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val playlist by model.playlist.observeAsState()

    LaunchedEffect(status) {
        if (status == 200 && playlist != null) {
            navController.navigate("playlist/${playlist!!.slug}") {
                popUpTo("create_playlist") { inclusive = true }
            }
        }
    }

    CreatePlaylistView(
        navController = navController,
        node = null,
        onCreatePlaylistClicked = { _, name, description ->
            model.createPlaylist(null, name, description, context)
        },
        onDismissRequest = {
            navController.popBackStack()
        }
    )
}
