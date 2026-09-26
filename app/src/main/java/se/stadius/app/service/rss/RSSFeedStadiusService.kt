package se.stadius.app.service.rss

import android.content.Context
import android.util.Log
import com.prof.rssparser.Article
import com.prof.rssparser.Channel
import com.prof.rssparser.Parser
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.ShowStadiusService
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * [ShowStadiusService] backed by a plain RSS/Atom podcast feed - no backend
 * of its own, just whatever feed URL it's given.
 *
 * A show, season and episode loaded this way has no id independent of its
 * feed URL, so every id this service hands out (see [encodeSegment]) embeds
 * that URL: a show's id is just the encoded feed URL, and a season's or
 * episode's id is `<showId>:<something>`. That keeps [getSeasonById] and
 * [getEpisode] self-contained - they can re-fetch the right feed from the id
 * alone - at the cost of a full feed re-parse per call, which [cache] keeps
 * cheap for the common case of opening a show and then its seasons/episodes
 * in quick succession.
 *
 * se.stadius.app.service.podcastindex.PodcastIndexService uses this directly
 * to turn the feed URL a podcast's PodcastIndex record points at into actual
 * seasons and episodes, since PodcastIndex's own API doesn't expose those -
 * only this feed does.
 */
class RSSFeedStadiusService(private val context: Context) : ShowStadiusService {

    companion object {
        const val ID = "rss"
        private const val TAG = "RSSFeedStadiusService"
        private val CACHE_TTL_MS = TimeUnit.MINUTES.toMillis(5)

        private val idEncoder: Base64.Encoder = Base64.getUrlEncoder().withoutPadding()
        private val idDecoder: Base64.Decoder = Base64.getUrlDecoder()

        /** Encodes an arbitrary string (a feed URL, a guid, ...) into an id-safe segment. */
        fun encodeSegment(value: String): String = idEncoder.encodeToString(value.toByteArray(Charsets.UTF_8))

        private fun decodeSegment(value: String): String? = try {
            String(idDecoder.decode(value), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }

        /** The feed URL a show/season/episode id was minted from, or null if it isn't one of ours. */
        private fun feedUrlFromId(id: String): String? = decodeSegment(id.substringBefore(':'))

        private val pubDateFormats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "dd MMM yyyy HH:mm:ss Z",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )

        /** Real-world feeds use a handful of different pubDate formats; try each in turn. */
        fun parsePubDate(raw: String?): Date? {
            if (raw.isNullOrBlank()) return null
            for (pattern in pubDateFormats) {
                try {
                    return SimpleDateFormat(pattern, Locale.ENGLISH).parse(raw)
                } catch (e: Exception) {
                    // Try the next format.
                }
            }
            return null
        }
    }

    override val id = ID
    override val name = "RSS Feed"

    private data class CacheEntry(val show: Show, val loadedAtMs: Long)

    private val cache = ConcurrentHashMap<String, CacheEntry>()

    private suspend fun <T> safely(block: suspend () -> T): T? = try {
        block()
    } catch (e: Exception) {
        Log.e(TAG, "RSS feed request failed", e)
        null
    }

    override suspend fun registerShowFeed(url: String): Show? = safely { loadShow(url, refresh = true) }

    override suspend fun getShow(id: String, refresh: Boolean): Show? = safely {
        val url = feedUrlFromId(id) ?: return@safely null
        loadShow(url, refresh)
    }

    override suspend fun getSeasonById(id: String): Season? = safely {
        val url = feedUrlFromId(id) ?: return@safely null
        loadShow(url, refresh = false)?.seasons?.firstOrNull { it.id == id }
    }

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? = safely {
        val url = feedUrlFromId(id) ?: return@safely null
        loadShow(url, refresh)?.episodes?.firstOrNull { it.id == id }
    }

    override suspend fun getEnclosure(id: String): Enclosure? = safely {
        getEpisode(id, refresh = false)?.enclosure
    }

    /** Loads (and caches) the [Show] for [url], parsing the feed fresh if [refresh] or the cache has expired. */
    private suspend fun loadShow(url: String, refresh: Boolean): Show? {
        if (!refresh) {
            cache[url]?.let { entry ->
                if (System.currentTimeMillis() - entry.loadedAtMs < CACHE_TTL_MS) return entry.show
            }
        }
        val parser = Parser.Builder()
            .context(context)
            .charset(Charset.forName("UTF-8"))
            .build()
        val channel = parser.getChannel(url)
        val show = buildShow(url, channel)
        cache[url] = CacheEntry(show, System.currentTimeMillis())
        return show
    }

    private fun buildShow(url: String, channel: Channel): Show {
        val showId = encodeSegment(url)
        val show = Show()
        show.id = showId
        show.slug = showId
        show.type = "show"
        show.isVideo = false
        show.name = channel.title?.trim()?.takeIf { it.isNotBlank() } ?: hostOf(url) ?: url
        show.description = channel.description ?: ""
        channel.colorHex?.let { show.colorHex = it }
        show.imageUrl = channel.image?.url ?: ""
        show.rssFeedUrl = url
        show.uri = "stadius:show:$showId"
        show.url = channel.link ?: url

        val seasons = if (channel.seasons.isNotEmpty()) {
            channel.seasons.sortedBy { it.number }.map { parserSeason ->
                buildSeason(
                    show = show,
                    number = parserSeason.number,
                    name = parserSeason.name?.takeIf { it.isNotBlank() } ?: "Season ${parserSeason.number}",
                    articles = parserSeason.articles
                )
            }
        } else {
            // Most feeds don't use the podcast:season tag at all - one flat
            // season with every episode, newest first, is the sane default
            // (as opposed to guessing at a season boundary from publish dates).
            listOf(buildSeason(show = show, number = 0, name = "Episodes", articles = channel.articles))
        }

        show.seasons = seasons.toMutableList()
        show.episodes = seasons.flatMap { it.episodes }.toMutableList()
        return show
    }

    private fun buildSeason(show: Show, number: Int, name: String, articles: List<Article>): Season {
        val season = Season()
        season.id = "${show.id}:$number"
        season.slug = season.id
        season.type = "season"
        season.number = number
        season.name = name
        season.show = show
        season.uri = "stadius:season:${season.id}"

        // Nulls (no parseable pubDate) sort last: compareByDescending treats a
        // null selector value as the smallest, which descending then pushes
        // to the end rather than the front.
        val sorted = articles.sortedWith(compareByDescending { parsePubDate(it.pubDate) })
        season.episodes = sorted.mapIndexed { index, article -> buildEpisode(show, season, article, index) }.toMutableList()
        return season
    }

    private fun buildEpisode(show: Show, season: Season, article: Article, index: Int): Episode {
        val key = article.guid?.takeIf { it.isNotBlank() }
            ?: article.link?.takeIf { it.isNotBlank() }
            ?: "${article.title}:$index"
        val episode = Episode()
        episode.id = "${show.id}:${encodeSegment(key)}"
        episode.slug = episode.id
        episode.type = "episode"
        episode.number = index + 1
        episode.name = article.title?.trim()?.takeIf { it.isNotBlank() } ?: "Untitled episode"
        episode.description = article.description ?: ""
        episode.imageUrl = article.image ?: ""
        episode.published = parsePubDate(article.pubDate)
        episode.duration = article.duration ?: 0L
        episode.url = article.link ?: show.url
        episode.uri = "stadius:episode:${episode.id}"
        episode.season = season
        episode.show = show

        val media = article.enclosures.firstOrNull { it.contentType?.startsWith("audio") == true }
            ?: article.enclosures.firstOrNull { it.contentType?.startsWith("video") == true }
            ?: article.enclosures.firstOrNull()
        val mediaUrl = media?.url
        if (media != null && !mediaUrl.isNullOrBlank()) {
            val enclosure = Enclosure()
            enclosure.id = episode.id
            enclosure.slug = episode.id
            enclosure.type = "enclosure"
            enclosure.contentType = media.contentType ?: "audio/mpeg"
            enclosure.url = mediaUrl
            enclosure.consumable = episode
            episode.enclosure = enclosure
            episode.enclosures = mutableListOf(enclosure)
        }
        return episode
    }

    private fun hostOf(url: String): String? = try {
        java.net.URI(url).host
    } catch (e: Exception) {
        null
    }
}
