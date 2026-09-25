package se.stadius.app.features.playlist


import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.Playlist
import se.stadius.app.models.PlaylistEntry
import se.stadius.app.ui.component.*
import kotlin.time.ExperimentalTime

@ExperimentalTime
@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@ExperimentalAnimationApi
@Composable
fun PlaylistView(
    navController : NavController,
    playlist: Playlist,
    onPlayButtonClicked: () -> Unit,
    onFavoriteButtonClick: () -> Unit,
    isFavorite: Boolean,
    onFollowButtonClick: () -> Unit,
    isFollowing: Boolean,
    onShareClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    onAddItemClicked: () -> Unit,
    onRemoveEntry: (PlaylistEntry) -> Unit,
    onMoveEntry: (PlaylistEntry, Int) -> Unit,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit
) {
    val verticalScrollState = rememberScrollState()
    val context = LocalContext.current
    var imageUrl : String? = playlist.imageUrl
    var headerImageUrl: String? = playlist.headerImageUrl
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (playlist.isVideo) {
        headerImageUrl = imageUrl
        imageUrl = null
    }
    GenericView(
        color = playlist.color,
        height = 28f,
        headerImageUrl = headerImageUrl,
        imageUrl = imageUrl,
        colorScheme = null,
        onVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        },
        onShareClicked = {
             onShareClicked()
        },
        onBackClicked = {
            navController.popBackStack()
        },
        isDarkTheme = true
    ) {
        var i: Long = 0;
        Column(
            modifier = Modifier.padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
             AnimatedComponent(0) {
                Row {
                    LabelText(
                        text = playlist.name,
                        modifier = Modifier.padding(13.dp),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            AnimatedComponent(0) {
                HtmlText(
                    html = playlist.description,
                    color = getForegroundColor(),
                    modifier = Modifier.padding(13.dp)
                )
            }
            Row(
                modifier = Modifier.padding(13.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FavoriteButton(
                    isFavorite = isFavorite,
                    onClick = onFavoriteButtonClick,
                    modifier = Modifier.weight(1f)
                )
                FollowButton(
                    isFollowing = isFollowing,
                    onClick = onFollowButtonClick,
                    modifier = Modifier.weight(1f)
                )
                ShareButton(
                    onClick = onShareClicked,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.padding(horizontal = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BorderedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onAddItemClicked
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.add_circle),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.add_item)
                    )
                    Text(stringResource(id = R.string.add_item), color = getForegroundColor())
                }
                BorderedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onEditClicked
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.edit_playlist)
                    )
                    Text(stringResource(id = R.string.edit_playlist), color = getForegroundColor())
                }
                BorderedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { showDeleteConfirm = true }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_remove),
                        tint = MaterialTheme.colorScheme.error,
                        contentDescription = stringResource(id = R.string.delete_playlist)
                    )
                    Text(stringResource(id = R.string.delete_playlist), color = MaterialTheme.colorScheme.error)
                }
            }
            AnimatedComponent(0) {
                Row(modifier = Modifier.padding(13.dp)) {
                    Column {
                        LabelText(
                            text = stringResource(R.string.published),
                            modifier = Modifier.padding(0.dp),
                            color = getForegroundColor().copy(0.8f)
                        )
                        DateDisplay(date = playlist.published, color = getForegroundColor())
                    }
                }
            }
            if (playlist.entries.isEmpty()) {
                 LabelText(text = stringResource(id = R.string.empty_playlist))
            }

            playlist.entries.forEachIndexed { index, playlistEntry ->
                if (playlistEntry.node != null) {
                    val node = playlistEntry.node!!
                    AnimatedComponent(i * 10) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GenericRow(
                                modifier = Modifier.weight(1f),
                                navController = navController,
                                node = node,
                                onClick = { false },
                                type = "episode",
                                isExpanded = true
                            )
                            IconButton(
                                onClick = { onMoveEntry(playlistEntry, index - 1) },
                                enabled = index > 0
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_up),
                                    tint = getForegroundColor(),
                                    contentDescription = stringResource(id = R.string.move_up)
                                )
                            }
                            IconButton(
                                onClick = { onMoveEntry(playlistEntry, index + 1) },
                                enabled = index < playlist.entries.size - 1
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_down),
                                    tint = getForegroundColor(),
                                    contentDescription = stringResource(id = R.string.move_down)
                                )
                            }
                            IconButton(onClick = { onRemoveEntry(playlistEntry) }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_remove),
                                    tint = MaterialTheme.colorScheme.error,
                                    contentDescription = stringResource(id = R.string.remove)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(id = R.string.delete_playlist)) },
            text = { Text(stringResource(id = R.string.delete_playlist_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteClicked()
                }) { Text(stringResource(id = R.string.delete_playlist)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(stringResource(id = R.string.cancel)) }
            }
        )
    }
}
