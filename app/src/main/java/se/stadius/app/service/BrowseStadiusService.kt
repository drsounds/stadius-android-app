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
