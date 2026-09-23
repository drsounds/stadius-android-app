package se.stadius.app.service

import android.content.Context
import android.net.Uri
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import se.stadius.app.BuildConfig
import se.stadius.app.models.*
import se.stadius.app.service.google.getGoogleAccessToken
import se.stadius.app.service.youtube.*
import java.time.Duration
import java.time.Instant
import java.util.Date

/**
 * StadiusService backed by the YouTube Data API v3.
 *
 * Stadius' original backend ("Skyloft") went offline in 2026 when the company
 * hosting it shut down. This service replaces it with a third-party video
 * platform so the app can be revived without a custom backend: a YouTube
 * channel is a Stadius "show", a playlist on that channel is a "season", and
 * a video inside that playlist is an "episode". Playback reuses the app's
 * existing YouTube player (see VideoPlayerActivity), which already opens any
 * enclosure whose URL looks like https://www.youtube.com/watch?v=...
 *
 * Account- and CMS-style features that have no equivalent on YouTube's public
 * API (favorites, editable playlists, follows, spiritual sessions, releases,
 * tracks, books, recordings...) are stubbed out below rather than removed, so
 * the rest of the UI keeps compiling and degrades gracefully instead of
 * crashing when a user reaches one of those screens.
 */
class YouTubeStadiusService(private val context: Context) : SuspendStadiusService() {

    private val apiKey: String = BuildConfig.YOUTUBE_API_KEY

    private val api: YouTubeApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .build()
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/youtube/v3/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(YouTubeApi::class.java)
    }

    /** Runs a YouTube API call, turning network/API failures into a null result instead of a crash. */
    private suspend fun <T> safely(block: suspend () -> T): T? = try {
        block()
    } catch (e: Exception) {
        null
    }

    // ---------------------------------------------------------------------
    // Shows == channels
    // ---------------------------------------------------------------------

    override suspend fun getShow(id: String, refresh: Boolean): Show? = safely {
        val channel = fetchChannel(id) ?: return@safely null
        val show = mapChannelToShow(channel)
        val playlistSeasons = fetchPlaylistsForChannel(show.id)
            .mapIndexed { index, playlist -> mapPlaylistToSeason(playlist, show, index) }
        val clipsSeason = fetchClipsSeasonForChannel(show.id, show, playlistSeasons.size)
        show.seasons = (playlistSeasons + listOfNotNull(clipsSeason)).toMutableList()
        show
    }

    // Not every video a channel uploads gets organized into a curated
    // playlist. YouTube still tracks every upload in a standard "uploads"
    // playlist whose ID is derivable from the channel ID (UCxxxx channel ->
    // UUxxxx playlist) without an extra API call, so surface that as a
    // synthetic "Clips" section - otherwise those videos are never
    // reachable from the show or episode page at all.
    private suspend fun fetchClipsSeasonForChannel(channelId: String, show: Show, index: Int): Season? {
        if (apiKey.isBlank() || !channelId.startsWith("UC")) return null
        val uploadsPlaylistId = "UU" + channelId.removePrefix("UC")
        val season = Season()
        season.id = uploadsPlaylistId
        season.slug = uploadsPlaylistId
        season.name = "Clips"
        season.type = "season"
        season.number = index + 1
        season.uri = "stadius:season:$uploadsPlaylistId"
        season.url = "https://www.youtube.com/playlist?list=$uploadsPlaylistId"
        season.show = show
        val episodes = fetchEpisodesForPlaylist(uploadsPlaylistId, season)
        if (episodes.isEmpty()) return null
        season.episodes = episodes
        return season
    }

    override suspend fun registerShowFeed(url: String): Show? {
        // Reused by the "add show" flow so a user can paste a YouTube channel
        // URL, handle (@name) or channel ID directly instead of an RSS feed.
        return getShow(url, refresh = true)
    }

    /** Resolves a channel ID, an @handle, or a full channel/handle/legacy URL. */
    private suspend fun fetchChannel(reference: String): YouTubeChannelResource? {
        if (apiKey.isBlank()) return null
        val cleaned = reference.trim()
        val response = when {
            cleaned.startsWith("http", ignoreCase = true) -> fetchChannelByUrl(cleaned)
            cleaned.startsWith("@") -> api.getChannels(forHandle = cleaned, key = apiKey)
            cleaned.startsWith("UC") && cleaned.length in 20..30 -> api.getChannels(id = cleaned, key = apiKey)
            else -> api.getChannels(forHandle = "@$cleaned", key = apiKey)
        }
        return response.items?.firstOrNull()
    }

    private suspend fun fetchChannelByUrl(url: String): YouTubeChannelListResponse {
        val segments = Uri.parse(url).pathSegments
        return when {
            segments.getOrNull(0) == "channel" && segments.size > 1 ->
                api.getChannels(id = segments[1], key = apiKey)
            segments.getOrNull(0)?.startsWith("@") == true ->
                api.getChannels(forHandle = segments[0], key = apiKey)
            (segments.getOrNull(0) == "c" || segments.getOrNull(0) == "user") && segments.size > 1 ->
                api.getChannels(forUsername = segments[1], key = apiKey)
            else -> YouTubeChannelListResponse(items = emptyList())
        }
    }

    private suspend fun fetchPlaylistsForChannel(channelId: String): List<YouTubePlaylistResource> {
        if (apiKey.isBlank() || channelId.isBlank()) return emptyList()
        val playlists = mutableListOf<YouTubePlaylistResource>()
        var pageToken: String? = null
        do {
            val page = api.getPlaylists(channelId = channelId, pageToken = pageToken, key = apiKey)
            playlists.addAll(page.items.orEmpty())
            pageToken = page.nextPageToken
        } while (pageToken != null && playlists.size < 100)
        return playlists
    }

    // ---------------------------------------------------------------------
    // Seasons == playlists
    // ---------------------------------------------------------------------

    override suspend fun getSeasonById(id: String): Season? = safely {
        if (apiKey.isBlank()) return@safely null
        val playlist = api.getPlaylists(id = id, key = apiKey).items?.firstOrNull() ?: return@safely null
        val show = playlist.snippet?.channelId?.let { fetchChannel(it) }?.let { mapChannelToShow(it) }
        val season = mapPlaylistToSeason(playlist, show)
        season.episodes = fetchEpisodesForPlaylist(id, season)
        season
    }

    override suspend fun getPlaylist(id: String): Playlist? = null

    // ---------------------------------------------------------------------
    // Episodes == videos
    // ---------------------------------------------------------------------

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? = safely {
        if (apiKey.isBlank()) return@safely null
        val video = api.getVideos(id = id, key = apiKey).items?.firstOrNull() ?: return@safely null
        val episode = mapVideoToEpisode(id, null, video, null, 0)
        // Looking an episode up directly (e.g. from search results) has no
        // playlist/season context, but the video's channel is always known,
        // so the show can still be resolved - EpisodeDetailsViewModel needs
        // it. Use the full getShow() (not just mapChannelToShow()) so the
        // episode page's season list - Clips section included - has
        // something to show, same as the show/channel page.
        video.snippet?.channelId?.let { channelId ->
            episode.show = getShow(channelId, refresh = false)
        }
        episode
    }

    private suspend fun fetchEpisodesForPlaylist(playlistId: String, season: Season?): MutableList<Episode> {
        if (apiKey.isBlank()) return mutableListOf()
        val items = mutableListOf<YouTubePlaylistItemResource>()
        var pageToken: String? = null
        do {
            val page = api.getPlaylistItems(playlistId = playlistId, pageToken = pageToken, key = apiKey)
            items.addAll(page.items.orEmpty())
            pageToken = page.nextPageToken
        } while (pageToken != null && items.size < 200)

        val videoIds = items.mapNotNull { it.contentDetails?.videoId ?: it.snippet?.resourceId?.videoId }
        val videosById = fetchVideos(videoIds).associateBy { it.id }
        return items.mapIndexedNotNull { index, item ->
            val videoId = (item.contentDetails?.videoId ?: item.snippet?.resourceId?.videoId)
                ?: return@mapIndexedNotNull null
            mapVideoToEpisode(videoId, item, videosById[videoId], season, index)
        }.toMutableList()
    }

    private suspend fun fetchVideos(ids: List<String>): List<YouTubeVideoResource> {
        if (ids.isEmpty() || apiKey.isBlank()) return emptyList()
        return ids.chunked(50).flatMap { chunk ->
            api.getVideos(id = chunk.joinToString(","), key = apiKey).items.orEmpty()
        }
    }

    // ---------------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------------

    override suspend fun search(q: String, type: String?): SearchResult? {
        val result = SearchResult()
        result.q = q
        if (apiKey.isBlank() || q.isBlank()) return result
        val youTubeType = when (type) {
            "show" -> "channel"
            "episode" -> "video"
            else -> null
        }
        val response = try {
            api.search(q = q, type = youTubeType, key = apiKey)
        } catch (e: Exception) {
            return result
        }
        for (item in response.items.orEmpty()) {
            when (item.id?.kind) {
                "youtube#channel" -> item.id.channelId?.let { result.shows.add(mapSearchItemToShow(it, item)) }
                "youtube#video" -> item.id.videoId?.let { result.episodes.add(mapSearchItemToEpisode(it, item)) }
            }
        }
        return result
    }

    // ---------------------------------------------------------------------
    // Home hub: the signed-in user's YouTube subscriptions (if authenticated
    // via Google Sign-In, see GoogleAuthViewModel) followed by a carousel of
    // configured shows (see YOUTUBE_CHANNEL_IDS), falling back to a prompt to
    // search when neither is available.
    // ---------------------------------------------------------------------

    override suspend fun getHub(id: String): Hub {
        val hub = Hub()
        hub.name = "Shows"
        hub.canvasObjectType = "carousel"

        val accessToken = getGoogleAccessToken(context)
        val subscribedShows = if (accessToken != null) {
            safely { fetchMySubscriptions(accessToken) } ?: emptyList()
        } else {
            emptyList()
        }

        val seedChannelIds = BuildConfig.YOUTUBE_CHANNEL_IDS
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val seededShows = if (apiKey.isBlank() || seedChannelIds.isEmpty()) {
            emptyList()
        } else {
            safely {
                seedChannelIds.mapNotNull { fetchChannel(it) }.map { mapChannelToShow(it) }
            } ?: emptyList()
        }

        hub.description = when {
            subscribedShows.isNotEmpty() -> "Your YouTube subscriptions, plus shows pulled live from YouTube"
            seededShows.isNotEmpty() -> "Shows pulled live from YouTube"
            else -> "Search to discover shows, seasons and episodes pulled live from YouTube."
        }
        hub.objects = (subscribedShows + seededShows).map { mapShowToBlurb(it) }.toMutableList()
        return hub
    }

    private fun mapShowToBlurb(show: Show): CanvasObject = CanvasObject().apply {
        canvasObjectType = "blurb"
        name = show.name
        description = show.description
        imageUrl = show.imageUrl
        uri = show.uri
    }

    /** The signed-in user's subscribed channels, as Stadius shows. Requires a YouTube-scoped OAuth token. */
    private suspend fun fetchMySubscriptions(accessToken: String): List<Show> {
        val subscriptions = mutableListOf<YouTubeSubscriptionResource>()
        var pageToken: String? = null
        do {
            val page = api.getMySubscriptions(pageToken = pageToken, authorization = "Bearer $accessToken")
            subscriptions.addAll(page.items.orEmpty())
            pageToken = page.nextPageToken
        } while (pageToken != null && subscriptions.size < 50)

        return subscriptions.mapNotNull { subscription ->
            val channelId = subscription.snippet?.resourceId?.channelId ?: return@mapNotNull null
            val show = Show()
            show.id = channelId
            show.slug = channelId
            show.name = subscription.snippet.title ?: ""
            show.description = subscription.snippet.description ?: ""
            show.type = "show"
            show.isVideo = true
            subscription.snippet.thumbnails?.bestUrl()?.let { show.imageUrl = it }
            show.uri = "stadius:show:$channelId"
            show.url = "https://www.youtube.com/channel/$channelId"
            show
        }
    }

    // ---------------------------------------------------------------------
    // Mapping: YouTube API resources -> Stadius models
    // ---------------------------------------------------------------------

    private fun mapChannelToShow(channel: YouTubeChannelResource): Show {
        val show = Show()
        val channelId = channel.id ?: ""
        show.id = channelId
        show.slug = channelId
        show.name = channel.snippet?.title ?: ""
        show.description = channel.snippet?.description ?: ""
        show.type = "show"
        show.isVideo = true
        channel.snippet?.thumbnails?.bestUrl()?.let { show.imageUrl = it }
        show.uri = "stadius:show:$channelId"
        show.url = "https://www.youtube.com/channel/$channelId"
        return show
    }

    private fun mapPlaylistToSeason(playlist: YouTubePlaylistResource, show: Show?, index: Int = 0): Season {
        val season = Season()
        val playlistId = playlist.id ?: ""
        season.id = playlistId
        season.slug = playlistId
        season.name = playlist.snippet?.title ?: ""
        season.description = playlist.snippet?.description ?: ""
        season.type = "season"
        season.number = index + 1
        playlist.snippet?.thumbnails?.bestUrl()?.let { season.imageUrl = it }
        season.uri = "stadius:season:$playlistId"
        season.url = "https://www.youtube.com/playlist?list=$playlistId"
        if (show != null) {
            season.show = show
        }
        return season
    }

    private fun mapVideoToEpisode(
        videoId: String,
        playlistItem: YouTubePlaylistItemResource?,
        video: YouTubeVideoResource?,
        season: Season?,
        index: Int
    ): Episode {
        val episode = Episode()
        episode.id = videoId
        episode.slug = videoId
        episode.name = video?.snippet?.title ?: playlistItem?.snippet?.title ?: ""
        episode.description = video?.snippet?.description ?: playlistItem?.snippet?.description ?: ""
        episode.type = "episode"
        episode.isVideo = true
        episode.number = (playlistItem?.snippet?.position ?: index) + 1
        val thumbnails = video?.snippet?.thumbnails ?: playlistItem?.snippet?.thumbnails
        thumbnails?.bestUrl()?.let { episode.imageUrl = it }
        episode.uri = "stadius:episode:$videoId"
        episode.url = "https://www.youtube.com/watch?v=$videoId"
        video?.contentDetails?.duration?.let { episode.duration = parseIso8601DurationSeconds(it) }
        (video?.snippet?.publishedAt ?: playlistItem?.contentDetails?.videoPublishedAt)?.let {
            episode.published = parseIso8601Instant(it)
        }

        val enclosure = Enclosure()
        enclosure.id = videoId
        enclosure.slug = videoId
        enclosure.type = "enclosure"
        enclosure.contentType = "video/youtube"
        enclosure.url = "https://www.youtube.com/watch?v=$videoId"
        episode.enclosure = enclosure
        episode.enclosures = mutableListOf(enclosure)

        if (season != null) {
            episode.season = season
            episode.show = season.show
        }
        return episode
    }

    private fun mapSearchItemToShow(channelId: String, item: YouTubeSearchResource): Show {
        val show = Show()
        show.id = channelId
        show.slug = channelId
        show.name = item.snippet?.title ?: item.snippet?.channelTitle ?: ""
        show.description = item.snippet?.description ?: ""
        show.type = "show"
        show.isVideo = true
        item.snippet?.thumbnails?.bestUrl()?.let { show.imageUrl = it }
        show.uri = "stadius:show:$channelId"
        show.url = "https://www.youtube.com/channel/$channelId"
        return show
    }

    private fun mapSearchItemToEpisode(videoId: String, item: YouTubeSearchResource): Episode {
        val episode = Episode()
        episode.id = videoId
        episode.slug = videoId
        episode.name = item.snippet?.title ?: ""
        episode.description = item.snippet?.description ?: ""
        episode.type = "episode"
        episode.isVideo = true
        item.snippet?.thumbnails?.bestUrl()?.let { episode.imageUrl = it }
        episode.uri = "stadius:episode:$videoId"
        episode.url = "https://www.youtube.com/watch?v=$videoId"

        val enclosure = Enclosure()
        enclosure.id = videoId
        enclosure.slug = videoId
        enclosure.type = "enclosure"
        enclosure.contentType = "video/youtube"
        enclosure.url = "https://www.youtube.com/watch?v=$videoId"
        episode.enclosure = enclosure
        episode.enclosures = mutableListOf(enclosure)
        return episode
    }

    private fun parseIso8601DurationSeconds(iso: String): Long = try {
        Duration.parse(iso).seconds
    } catch (e: Exception) {
        0L
    }

    private fun parseIso8601Instant(iso: String): Date? = try {
        Date.from(Instant.parse(iso))
    } catch (e: Exception) {
        null
    }

    // ---------------------------------------------------------------------
    // Everything below has no equivalent in a read-only third-party video
    // API. Stubbed so the rest of the app keeps working: screens that depend
    // on these simply see an empty/null result instead of a crash.
    // ---------------------------------------------------------------------

    override suspend fun logout() { /* No account system in this provider. */ }
    override suspend fun getMe(): User? = null
    override suspend fun login(username: String, password: String): String? = null
    override suspend fun getCurrentUser(): User? = null
    override suspend fun resetPassword(email: String) { /* No account system in this provider. */ }
    override suspend fun register(invitationCode: String, email: String, username: String, password: String) { /* No account system in this provider. */ }

    override suspend fun getPublisher(id: String): Publisher? = null
    override suspend fun getPublisherById(id: String): Publisher? = null

    override suspend fun getEnclosure(id: String): Enclosure? = safely {
        // VideoPlayerActivity resolves its "skyloft:enclosure:<slug>" intent
        // data through this, using the enclosure's slug - which is always the
        // video ID (see mapVideoToEpisode) - as the id. Stubbing this to null
        // meant VideoPlayerViewModel.enclosure never got a value, so playback
        // silently never started.
        val episode = getEpisode(id, false) ?: return@safely null
        episode.enclosure?.also { it.consumable = episode }
    }
    override suspend fun getSegment(id: String): Segment? = null
    override suspend fun createSegmentFromPosition(episodeId: String, name: String, pos: Long, duration: Long): Segment? = null

    override suspend fun toggleFollowNode(uri: String): Follower? = null
    override suspend fun getFollowingShows(q: String): MutableList<Follower>? = mutableListOf()

    override suspend fun toggleFavoriteNode(uri: String): Favorite? = null
    override suspend fun getFavoriteEpisodes(q: String): MutableList<Favorite>? = mutableListOf()

    override suspend fun getBook(id: String): Book? = null
    override suspend fun generateAudiobook(language: String, name: String, description: String, text: String): Book? = null

    override suspend fun getCategory(id: String): Category? = null
    override suspend fun getCategories(): List<Category>? = emptyList()

    override suspend fun getOwnPlaylists(): List<Playlist>? = emptyList()
    override suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry? = null
    override suspend fun deletePlaylist(playlistId: String): Playlist? = null
    override suspend fun createPlaylist(name: String, description: String): Playlist? = null

    override suspend fun registerStream(uri: String): Stream? = null
    override suspend fun getRelease(id: String): Release? = null
    override suspend fun getTrack(id: String): Track? = null
}
