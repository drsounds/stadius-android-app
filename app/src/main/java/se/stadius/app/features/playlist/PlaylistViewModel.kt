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

class PlaylistViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var playlist : MutableLiveData<Playlist> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(false)
    var isFollowing : MutableLiveData<Boolean> = MutableLiveData(false)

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


    @DelicateCoroutinesApi
    fun toggleFollowing(context : Context) {
        viewModelScope.launch {
            StadiusServices.library(context).toggleFollowNode(playlist.value!!.uri)
            GlobalScope.launch(Dispatchers.Main) {
                isFollowing.value = !isFollowing.value!!
                if (isFollowing.value!!) {
                    Toast.makeText(context, "Thanks for following!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no following this", Toast.LENGTH_LONG)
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

    @DelicateCoroutinesApi
    fun loadPlaylistById(id: String, context: Context) {
        status.value = 100
        viewModelScope.launch(dispatcher) {
            val stadiusService = StadiusServices.playlist(context)
            viewModelScope.launch {
                val playlistResult = stadiusService.getPlaylist(id)
                if (playlistResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        playlist.value = playlistResult
                        status.value = 200
                    }
                } else {
                    status.value = 500
                }
            }
        }
    }

    /** Renames the playlist and/or changes its description, then reloads it. */
    fun updatePlaylist(name: String, description: String, context: Context) {
        val id = playlist.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.playlist(context).updatePlaylist(id, name, description)
            // loadPlaylistById's first line writes to LiveData, which only allows
            // writes from the main thread - hop back before calling it, since this
            // coroutine is still running on `dispatcher` (IO).
            withContext(Dispatchers.Main) {
                loadPlaylistById(id, context)
            }
        }
    }

    /** Deletes the playlist, then calls [onDeleted] (on the main thread) so the caller can navigate away. */
    fun deletePlaylist(context: Context, onDeleted: () -> Unit) {
        val id = playlist.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.playlist(context).deletePlaylist(id)
            GlobalScope.launch(Dispatchers.Main) {
                onDeleted()
            }
        }
    }

    /** Adds [node] to the end of the playlist, then reloads it. */
    fun addEntry(node: Node, context: Context) {
        val current = playlist.value ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.playlist(context).addNodeToPlaylist(node.uri, current.id, current.entries.size)
            withContext(Dispatchers.Main) {
                loadPlaylistById(current.id, context)
            }
        }
    }

    /** Removes the row [entryId] (see [PlaylistEntry.id]), then reloads the playlist. */
    fun removeEntry(entryId: String, context: Context) {
        val id = playlist.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.playlist(context).removeEntryFromPlaylist(id, entryId)
            withContext(Dispatchers.Main) {
                loadPlaylistById(id, context)
            }
        }
    }

    /** Moves the row [entryId] to [toPosition], then reloads the playlist. */
    fun moveEntry(entryId: String, toPosition: Int, context: Context) {
        val id = playlist.value?.id ?: return
        viewModelScope.launch(dispatcher) {
            StadiusServices.playlist(context).moveEntry(id, entryId, toPosition)
            withContext(Dispatchers.Main) {
                loadPlaylistById(id, context)
            }
        }
    }
}