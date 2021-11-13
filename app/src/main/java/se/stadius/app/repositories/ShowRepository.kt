package se.stadius.app.repositories

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.stadius.app.models.Show
import se.stadius.app.service.RSSFeedService

class ShowRepository @Inject constructor(
    private val showDAO: ShowDAO
) {
    suspend fun getShowById(id: String) = showDAO.getShowById(id)
}