package se.stadius.app.features.playlist


import GenericDialog
import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import getAccentColor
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
    onShareClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    onAddItemClicked: () -> Unit,
    onRemoveEntry: (PlaylistEntry) -> Unit,
    onReorderCommitted: (List<PlaylistEntry>) -> Unit,
    onVibrantColorPaletteGenerated: (Palette?) -> Unit
) {
    val verticalScrollState = rememberScrollState()
    val context = LocalContext.current
    var imageUrl : String? = playlist.imageUrl
    var headerImageUrl: String? = playlist.headerImageUrl
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var menuEntry by remember { mutableStateOf<PlaylistEntry?>(null) }
    var reorderMode by remember { mutableStateOf(false) }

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
                modifier = Modifier.padding(horizontal = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onFavoriteButtonClick) {
                    Icon(
                        painter = painterResource(
                            id = if (isFavorite) R.drawable.favorite_fill else R.drawable.favorite
                        ),
                        tint = if (isFavorite) getAccentColor() else getForegroundColor(),
                        contentDescription = stringResource(id = R.string.favorite)
                    )
                }
                IconButton(onClick = onShareClicked) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_share),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.share)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onAddItemClicked) {
                    Icon(
                        painter = painterResource(id = R.drawable.add_circle),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.add_item)
                    )
                }
                IconButton(onClick = onEditClicked) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(id = R.string.edit_playlist)
                    )
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_remove),
                        tint = MaterialTheme.colorScheme.error,
                        contentDescription = stringResource(id = R.string.delete_playlist)
                    )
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

            if (reorderMode) {
                ReorderablePlaylistRows(
                    entries = playlist.entries,
                    onDone = { newOrder ->
                        reorderMode = false
                        onReorderCommitted(newOrder)
                    }
                )
            } else {
                for (playlistEntry in playlist.entries) {
                    if (playlistEntry.node != null) {
                        val node = playlistEntry.node!!
                        AnimatedComponent(i * 10) {
                            GenericRow(
                                navController = navController,
                                node = node,
                                onClick = { false },
                                type = "episode",
                                isExpanded = true,
                                showContextMenuButton = false,
                                onLongClick = { menuEntry = playlistEntry }
                            )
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

    menuEntry?.let { entry ->
        PlaylistEntryMenu(
            onDismissRequest = { menuEntry = null },
            onReorderClicked = {
                menuEntry = null
                reorderMode = true
            },
            onRemoveClicked = {
                menuEntry = null
                onRemoveEntry(entry)
            }
        )
    }
}

/** The menu a long-press on a playlist row opens, replacing the old per-row move/remove icons. */
@Composable
private fun PlaylistEntryMenu(
    onDismissRequest: () -> Unit,
    onReorderClicked: () -> Unit,
    onRemoveClicked: () -> Unit
) {
    GenericDialog(onDismissRequest = onDismissRequest) {
        Column {
            ButtonRow(onClick = onReorderClicked, label = stringResource(id = R.string.reorder_rows))
            ButtonRow(onClick = onRemoveClicked, label = stringResource(id = R.string.remove_from_playlist))
        }
    }
}

/**
 * The playlist's rows in reorder mode: a plain, fixed-height list (rather
 * than [GenericRow], whose height varies with content) so drag distance can
 * be compared against a known row height. Dragging a row's handle swaps it
 * past a neighbor once the drag crosses half that neighbor's height: the
 * same "push past halfway" feel as Spotify/Apple Music playlist reordering.
 * Nothing is written until [onDone] - see [PlaylistViewModel.reorderEntries] -
 * so a mid-drag swap never costs a network round trip.
 */
@ExperimentalCoilApi
@Composable
private fun ReorderablePlaylistRows(
    entries: List<PlaylistEntry>,
    onDone: (List<PlaylistEntry>) -> Unit
) {
    var order by remember(entries) { mutableStateOf(entries) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }
    val rowHeight = 64.dp
    val rowHeightPx = with(LocalDensity.current) { rowHeight.toPx() }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabelText(
                text = stringResource(id = R.string.reorder_rows),
                fontWeight = FontWeight.Bold,
                color = getForegroundColor()
            )
            IconButton(onClick = { onDone(order) }) {
                Icon(
                    painter = painterResource(id = R.drawable.check),
                    tint = getAccentColor(),
                    contentDescription = stringResource(id = R.string.done)
                )
            }
        }
        for (entry in order) {
            val node = entry.node ?: continue
            val isDragging = entry.entryId == draggingId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .graphicsLayer { translationY = if (isDragging) dragOffset else 0f }
                    .zIndex(if (isDragging) 1f else 0f)
                    .padding(horizontal = 13.dp),
                horizontalArrangement = Arrangement.spacedBy(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(48.dp)) {
                    WebImage(node.imageUrl, modifier = Modifier.fillMaxSize())
                }
                LabelText(
                    text = node.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = getForegroundColor(),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_drag_handle),
                    contentDescription = stringResource(id = R.string.reorder),
                    tint = getForegroundColor(),
                    modifier = Modifier
                        .size(24.dp)
                        .pointerInput(entry.entryId) {
                            detectDragGestures(
                                onDragStart = {
                                    draggingId = entry.entryId
                                    dragOffset = 0f
                                },
                                onDragEnd = {
                                    draggingId = null
                                    dragOffset = 0f
                                },
                                onDragCancel = {
                                    draggingId = null
                                    dragOffset = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val currentIndex = order.indexOfFirst { it.entryId == entry.entryId }
                                    if (currentIndex != -1) {
                                        dragOffset += dragAmount.y
                                        if (dragOffset > rowHeightPx / 2 && currentIndex < order.size - 1) {
                                            order = order.toMutableList().apply {
                                                add(currentIndex + 1, removeAt(currentIndex))
                                            }
                                            dragOffset -= rowHeightPx
                                        } else if (dragOffset < -rowHeightPx / 2 && currentIndex > 0) {
                                            order = order.toMutableList().apply {
                                                add(currentIndex - 1, removeAt(currentIndex))
                                            }
                                            dragOffset += rowHeightPx
                                        }
                                    }
                                }
                            )
                        }
                )
            }
        }
    }
}
