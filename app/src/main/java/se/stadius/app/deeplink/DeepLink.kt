package se.stadius.app.deeplink

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * A link to a single item (show, season, episode...) exposed by one of the
 * app's content providers ("stadius services", see [ServiceProvider]).
 *
 * Every deep link has three equivalent spellings, all of which [DeepLinks.parse]
 * understands:
 *
 *  - web:      https://open.spacify.se/service/youtube/episode/dQw4w9WgXcQ
 *  - app URI:  spacify:service:youtube:episode:dQw4w9WgXcQ  (the web pathname
 *              with ':' in place of '/')
 *  - original: the provider's own link to the same item, e.g.
 *              https://www.youtube.com/watch?v=dQw4w9WgXcQ
 */
data class DeepLink(
    /** Provider id, e.g. "youtube" - see [ServiceProvider.id]. */
    val provider: String,
    /** One of [DeepLinks.TYPES]. */
    val type: String,
    /** The provider's own id (or slug) for the item. */
    val id: String
) {
    /** spacify:service:<provider>:<type>:<id> */
    val uri: String
        get() = "${DeepLinks.SCHEME}:${DeepLinks.SERVICE}:$provider:$type:$id"

    /** https://open.spacify.se/service/<provider>/<type>/<id> */
    val url: String
        get() = "${DeepLinks.BASE_URL}/${DeepLinks.SERVICE}/$provider/$type/${encodePathSegment(id)}"

    /** The app's navigation route for this link, see the "service/..." destinations in MainActivity. */
    val route: String
        get() = "${DeepLinks.SERVICE}/$provider/$type/${encodePathSegment(id)}"

    /**
     * The link to share: the provider's own share link when it has one (Space
     * Play's play.spacify.se pages), else [url].
     */
    val shareUrl: String
        get() = ServiceProviders.get(provider)?.shareUrl(this) ?: url

    /** The provider's own link to this item (e.g. a youtube.com URL), if it has one. */
    val originalUrl: String?
        get() = ServiceProviders.get(provider)?.originalUrl(this)
}

object DeepLinks {
    const val SCHEME = "spacify"
    const val HOST = "open.spacify.se"
    const val BASE_URL = "https://$HOST"
    const val SERVICE = "service"

    const val TYPE_SHOW = "show"
    const val TYPE_SEASON = "season"
    const val TYPE_EPISODE = "episode"
    val TYPES = setOf(TYPE_SHOW, TYPE_SEASON, TYPE_EPISODE)

    /**
     * Parses a spacify: URI, an https://open.spacify.se link, or a link to the
     * item on the provider's own site (e.g. a YouTube watch URL). Returns null
     * for anything else, including links for unknown providers or types.
     */
    fun parse(input: String?): DeepLink? {
        val text = input?.trim() ?: return null
        if (text.isEmpty() || text.any { it.isWhitespace() }) return null

        if (text.startsWith("$SCHEME:", ignoreCase = true)) {
            return fromSegments(text.substring(SCHEME.length + 1).split(':').map { decode(it) })
        }

        val uri = parseWebUri(text) ?: return null
        val host = uri.host?.lowercase() ?: return null
        if (host == HOST) {
            return fromSegments(pathSegments(uri))
        }
        return ServiceProviders.all.firstNotNullOfOrNull { it.parseOriginalUrl(uri) }
    }

    /** True if [input] is something [parse] turns into a deep link. */
    fun isDeepLink(input: String?): Boolean = parse(input) != null

    /** [rawSegments] must already be percent-decoded. */
    private fun fromSegments(rawSegments: List<String>): DeepLink? {
        val segments = rawSegments.filter { it.isNotEmpty() }
        if (segments.size != 4 || segments[0] != SERVICE) return null
        val provider = segments[1].lowercase()
        val type = segments[2].lowercase()
        val id = segments[3]
        if (ServiceProviders.get(provider) == null || type !in TYPES || id.isBlank()) return null
        return DeepLink(provider, type, id)
    }

    /**
     * Parses an http(s) URL, also accepting one typed without a scheme
     * ("youtu.be/abc", "open.spacify.se/service/..."), as users do in the
     * search field.
     */
    internal fun parseWebUri(text: String): URI? {
        val withScheme = when {
            text.startsWith("https://", ignoreCase = true) || text.startsWith("http://", ignoreCase = true) -> text
            text.contains("://") || text.startsWith("/") -> return null
            text.substringBefore('/').contains('.') -> "https://$text"
            else -> return null
        }
        return try {
            URI(withScheme)
        } catch (e: Exception) {
            null
        }
    }

    internal fun pathSegments(uri: URI): List<String> =
        (uri.rawPath ?: "").split('/').filter { it.isNotEmpty() }.map { decode(it) }

    internal fun queryParameter(uri: URI, name: String): String? =
        (uri.rawQuery ?: "").split('&')
            .map { it.split('=', limit = 2) }
            .firstOrNull { it[0] == name && it.size == 2 && it[1].isNotEmpty() }
            ?.let { decode(it[1]) }
}

internal fun decode(value: String): String = try {
    URLDecoder.decode(value, "UTF-8")
} catch (e: Exception) {
    value
}

internal fun encodePathSegment(value: String): String =
    // '@' is legal in a path segment; keep YouTube handles (@name) readable.
    URLEncoder.encode(value, "UTF-8").replace("+", "%20").replace("%40", "@")
