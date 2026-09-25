package se.stadius.app.deeplink

import se.stadius.app.service.YouTubeStadiusService
import java.net.URI
import java.util.concurrent.CopyOnWriteArrayList

/**
 * A content provider ("stadius service") the app can browse and deep link
 * into, addressed as /service/<id>/... in deep links (see [DeepLink]).
 *
 * [id] is also the id of the StadiusService that loads the provider's
 * content, so a deep link's provider resolves straight to it through
 * StadiusServices (e.g. StadiusServices.show(context, link.provider)).
 */
interface ServiceProvider {
    /** Lower-case id used in deep links, e.g. "youtube". */
    val id: String

    /** Human readable name, e.g. "YouTube". */
    val name: String

    /**
     * Maps a link on the provider's own site (e.g. a YouTube watch URL) to a
     * deep link, or returns null if [url] isn't one of this provider's links.
     */
    fun parseOriginalUrl(url: URI): DeepLink?

    /** The provider's own link to [link], if it has one. */
    fun originalUrl(link: DeepLink): String?
}

object ServiceProviders {
    private val builtin: List<ServiceProvider> = listOf(YouTubeServiceProvider)

    // Added by plugins at runtime (see PluginContext.registerServiceProvider).
    private val registered = CopyOnWriteArrayList<ServiceProvider>()

    val all: List<ServiceProvider> get() = builtin + registered

    val default: ServiceProvider = YouTubeServiceProvider

    /** Adds [provider], so deep links to its id resolve. Its id must be new. */
    fun register(provider: ServiceProvider) {
        check(get(provider.id) == null) { "A service provider with id ${provider.id} is already registered" }
        registered.add(provider)
    }

    fun unregister(provider: ServiceProvider) {
        registered.remove(provider)
    }

    fun get(id: String?): ServiceProvider? = all.firstOrNull { it.id.equals(id, ignoreCase = true) }
}

/**
 * YouTube: a channel is a show, a playlist is a season and a video is an
 * episode (see YouTubeStadiusService).
 */
object YouTubeServiceProvider : ServiceProvider {
    override val id = YouTubeStadiusService.ID
    override val name = "YouTube"

    private val hosts = setOf(
        "youtube.com",
        "www.youtube.com",
        "m.youtube.com",
        "music.youtube.com",
        "youtube-nocookie.com",
        "www.youtube-nocookie.com",
        "youtu.be",
        "www.youtu.be"
    )

    /** Path prefixes whose next segment is a video id, e.g. /shorts/<id>. */
    private val videoPathPrefixes = setOf("shorts", "live", "embed", "v", "e")

    override fun parseOriginalUrl(url: URI): DeepLink? {
        val host = url.host?.lowercase() ?: return null
        if (host !in hosts) return null
        val segments = DeepLinks.pathSegments(url)
        val first = segments.getOrNull(0)
        val second = segments.getOrNull(1)

        if (host.endsWith("youtu.be")) {
            return first?.let { link(DeepLinks.TYPE_EPISODE, it) }
        }
        return when {
            first == "watch" -> DeepLinks.queryParameter(url, "v")?.let { link(DeepLinks.TYPE_EPISODE, it) }
            first in videoPathPrefixes && second != null -> link(DeepLinks.TYPE_EPISODE, second)
            first == "playlist" -> DeepLinks.queryParameter(url, "list")?.let { link(DeepLinks.TYPE_SEASON, it) }
            first == "channel" && second != null -> link(DeepLinks.TYPE_SHOW, second)
            first != null && first.startsWith("@") && first.length > 1 -> link(DeepLinks.TYPE_SHOW, first)
            // Legacy custom (/c/<name>) and username (/user/<name>) URLs: most
            // of these channels have since claimed the same name as a handle.
            (first == "c" || first == "user") && second != null -> link(DeepLinks.TYPE_SHOW, "@$second")
            else -> null
        }
    }

    override fun originalUrl(link: DeepLink): String? = when (link.type) {
        DeepLinks.TYPE_EPISODE -> "https://www.youtube.com/watch?v=${link.id}"
        DeepLinks.TYPE_SEASON -> "https://www.youtube.com/playlist?list=${link.id}"
        DeepLinks.TYPE_SHOW ->
            if (link.id.startsWith("@")) "https://www.youtube.com/${link.id}"
            else "https://www.youtube.com/channel/${link.id}"
        else -> null
    }

    private fun link(type: String, id: String) = DeepLink(this.id, type, id)
}
