package se.stadius.app.service.podcastindex

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import se.stadius.app.BuildConfig
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Hub
import se.stadius.app.models.SearchResult
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.BrowseStadiusService
import se.stadius.app.service.ShowStadiusService
import se.stadius.app.service.rss.RSSFeedStadiusService
import java.security.MessageDigest

/**
 * [ShowStadiusService]/[BrowseStadiusService] backed by the PodcastIndex API
 * (https://podcastindex-org.github.io/docs-api/) - the open podcast directory
 * behind the "podcast namespace" tags [RSSFeedStadiusService] also reads
 * (`<podcast:season>`).
 *
 * PodcastIndex is a directory, not a content host: its API returns a
 * podcast's metadata and, crucially, its feed's own URL - never seasons or
 * episodes. Actually loading those is [RSSFeedStadiusService]'s job, so this
 * service composes one internally and delegates to it for everything past
 * "which feed URL is this" (see [getSeasonById], [getEpisode],
 * [getEnclosure], all pure delegates). What PodcastIndex adds on top is
 * discovery: [search] and [getHub] (trending), plus cleaner show metadata
 * (title/artwork/description) than some feeds carry themselves, applied in
 * [applyFeedMetadata].
 *
 * A show found through PodcastIndex keeps its stable PodcastIndex feed id as
 * its Stadius id (prefixed [PI_PREFIX], e.g. "pi-920666"), so it can be
 * looked up again without needing its feed URL in hand. A show registered by
 * bare feed URL that PodcastIndex doesn't know about instead keeps
 * [RSSFeedStadiusService]'s own URL-derived id - it still works, PodcastIndex
 * just has nothing to add.
 */
class PodcastIndexService(private val context: Context) : ShowStadiusService, BrowseStadiusService {

    companion object {
        const val ID = "podcastindex"
        private const val PI_PREFIX = "pi-"
    }

    override val id = ID
    override val name = "PodcastIndex"

    private val apiKey: String = BuildConfig.PODCASTINDEX_API_KEY
    private val apiSecret: String = BuildConfig.PODCASTINDEX_API_SECRET

    /** Without both a key and a secret, every call would just 401 - treat the service as having nothing to offer. */
    private val configured: Boolean get() = apiKey.isNotBlank() && apiSecret.isNotBlank()

    private val rssFeedService by lazy { RSSFeedStadiusService(context) }

    private val api: PodcastIndexApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(PodcastIndexAuthInterceptor(apiKey, apiSecret))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.podcastindex.org/api/1.0/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PodcastIndexApi::class.java)
    }

    /** Runs a PodcastIndex API call, turning network/API failures into a null result instead of a crash. */
    private suspend fun <T> safely(block: suspend () -> T): T? = try {
        block()
    } catch (e: Exception) {
        null
    }

    // ---------------------------------------------------------------------
    // Shows == PodcastIndex feeds, seasons/episodes == the feed's own RSS
    // ---------------------------------------------------------------------

    override suspend fun registerShowFeed(url: String): Show? = safely {
        val feed = if (configured) safely { api.podcastByFeedUrl(url).feed } else null
        val show = rssFeedService.registerShowFeed(url) ?: return@safely null
        feed?.let { applyFeedMetadata(show, it) }
        show
    }

    override suspend fun getShow(id: String, refresh: Boolean): Show? = safely {
        if (!id.startsWith(PI_PREFIX)) {
            // Not one of ours - a show registered from a bare feed URL
            // PodcastIndex didn't recognize keeps RSSFeedStadiusService's id.
            return@safely rssFeedService.getShow(id, refresh)
        }
        if (!configured) return@safely null
        val feed = api.podcastByFeedId(id.removePrefix(PI_PREFIX)).feed ?: return@safely null
        val feedUrl = feed.url?.takeIf { it.isNotBlank() } ?: return@safely null
        val show = rssFeedService.getShow(RSSFeedStadiusService.encodeSegment(feedUrl), refresh) ?: return@safely null
        applyFeedMetadata(show, feed)
        show
    }

    // Season/episode ids are minted by RSSFeedStadiusService and embed the
    // feed's URL, not this service's "pi-<feedId>" show id, so they can be
    // resolved without going through PodcastIndex at all.
    override suspend fun getSeasonById(id: String): Season? = rssFeedService.getSeasonById(id)
    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? = rssFeedService.getEpisode(id, refresh)
    override suspend fun getEnclosure(id: String): Enclosure? = rssFeedService.getEnclosure(id)

    /** Overlays PodcastIndex's directory metadata onto a [Show] RSSFeedStadiusService already parsed from the feed. */
    private fun applyFeedMetadata(show: Show, feed: PodcastIndexFeed) {
        val feedId = feed.id ?: return
        show.id = "$PI_PREFIX$feedId"
        show.slug = show.id
        show.uri = "stadius:show:${show.id}"
        feed.title?.takeIf { it.isNotBlank() }?.let { show.name = it }
        feed.description?.takeIf { it.isNotBlank() }?.let { show.description = it }
        (feed.artwork ?: feed.image)?.takeIf { it.isNotBlank() }?.let { show.imageUrl = it }
        feed.link?.takeIf { it.isNotBlank() }?.let { show.url = it }
    }

    // ---------------------------------------------------------------------
    // Discovery: search and trending
    // ---------------------------------------------------------------------

    override suspend fun search(q: String, type: String?): SearchResult? {
        val result = SearchResult()
        result.q = q
        // "episode"/other typed searches have no PodcastIndex equivalent here
        // (its episode search isn't backed by a feed URL up front); only
        // contribute shows.
        if (!configured || q.isBlank() || (type != null && type != "show")) return result
        val response = safely { api.searchByTerm(q) } ?: return result
        response.feeds.orEmpty().mapNotNullTo(result.shows) { mapFeedToShowStub(it) }
        return result
    }

    override suspend fun getHub(id: String): Hub {
        val hub = Hub()
        hub.name = "Podcasts"
        hub.canvasObjectType = "carousel"
        val feeds = if (configured) safely { api.trending().feeds.orEmpty() }.orEmpty() else emptyList()
        hub.description = if (feeds.isNotEmpty()) {
            "Trending podcasts, pulled live from PodcastIndex"
        } else {
            "Search to discover podcasts indexed by PodcastIndex."
        }
        hub.objects = feeds.mapNotNull { mapFeedToShowStub(it) }
            .map { show ->
                CanvasObject().apply {
                    canvasObjectType = "blurb"
                    name = show.name
                    description = show.description
                    imageUrl = show.imageUrl
                    uri = show.uri
                }
            }
            .toMutableList()
        return hub
    }

    /** A lightweight [Show] for search/trending results - metadata only, no seasons/episodes until it's opened. */
    private fun mapFeedToShowStub(feed: PodcastIndexFeed): Show? {
        val feedId = feed.id ?: return null
        val feedUrl = feed.url?.takeIf { it.isNotBlank() } ?: return null
        val show = Show()
        show.id = "$PI_PREFIX$feedId"
        show.slug = show.id
        show.type = "show"
        show.isVideo = false
        show.name = feed.title?.takeIf { it.isNotBlank() } ?: "Untitled podcast"
        show.description = feed.description ?: ""
        show.imageUrl = feed.artwork ?: feed.image ?: ""
        show.rssFeedUrl = feedUrl
        show.uri = "stadius:show:${show.id}"
        show.url = feed.link ?: feedUrl
        return show
    }
}

/**
 * PodcastIndex's homegrown auth scheme (there's no OAuth/API-key-as-query-param
 * option): every request needs the current unix time, the API key, and
 * sha1(key + secret + time) as three separate headers. The hash embeds the
 * timestamp, so it has to be recomputed per request rather than once at
 * client construction.
 */
private class PodcastIndexAuthInterceptor(
    private val apiKey: String,
    private val apiSecret: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val authDate = (System.currentTimeMillis() / 1000L).toString()
        val request = chain.request().newBuilder()
            .addHeader("User-Agent", "StadiusApp/1.0")
            .addHeader("X-Auth-Date", authDate)
            .addHeader("X-Auth-Key", apiKey)
            .addHeader("Authorization", sha1Hex(apiKey + apiSecret + authDate))
            .build()
        return chain.proceed(request)
    }

    private fun sha1Hex(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-1").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
