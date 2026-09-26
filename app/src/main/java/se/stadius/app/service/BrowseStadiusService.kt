package se.stadius.app.service

import android.content.Context
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import se.stadius.app.models.*

/**
 * Content curation and discovery: the browse hubs, categories and search.
 */
interface BrowseStadiusService : StadiusService {
    suspend fun getHub(id: String): Hub?
    suspend fun search(q: String, type: String?): SearchResult?

    // Optional: not every service curates its content into categories.
    suspend fun getCategory(id: String): Category? = null
    suspend fun getCategories(): List<Category>? = emptyList()

    // Optional: named hubs the signed-in user owns, storage-backed rather
    // than curated (see se.stadius.app.service.firestore.FirebaseStadiusService,
    // the only implementation that keeps hubs of its own today - split out
    // as default no-ops here, the same way PlaylistStadiusService's CRUD
    // isn't forced on every browse source), so getHub/search stay the only
    // methods a purely curated service (YouTube, Skyloft...) has to implement.
    suspend fun getOwnHubs(): List<Hub>? = null
    suspend fun createHub(name: String, description: String): Hub? = null
    suspend fun updateHub(hubId: String, name: String, description: String): Hub? = null
    suspend fun deleteHub(hubId: String): Hub? = null

    /** Adds a portable content reference (see [se.stadius.app.models.HubEntry.uri]) to the hub. */
    suspend fun addNodeToHub(uri: String, hubId: String, pos: Int): HubEntry? = null

    /** Removes the row [entryId] (see [se.stadius.app.models.HubEntry.entryId]) from the hub. */
    suspend fun removeEntryFromHub(hubId: String, entryId: String): Boolean = false

    /** Rewrites every row's position to match [orderedEntryIds], in one operation. */
    suspend fun reorderHubEntries(hubId: String, orderedEntryIds: List<String>): Boolean = false

    /**
     * Replaces the hub's [se.stadius.app.models.Hub.sections] wholesale: the
     * caller edits the section/block tree client-side (add/edit/delete/reorder
     * a section, or a block nested one level inside one) and saves it in a
     * single call, rather than a create/update/delete/reorder method per node
     * as [PlaylistStadiusService]/the entry methods above do for a flat list -
     * simpler for a small tree whose shape (which nodes have children, how
     * deep) varies per hub.
     */
    suspend fun updateHubSections(hubId: String, sections: List<CanvasObject>): Boolean = false
}

/**
 * Searches every enabled [BrowseStadiusService] at once (the default one,
 * plugins...) and merges their results, in registration order. Returns null
 * if none of them returned anything.
 */
suspend fun StadiusServices.searchAll(context: Context, q: String, type: String?): SearchResult? = coroutineScope {
    val results = all<BrowseStadiusService>(context)
        .map { service ->
            async {
                try {
                    service.search(q, type)
                } catch (e: Exception) {
                    null
                }
            }
        }
        .awaitAll()
        .filterNotNull()
    if (results.isEmpty()) return@coroutineScope null
    SearchResult().apply {
        this.q = q
        for (result in results) {
            shows.addAll(result.shows)
            episodes.addAll(result.episodes)
            books.addAll(result.books)
            publishers.addAll(result.publishers)
            segments.addAll(result.segments)
            categories.addAll(result.categories)
            playlists.addAll(result.playlists)
            tracks.addAll(result.tracks)
            releases.addAll(result.releases)
        }
    }
}
