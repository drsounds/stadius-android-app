package se.stadius.app.deeplink

import se.stadius.app.BuildConfig
import se.stadius.app.service.SpacifyStadiusService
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

    /** The link to share for [link], when it isn't the app's open.spacify.se deep link. */
    fun shareUrl(link: DeepLink): String? = null
}

object ServiceProviders {
    // The flavor's own content provider (see BuildConfig.CONTENT_SERVICE_ID):
    // Stadius parses YouTube links, Space Play Spacify's.
    private val builtin: List<ServiceProvider> =
        if (BuildConfig.CONTENT_SERVICE_ID == SpacifyStadiusService.ID) listOf(SpacifyServiceProvider)
        else listOf(YouTubeServiceProvider)

    // Added by plugins at runtime (see PluginContext.registerServiceProvider).
    private val registered = CopyOnWriteArrayList<ServiceProvider>()

    val all: List<ServiceProvider> get() = builtin + registered

    val default: ServiceProvider = builtin.first()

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

/**
 * Spacify (Space Play): a show, season or episode on Spacify's CMS, by its
 * public address on app.spacify.se - /show/<key>, /episode/<key>,
 * /season/<key> and /video/<key> (a standalone video, an episode of
 * SpacifyStadiusService's virtual "Videos" show), or the Play pages
 * /play/shows/<key>, /play/episodes/<key> and /play/videos/<key>, on
 * app.spacify.se or Spacify Play's own site, play.spacify.se. A key is the
 * entity's uuid, slug or identifier.
 *
 * Shows, episodes and videos are shared (and opened in the app from) their
 * Play page on play.spacify.se, e.g. https://play.spacify.se/play/videos/<key>.
 */
object SpacifyServiceProvider : ServiceProvider {
    override val id = SpacifyStadiusService.ID
    override val name = "Spacify"

    /** Spacify Play's site: the address shows, episodes and videos are shared with. */
    const val PLAY_HOST = "play.spacify.se"

    private val hosts = setOf(PLAY_HOST, "app.spacify.se", "spacify.se", "www.spacify.se")

    /** The Play page of a video ([key]: its uuid or slug), https://play.spacify.se/play/videos/<key>. */
    fun videoUrl(key: String): String = "https://$PLAY_HOST/play/videos/${encodePathSegment(key)}"

    /** An episode's page on Spacify Play's site, by its slug or id. */
    fun episodeUrl(key: String): String = "https://$PLAY_HOST/play/episodes/${encodePathSegment(key)}"

    /** A vertical's feed page on Spacify Play's site ([key]: its slug or id), https://play.spacify.se/play/verticals/<key>. */
    fun verticalUrl(key: String): String = "https://$PLAY_HOST/play/verticals/${encodePathSegment(key)}"

    /**
     * The vertical a link names - https://play.spacify.se/play/verticals/<key> (also on
     * app.spacify.se, and the public /vertical/<key>) - or null. VerticalFeedActivity opens those.
     */
    fun verticalKey(url: String?): String? {
        val uri = url?.let { DeepLinks.parseWebUri(it.trim()) } ?: return null
        if (uri.host?.lowercase() !in hosts) return null
        val segments = DeepLinks.pathSegments(uri).let { if (it.firstOrNull() == "play") it.drop(1) else it }
        if (segments.size != 2 || segments[0] !in setOf("vertical", "verticals")) return null
        return segments[1].takeIf { it.isNotBlank() && it.matches(Regex("^[A-Za-z0-9_-]+$")) }
    }

    /** True if [url] is a page on Spacify Play's site. */
    fun isPlayUrl(url: String?): Boolean =
        url != null && (url.startsWith("https://$PLAY_HOST/") || url.startsWith("http://$PLAY_HOST/"))

    override fun parseOriginalUrl(url: URI): DeepLink? {
        val host = url.host?.lowercase() ?: return null
        if (host !in hosts) return null
        val segments = DeepLinks.pathSegments(url).let { if (it.firstOrNull() == "play") it.drop(1) else it }
        val kind = segments.getOrNull(0) ?: return null
        val key = segments.getOrNull(1)?.takeIf { it.isNotBlank() } ?: return null
        return when (kind) {
            "show", "shows" -> link(DeepLinks.TYPE_SHOW, key)
            "season", "seasons" -> link(DeepLinks.TYPE_SEASON, key)
            "episode", "episodes" -> link(DeepLinks.TYPE_EPISODE, key)
            "video", "videos" -> link(DeepLinks.TYPE_EPISODE, SpacifyStadiusService.VIDEO_PREFIX + key)
            else -> null
        }
    }

    override fun originalUrl(link: DeepLink): String? = when (link.type) {
        DeepLinks.TYPE_EPISODE ->
            if (link.id.startsWith(SpacifyStadiusService.VIDEO_PREFIX))
                "https://app.spacify.se/video/${link.id.removePrefix(SpacifyStadiusService.VIDEO_PREFIX)}"
            else "https://app.spacify.se/episode/${link.id}"
        DeepLinks.TYPE_SEASON -> "https://app.spacify.se/season/${link.id}"
        DeepLinks.TYPE_SHOW -> "https://app.spacify.se/show/${link.id}"
        else -> null
    }

    override fun shareUrl(link: DeepLink): String? = when (link.type) {
        DeepLinks.TYPE_EPISODE ->
            if (link.id.startsWith(SpacifyStadiusService.VIDEO_PREFIX))
                videoUrl(link.id.removePrefix(SpacifyStadiusService.VIDEO_PREFIX))
            else "https://$PLAY_HOST/play/episodes/${encodePathSegment(link.id)}"
        DeepLinks.TYPE_SHOW ->
            // The virtual "Videos" show has no Play page of its own.
            if (link.id == SpacifyStadiusService.VIDEOS_ID) null
            else "https://$PLAY_HOST/play/shows/${encodePathSegment(link.id)}"
        else -> null
    }

    private fun link(type: String, id: String) = DeepLink(this.id, type, id)
}
