package se.stadius.app.features.playlist

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import kotlinx.coroutines.DelicateCoroutinesApi
import se.stadius.app.features.add_playlist_entry.AddPlaylistEntryDialog
import se.stadius.app.features.episode.PlaylistViewModel
import se.stadius.app.features.player.PlayerViewModel
import se.stadius.app.ui.component.GenericViewShimmer
import kotlin.time.ExperimentalTime

@ExperimentalTime
@DelicateCoroutinesApi
@ExperimentalCoilApi
@ExperimentalAnimationApi
@Composable
fun PlaylistScreen(
    navController: NavController,
    model : PlaylistViewModel = viewModel(),
    playerViewModel: PlayerViewModel = viewModel()
) {
    val playlist by model.playlist.observeAsState()
    val status by model.status.observeAsState()
    val isFavorite by model.isFavorite.observeAsState()
    val isFollowing by model.isFollowing.observeAsState()
    val context = LocalContext.current
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }

    if (status == 200) {
        if (playlist != null) {
            PlaylistView(
                navController,
                playlist = playlist!!,
                isFavorite = isFavorite!!,
                isFollowing = isFollowing!!,
                onPlayButtonClicked = {

                },
                onVibrantColorPaletteGenerated = { palette ->
                },
                onFavoriteButtonClick = {
                    model.toggleFavorite(context)
                },
                onFollowButtonClick = {
                    model.toggleFollowing(context)
                },
                onShareClicked = {
                    model.startShare(context)
                },
                onEditClicked = {
                    showEditDialog = true
                },
                onDeleteClicked = {
                    model.deletePlaylist(context) {
                        navController.popBackStack()
                    }
                },
                onAddItemClicked = {
                    showAddItemDialog = true
                },
                onRemoveEntry = { entry ->
                    model.removeEntry(entry.entryId, context)
                },
                onMoveEntry = { entry, toPosition ->
                    model.moveEntry(entry.entryId, toPosition, context)
                }
            )

            if (showEditDialog) {
                EditPlaylistDialog(
                    playlist = playlist!!,
                    onDismissRequest = { showEditDialog = false },
                    onSaveClicked = { name, description ->
                        model.updatePlaylist(name, description, context)
                    }
                )
            }

            if (showAddItemDialog) {
                AddPlaylistEntryDialog(
                    navController = navController,
                    onDismissRequest = { showAddItemDialog = false },
                    onNodeSelected = { node ->
                        model.addEntry(node, context)
                        showAddItemDialog = false
                    }
                )
            }
        } else {

        }
    } else if (status == 500) {
    } else {
        GenericViewShimmer(customsShimmer = shimmer)
    }
}
