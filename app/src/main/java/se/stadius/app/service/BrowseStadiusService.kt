package se.stadius.app.service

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
