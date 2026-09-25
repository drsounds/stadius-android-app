package se.stadius.app.plugin.remote

import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.models.*
import se.stadius.app.service.User
import se.stadius.plugin.sdk.model.*
import java.util.Date

/**
 * Maps a plugin's content (plugin SDK models) onto the app's models. Items
 * link to themselves with a deep link naming the plugin service
 * ([serviceId]), so opening one loads it from that service again.
 *
 * Lists are read defensively: the models arrive as JSON, and Gson leaves a
 * missing list null even where Kotlin says it can't be.
 */
internal class PluginModelMapper(private val serviceId: String) {
    private fun linkUri(type: String, id: String) = DeepLink(serviceId, type, id).uri

    fun mapUser(user: PluginUser): User = User(
        id = user.id,
        slug = user.id,
        username = user.username,
        imageUrl = user.imageUrl ?: ""
    )

    fun mapShow(plugin: PluginShow): Show {
        val show = Show()
        show.id = plugin.id
        show.slug = plugin.id
        show.name = plugin.name
        show.description = plugin.description ?: ""
        show.type = "show"
        show.isVideo = plugin.isVideo
        plugin.imageUrl?.let { show.imageUrl = it }
        plugin.url?.let { show.url = it }
        show.uri = linkUri(DeepLinks.TYPE_SHOW, plugin.id)
        show.seasons = (plugin.seasons ?: emptyList()).mapIndexed { index, season ->
            mapSeason(season, show, index)
        }.toMutableList()
        return show
    }

    fun mapSeason(plugin: PluginSeason, show: Show? = plugin.show?.let { mapShow(it) }, index: Int = 0): Season {
        val season = Season()
        season.id = plugin.id
        season.slug = plugin.id
        season.name = plugin.name
        season.description = plugin.description ?: ""
        season.type = "season"
        season.number = if (plugin.number > 0) plugin.number else index + 1
        plugin.imageUrl?.let { season.imageUrl = it }
        plugin.url?.let { season.url = it }
        season.uri = linkUri(DeepLinks.TYPE_SEASON, plugin.id)
        if (show != null) {
            season.show = show
        }
        season.episodes = (plugin.episodes ?: emptyList()).mapIndexed { episodeIndex, episode ->
            mapEpisode(episode, season, show, episodeIndex)
        }.toMutableList()
        return season
    }

    fun mapEpisode(
        plugin: PluginEpisode,
        season: Season? = null,
        show: Show? = season?.show ?: plugin.show?.let { mapShow(it) },
        index: Int = 0
    ): Episode {
        val episode = Episode()
        episode.id = plugin.id
        episode.slug = plugin.id
        episode.name = plugin.name
        episode.description = plugin.description ?: ""
        episode.type = "episode"
        episode.isVideo = plugin.isVideo
        episode.number = if (plugin.number > 0) plugin.number else index + 1
        plugin.imageUrl?.let { episode.imageUrl = it }
        plugin.url?.let { episode.url = it }
        episode.uri = linkUri(DeepLinks.TYPE_EPISODE, plugin.id)
        episode.duration = plugin.durationSeconds
        plugin.publishedAt?.let { episode.published = Date(it) }

        val mediaUrl = plugin.mediaUrl
        if (mediaUrl != null) {
            val enclosure = Enclosure()
            enclosure.id = plugin.id
            enclosure.slug = plugin.id
            enclosure.type = "enclosure"
            enclosure.contentType = plugin.mediaType ?: if (plugin.isVideo) "video/mp4" else "audio/mpeg"
            enclosure.url = mediaUrl
            episode.enclosure = enclosure
            episode.enclosures = mutableListOf(enclosure)
        }

        if (show != null) {
            episode.show = show
        }
        val episodeSeason = season ?: plugin.season?.let { mapSeason(it, show) }
        if (episodeSeason != null) {
            episode.season = episodeSeason
        }
        return episode
    }

    fun mapHub(plugin: PluginHub): Hub {
        val hub = Hub()
        hub.id = plugin.id
        hub.name = plugin.name
        hub.description = plugin.description ?: ""
        hub.canvasObjectType = "carousel"
        hub.objects = (plugin.items ?: emptyList()).map { item ->
            CanvasObject().apply {
                canvasObjectType = "blurb"
                name = item.name
                description = item.description ?: ""
                item.imageUrl?.let { imageUrl = it }
                uri = linkUri(item.type, item.id)
            }
        }.toMutableList()
        return hub
    }

    fun mapSearchResult(plugin: PluginSearchResult, q: String): SearchResult {
        val result = SearchResult()
        result.q = q
        result.shows = (plugin.shows ?: emptyList()).map { mapShow(it) }.toMutableList()
        result.episodes = (plugin.episodes ?: emptyList()).map { mapEpisode(it) }.toMutableList()
        return result
    }
}
