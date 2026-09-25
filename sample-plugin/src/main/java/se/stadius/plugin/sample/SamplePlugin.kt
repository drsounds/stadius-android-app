package se.stadius.plugin.sample

import se.stadius.plugin.sdk.*
import se.stadius.plugin.sdk.model.*

/** Exposes [SamplePlugin] to Stadius (see AndroidManifest.xml). */
class SamplePluginService : StadiusPluginService() {
    override fun createPlugin(): StadiusPlugin = SamplePlugin()
}

/** A minimal Stadius plugin contributing one service and one feature. */
class SamplePlugin : StadiusPlugin() {
    override val id = "sample"
    override val name = "Sample plugin"

    override fun onActivate(context: StadiusPluginContext) {
        context.registerService(SampleRadioService())
        context.registerFeature(SampleFeature())
    }
}

/**
 * A quick link to the plugin's own show, shown in Stadius' Settings. The
 * URI is built the same way Stadius itself builds one for a service's
 * content: spacify:service:<service id>:<type>:<id>.
 */
class SampleFeature : PluginFeature {
    override val id = "sample-links"
    override val name = "Sample Radio"
    override val navEntries = listOf(
        PluginNavEntry(label = "Open Sample Radio", uri = "spacify:service:sampleradio:show:sample-show")
    )
}

/**
 * A tiny, hard-coded catalogue: one show with one season of three audio
 * episodes. Shows up in Stadius' search (try "sample"), and demonstrates
 * signing in with a username and password (any username, password "stadius").
 */
class SampleRadioService : PluginShowService, PluginBrowseService {
    override val id = "sampleradio"
    override val name = "Sample Radio"
    override val authMethod = PluginAuthMethod.PASSWORD

    private var user: PluginUser? = null

    override suspend fun login(username: String, password: String): Boolean {
        if (password != "stadius") return false
        user = PluginUser(id = username, username = username)
        return true
    }

    override suspend fun logout() {
        user = null
    }

    override suspend fun getCurrentUser(): PluginUser? = user

    // SoundHelix' freely usable example tracks, standing in for episodes.
    private val episodes = (1..3).map { number ->
        PluginEpisode(
            id = "episode-$number",
            name = "Episode $number",
            description = "Sample episode number $number.",
            number = number,
            durationSeconds = 360,
            mediaUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-$number.mp3",
            mediaType = "audio/mpeg"
        )
    }

    private val showInfo = PluginShow(
        id = "sample-show",
        name = "Sample Radio",
        description = "A show provided by the Stadius sample plugin."
    )

    private val season = PluginSeason(
        id = "sample-season-1",
        name = "Season 1",
        number = 1,
        show = showInfo,
        episodes = episodes
    )

    private val show = showInfo.copy(seasons = listOf(season))

    override suspend fun getShow(id: String): PluginShow? = show.takeIf { id == show.id }

    override suspend fun getSeason(id: String): PluginSeason? = season.takeIf { id == season.id }

    override suspend fun getEpisode(id: String): PluginEpisode? =
        episodes.firstOrNull { it.id == id }?.copy(show = show, season = season.copy(episodes = emptyList()))

    override suspend fun getHub(id: String): PluginHub = PluginHub(
        id = id,
        name = "Sample Radio",
        items = listOf(PluginHubItem(type = "show", id = show.id, name = show.name, description = show.description))
    )

    override suspend fun search(q: String, type: String?): PluginSearchResult {
        val query = q.trim().lowercase()
        val matches = { text: String -> text.lowercase().contains(query) }
        return PluginSearchResult(
            shows = if (type == null || type == "show") listOf(showInfo).filter { matches(it.name) || matches(it.description) } else emptyList(),
            episodes = if (type == null || type == "episode") episodes.filter { matches(it.name) || matches(it.description) } else emptyList()
        )
    }
}
