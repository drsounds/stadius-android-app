package se.stadius.app.features.add_playlist_entry

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.models.Node
import se.stadius.app.service.PlaylistEntryResolver
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.searchAll
import java.util.Timer
import java.util.TimerTask
import kotlin.concurrent.schedule

/**
 * Backs [AddPlaylistEntryDialog]: search entities across every registered
 * [se.stadius.app.service.BrowseStadiusService] (the Search tab), or resolve
 * a pasted link (the Paste link tab) through [PlaylistEntryResolver] - which
 * tries every [se.stadius.app.deeplink.ServiceProvider] that recognizes the
 * link first, falling back to [se.stadius.app.service.web.WebSkyloftService]
 * for a plain link none of them claims.
 */
class AddPlaylistEntryViewModel : ViewModel() {
    var query: MutableLiveData<String> = MutableLiveData("")
    var searchResults: MutableLiveData<List<Node>> = MutableLiveData(emptyList())
    var isSearching: MutableLiveData<Boolean> = MutableLiveData(false)

    var pastedLink: MutableLiveData<String> = MutableLiveData("")
    var resolvedLinkNode: MutableLiveData<Node?> = MutableLiveData(null)
    var isResolvingLink: MutableLiveData<Boolean> = MutableLiveData(false)
    var linkResolveFailed: MutableLiveData<Boolean> = MutableLiveData(false)

    private var searchTimer: TimerTask? = null
    private var resolveTimer: TimerTask? = null

    fun search(q: String, context: Context) {
        query.value = q
        searchTimer?.cancel()
        if (q.length < 2) {
            searchResults.value = emptyList()
            isSearching.value = false
            return
        }
        isSearching.value = true
        searchTimer = Timer("add-playlist-entry-search", false).schedule(400) {
            viewModelScope.launch {
                val result = StadiusServices.searchAll(context, q, null)
                val nodes = mutableListOf<Node>()
                if (result != null) {
                    nodes += result.shows
                    nodes += result.episodes
                    nodes += result.tracks
                    nodes += result.releases
                    nodes += result.playlists
                    nodes += result.books
                }
                withContext(Dispatchers.Main) {
                    searchResults.value = nodes
                    isSearching.value = false
                }
            }
        }
    }

    fun resolveLink(raw: String, context: Context) {
        pastedLink.value = raw
        resolveTimer?.cancel()
        resolvedLinkNode.value = null
        linkResolveFailed.value = false
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            isResolvingLink.value = false
            return
        }
        isResolvingLink.value = true
        resolveTimer = Timer("add-playlist-entry-link", false).schedule(400) {
            viewModelScope.launch {
                val node = PlaylistEntryResolver.resolve(context, trimmed)
                withContext(Dispatchers.Main) {
                    isResolvingLink.value = false
                    if (node != null) {
                        resolvedLinkNode.value = node
                    } else {
                        linkResolveFailed.value = true
                    }
                }
            }
        }
    }
}
