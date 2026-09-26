package se.stadius.app.service.web

import android.content.Context
import android.text.Html
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import se.stadius.app.AppDatabase
import se.stadius.app.models.LinkMetadataCache
import se.stadius.app.models.Node
import se.stadius.app.repositories.LinkMetadataDao
import se.stadius.app.service.StadiusService

/**
 * Default resolver for a pasted http(s) link that no registered
 * [se.stadius.app.deeplink.ServiceProvider] recognizes (see
 * [se.stadius.app.service.PlaylistEntryResolver], which tries every
 * provider - "a service that can handle matching links" - first): fetches
 * the page and reads its Open Graph tags (`og:title`, `og:description`,
 * `og:image`, `og:site_name`), falling back to the page's `<title>` and the
 * link's own host when a page has none. The result is cached in the local
 * database (see [LinkMetadataCache]) keyed by the exact link, so pasting the
 * same link again, or replaying it from a stored playlist row, never
 * re-fetches it.
 *
 * A registered [StadiusService] (see WebSkyloftPlugin) like any other
 * content provider - toggleable in Settings, resolved by id - rather than a
 * bare object PlaylistEntryResolver called directly, so a generic web link
 * sits in the same service architecture as YouTubeStadiusService and the
 * rest, instead of being a special case.
 */
class WebSkyloftService(context: Context) : StadiusService {
    companion object {
        const val ID = "web"
        private const val TAG = "WebSkyloftService"
    }

    override val id = ID
    override val name = "Web Links"

    private val appContext = context.applicationContext
    private val httpClient = OkHttpClient.Builder().build()

    suspend fun resolve(url: String): Node {
        val dao = AppDatabase.getInstance(appContext).linkMetadataDao()
        // A row cached under an older extraction logic version is a stale
        // result, not a hit - see LinkMetadataCache's class doc.
        val cached = dao.get(url)?.takeIf { it.version == LinkMetadataCache.CURRENT_VERSION }
        val meta = cached ?: fetchAndCache(dao, url)
        return meta.toNode()
    }

    private suspend fun fetchAndCache(dao: LinkMetadataDao, url: String): LinkMetadataCache {
        val fetched = try {
            fetch(url)
        } catch (e: Exception) {
            Log.e(TAG, "Couldn't fetch Open Graph metadata for $url", e)
            null
        }
        val entry = LinkMetadataCache(
            url = url,
            // The full link is a poor stand-in for a title - it's long and
            // reads as broken/corrupted rather than as a name. Fall back to
            // the host (e.g. "example.com") when nothing better was found.
            title = fetched?.title?.takeIf { it.isNotBlank() } ?: hostOf(url) ?: url,
            description = fetched?.description,
            imageUrl = fetched?.imageUrl,
            siteName = fetched?.siteName
        )
        dao.put(entry)
        return entry
    }

    private suspend fun fetch(url: String): OgData = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            // Many sites only render/allow Open Graph tags for a
            // recognizable crawler UA, and specifically permit the ones
            // link-preview features (Facebook, Slack, WhatsApp...) use,
            // while blocking generic/unknown bots outright.
            .header("User-Agent", "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)")
            .build()
        httpClient.newCall(request).execute().use { response ->
            // The page's own (post-redirect) URL, to resolve a relative
            // og:image against - a plain og:image="/logo.png" is common,
            // and not a valid, loadable image URL on its own.
            val finalUrl = response.request.url.toString()
            val html = response.body?.string().orEmpty()
            OgData(
                title = ogTag(html, "og:title") ?: titleTag(html),
                description = ogTag(html, "og:description"),
                imageUrl = ogTag(html, "og:image")?.let { resolveUrl(finalUrl, it) },
                siteName = ogTag(html, "og:site_name")
            )
        }
    }

    private fun resolveUrl(base: String, maybeRelative: String): String? = try {
        java.net.URI(base).resolve(maybeRelative).toString()
    } catch (e: Exception) {
        maybeRelative
    }

    private fun ogTag(html: String, property: String): String? {
        val patterns = listOf(
            Regex(
                """<meta[^>]+property=["']${Regex.escape(property)}["'][^>]*content=["']([^"']*)["']""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """<meta[^>]+content=["']([^"']*)["'][^>]*property=["']${Regex.escape(property)}["']""",
                RegexOption.IGNORE_CASE
            )
        )
        for (pattern in patterns) {
            pattern.find(html)?.let { return unescapeHtml(it.groupValues[1]) }
        }
        return null
    }

    private fun titleTag(html: String): String? =
        Regex("""<title[^>]*>([^<]*)</title>""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.get(1)?.let { unescapeHtml(it) }?.trim()

    private fun unescapeHtml(value: String): String =
        Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY).toString()

    private fun hostOf(url: String): String? = try {
        java.net.URI(url).host
    } catch (e: Exception) {
        null
    }

    private data class OgData(
        val title: String?,
        val description: String?,
        val imageUrl: String?,
        val siteName: String?
    )

    private fun LinkMetadataCache.toNode(): Node = Node().apply {
        // Captured before assignment, not read inline: Node has its own `url`
        // property (default "https://open.skyloft.nu/${type}/${slug}"), so an
        // unqualified `url` inside this Node-receiver block would shadow
        // LinkMetadataCache's - reading back the Node's own not-yet-set
        // default instead of the real link this cache row is keyed by.
        val link = this@toNode.url
        this.uri = link
        this.url = link
        externalUrl = link
        type = "link"
        name = title
        description = this@toNode.description ?: ""
        imageUrl = this@toNode.imageUrl ?: ""
    }
}
