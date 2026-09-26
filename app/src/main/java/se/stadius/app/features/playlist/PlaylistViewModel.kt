package se.stadius.app.features.episode

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import se.stadius.app.service.StadiusServices
import se.stadius.app.models.*
import se.stadius.app.ui.component.showLoadingToast
import se.stadius.app.ui.component.showResultToast

class PlaylistViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var playlist : MutableLiveData<Playlist> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(false)

    @DelicateCoroutinesApi
    fun toggleFavorite(context : Context) {
        viewModelScope.launch {
            StadiusServices.library(context).toggleFavoriteNode(playlist.value!!.uri)
            GlobalScope.launch(Dispatchers.Main) {
                isFavorite.value = !isFavorite.value!!
                if (isFavorite.value!!) {
                    Toast.makeText(context, "Thanks for saving!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
            }
        }
    }


    fun startShare(context: Context) {
        val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

        // Add data to the intent, the receiving app will decide
        // what to do with it.

        // Add data to the intent, the receiving app will decide
        // what to do with it.
        share.putExtra(Intent.EXTRA_SUBJECT, playlist.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            "https://open.skyloft.nu/playlist/" + playlist.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"))
    }

    fun loadPlaylistById(id: String, context: Context) {
        status.value = 100
        viewModelScope.launch(Dispatchers.Main) {
            refreshPlaylist(id, context)
        }
    }

    /**
     * Reloads the playlist in place, without touching [status] first - unlike
     * [loadPlaylistById], this never flashes the loading shimmer, since the
     * caller (one of the update methods below) already shows its own
     * loading/result toasts and the current playlist stays visible underneath.
     */
    private suspend fun refreshPlaylist(id: String, context: Context) {
        val playlistResult = withContext(dispatcher) {
            StadiusServices.playlist(context).getPlaylist(id)
        }
        if (playlistResult != null) {
            playlist.value = playlistResult
            status.value = 200
        } else {
            status.value = 500
        }
    }

    /**
     * Runs [action] (on [dispatcher]) with a "Updating playlist" spinner toast
     * shown for its duration, reloads the playlist in place, then shows
     * [resultMessage] as a toast - see [refreshPlaylist].
     */
    private fun updateAndRefresh(id: String, context: Context, resultMessage: String, action: suspend () -> Unit) {
        val loadingToast = showLoadingToast(context, "Updating playlist")
        viewModelScope.launch(Dispatchers.Main) {
            withContext(dispatcher) { action() }
            refreshPlaylist(id, context)
            loadingToast.cancel()
            showResultToast(context, resultMessage)
        }
    }

    /** Renames the playlist and/or changes its description, then reloads it. */
    fun updatePlaylist(name: String, description: String, context: Context) {
        val id = playlist.value?.id ?: return
        updateAndRefresh(id, context, "Playlist updated") {
            StadiusServices.playlist(context).updatePlaylist(id, name, description)
        }
    }

    /** Deletes the playlist, then calls [onDeleted] (on the main thread) so the caller can navigate away. */
    fun deletePlaylist(context: Context, onDeleted: () -> Unit) {
        val id = playlist.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.playlist(context).deletePlaylist(id)
            withContext(Dispatchers.Main) {
                onDeleted()
            }
        }
    }

    /** Adds [node] to the end of the playlist, then reloads it. */
    fun addEntry(node: Node, context: Context) {
        val current = playlist.value ?: return
        updateAndRefresh(current.id, context, "Item added") {
            StadiusServices.playlist(context).addNodeToPlaylist(node.uri, current.id, current.entries.size)
        }
    }

    /** Removes the row [entryId] (see [PlaylistEntry.entryId]), then reloads the playlist. */
    fun removeEntry(entryId: String, context: Context) {
        val id = playlist.value?.id ?: return
        updateAndRefresh(id, context, "Item removed") {
            StadiusServices.playlist(context).removeEntryFromPlaylist(id, entryId)
        }
    }

    /** Moves the row [entryId] to [toPosition], then reloads the playlist. */
    fun moveEntry(entryId: String, toPosition: Int, context: Context) {
        val id = playlist.value?.id ?: return
        updateAndRefresh(id, context, "Playlist reordered") {
            StadiusServices.playlist(context).moveEntry(id, entryId, toPosition)
        }
    }

    /** Commits a drag-and-drop reorder: rewrites every row's position to match [orderedEntryIds]. */
    fun reorderEntries(orderedEntryIds: List<String>, context: Context) {
        val id = playlist.value?.id ?: return
        updateAndRefresh(id, context, "Playlist reordered") {
            StadiusServices.playlist(context).reorderEntries(id, orderedEntryIds)
        }
    }
}