package se.stadius.app.service

import se.stadius.app.deeplink.SpacifyServiceProvider
import android.content.Context
import android.content.Intent
import com.google.gson.JsonObject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import se.stadius.app.R
import se.stadius.app.features.login.SpacifyOAuthActivity
import se.stadius.app.models.*
import se.stadius.app.service.spacify.*
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Space Play's backend: Spacify's CMS at db.spacify.se (the content app's
 * shows › seasons › episodes, and videos), played from Mux over HLS.
 *
 * A Spacify show is a Stadius show, its seasons are seasons and its episodes
 * are episodes. Spacify's standalone videos have no show, so they are the
 * episodes of one virtual show, "Videos" ([VIDEOS_ID]); their ids are
 * prefixed with [VIDEO_PREFIX] so they never clash with an episode's.
 *
 * Without an account it reads every public program (public_program() and
 * public_entity_search(), with the database's publishable key). Signing in
 * through Spacify's OAuth (see [SpacifyAuth]) is optional and adds the user's
 * own shows and videos through the app API; Firebase isn't involved.
 *
 * An episode's enclosure is its file's HLS stream on Mux
 * (https://stream.mux.com/<playback id>.m3u8), which VideoPlayerActivity
 * plays with ExoPlayer, like any other .m3u8 enclosure.
 */
class SpacifyStadiusService(private val context: Context) : ShowStadiusService, BrowseStadiusService {

    companion object {
        const val ID = "spacify"

        /** The virtual show holding every standalone video. */
        const val VIDEOS_ID = "videos"
        private val UUID_PATTERN = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

        /** Prefix of a standalone video's episode id: video-<uuid>. */
        const val VIDEO_PREFIX = "video-"

        private const val HLS_CONTENT_TYPE = "video/hls"
        // A Mux audio-only stream (media kind "audio"): plays in the audio player, not VideoPlayerActivity.
        private const val AUDIO_HLS_CONTENT_TYPE = "audio/hls"

        /** How many of the user's own search hits are read in full (for their covers). */
        private const val MAX_OWN_HITS = 30
    }

    override val id = ID
    override val name = "Spacify"

    private val api by lazy { SpacifyApi(context.applicationContext) }

    /** Runs a call, turning network/API failures into null instead of a crash. */
    private suspend fun <T> safely(block: suspend () -> T): T? = try {
        block()
    } catch (e: Exception) {
        null
    }

    // ---------------------------------------------------------------------
    // Account == Spacify OAuth (optional)
    // ---------------------------------------------------------------------

    override val authMethod: StadiusAuthMethod
        get() = if (SpacifyAuth.isConfigured) StadiusAuthMethod.EXTERNAL else StadiusAuthMethod.NONE

    override val signedInNote = R.string.spacify_signed_in_note

    override fun signInIntent(): Intent = Intent(context, SpacifyOAuthActivity::class.java)

    override suspend fun completeSignIn(data: Intent?): User? {
        if (!SpacifyAuth.completeAuthorization(context, api.http, data?.data)) return null
        return getCurrentUser()
    }

    override suspend fun getCurrentUser(): User? {
        if (!SpacifyAuth.isSignedIn(context)) return null
        val me = safely { api.appGet("/me") }?.takeIf { it.isJsonObject }?.asJsonObject
        val userId = me?.str("id")?.also { SpacifyAuth.setUserId(context, it) }
            ?: SpacifyAuth.userId(context)
            ?: return null
        return User(id = userId, slug = userId, username = context.getString(R.string.spacify_account), imageUrl = "")
    }

    override suspend fun getMe(): User? = getCurrentUser()

    override suspend fun logout() = SpacifyAuth.signOut(context)

    // ---------------------------------------------------------------------
    // Shows
    // ---------------------------------------------------------------------

    override suspend fun getShow(id: String, refresh: Boolean): Show? = safely {
        if (id == VIDEOS_ID) return@safely videosShow()
        // The user's own (or their workspace's) show first, then a public one. A show the app API
        // reads but whose seasons and episodes it doesn't (someone else's public show) is read
        // through public_program() instead, which lists them.
        val own = ownShow(id)
        if (own != null && own.episodes.isNotEmpty()) return@safely own
        safely { api.publicProgram("show", id) }?.let { mapPublicShow(it) }?.takeIf { own == null || it.episodes.isNotEmpty() }
            ?: own
    }

    private suspend fun ownShow(id: String): Show? {
        if (!api.isSignedIn) return null
        val entity = safely { api.entity("spacify:show:$id") } ?: return null
        val show = mapShow(entity.row(), entity.str("label"))
        val (seasons, episodes) = coroutineScope {
            val seasons = async { safely { api.entitiesWhere("season", "show_id", show.id, "number") }.orEmpty() }
            val episodes = async { safely { api.entitiesWhere("episode", "show_id", show.id, "number") }.orEmpty() }
            seasons.await() to episodes.await()
        }
        attachSeasons(show, seasons.map { it.row() }, episodes.map { it.row().let { row -> row.str("season_id") to mapEpisode(row, null) } })
        return show
    }

    private fun mapPublicShow(json: JsonObject): Show {
        val show = mapShow(json, null)
        attachSeasons(show, json.list("seasons"), json.list("episodes").map { it.str("season_id") to mapEpisode(it, null) })
        return show
    }

    /**
     * Groups the episodes (each with its season id) into [show]'s seasons; episodes outside any season
     * (Spacify's seasons are optional) go in a season of their own named
     * after the show, first.
     */
    private fun attachSeasons(show: Show, seasonRows: List<JsonObject>, seasonEpisodes: List<Pair<String?, Episode>>) {
        val seasons = seasonRows.mapIndexed { index, row -> mapSeason(row, show, index) }
        val episodes = seasonEpisodes.map { it.second }
        // Episodes of a season that isn't listed count as loose.
        val known = seasons.map { it.id }.toSet()
        val bySeason = seasonEpisodes.groupBy({ (seasonId, _) -> seasonId?.takeIf { it in known } }, { it.second })
        val loose = bySeason[null].orEmpty()
        val all = mutableListOf<Season>()
        if (loose.isNotEmpty() || seasons.isEmpty()) {
            all.add(Season().apply {
                this.id = show.id
                slug = show.id
                name = show.name
                type = "season"
                number = 0
                uri = "stadius:season:${show.id}"
                this.show = show
                this.episodes = loose.toMutableList()
            })
        }
        for (season in seasons) {
            season.episodes = bySeason[season.id].orEmpty().toMutableList()
            all.add(season)
        }
        for (season in all) {
            season.episodes.forEach { episode ->
                episode.season = season
                episode.show = show
            }
        }
        show.seasons = all
        show.episodes = episodes.toMutableList()
    }

    /** Every standalone video (the user's, then public ones) as one show with one season. */
    private suspend fun videosShow(): Show {
        val show = Show().apply {
            id = VIDEOS_ID
            slug = VIDEOS_ID
            name = context.getString(R.string.spacify_videos)
            type = "show"
            isVideo = true
            uri = "stadius:show:$VIDEOS_ID"
            url = "https://${SpacifyServiceProvider.PLAY_HOST}/play"
        }
        val own = if (api.isSignedIn) {
            safely { api.entitiesWhere("video", null, null, "released_on") }.orEmpty().map { mapVideo(it.row(), it.str("label")) }
        } else {
            emptyList()
        }
        val public = safely { api.publicSearch("", "video", 100) }.orEmpty().map { mapVideoCard(it) }
        val videos = (own + public).distinctBy { it.id }
        val season = Season().apply {
            id = VIDEOS_ID
            slug = VIDEOS_ID
            name = show.name
            type = "season"
            number = 1
            uri = "stadius:season:$VIDEOS_ID"
            this.show = show
            episodes = videos.toMutableList()
        }
        videos.forEach {
            it.season = season
            it.show = show
        }
        show.seasons = mutableListOf(season)
        show.episodes = videos.toMutableList()
        return show
    }

    // ---------------------------------------------------------------------
    // Seasons
    // ---------------------------------------------------------------------

    override suspend fun getSeasonById(id: String): Season? = safely {
        if (id == VIDEOS_ID) return@safely videosShow().seasons.firstOrNull()
        if (api.isSignedIn) {
            safely { api.entity("spacify:season:$id") }?.row()?.str("show_id")?.let { showId ->
                getShow(showId, false)?.seasons?.firstOrNull { it.id == id }?.let { return@safely it }
            }
        }
        // A show's loose episodes are a season with the show's id.
        getShow(id, false)?.seasons?.firstOrNull { it.id == id }?.let { return@safely it }
        val showId = api.publicProgram("season", id)?.str("show_id") ?: return@safely null
        getShow(showId, false)?.seasons?.firstOrNull { it.id == id }
    }

    // ---------------------------------------------------------------------
    // Episodes and videos
    // ---------------------------------------------------------------------

    override suspend fun getEpisode(id: String, refresh: Boolean): Episode? = safely {
        if (id.startsWith(VIDEO_PREFIX)) return@safely getVideo(id.removePrefix(VIDEO_PREFIX))

        val own = if (api.isSignedIn) safely { api.entity("spacify:episode:$id") }?.row() else null
        if (own != null) {
            val episode = mapEpisode(own, own.obj("playback") ?: resolveOwnMedia(own.str("media_id")))
            placeInShow(episode, own.str("show_id"), own.str("season_id"))
            return@safely episode
        }
        val json = api.publicProgram("episode", id) ?: return@safely null
        val episode = mapEpisode(json, null)
        placeInShow(episode, json.str("show_id"), json.str("season_id"))
        episode
    }

    /** Sets [episode]'s show and season - EpisodeDetailsViewModel needs the show. */
    private suspend fun placeInShow(episode: Episode, showId: String?, seasonId: String?) {
        val show = showId?.let { getShow(it, false) } ?: Show().apply {
            this.id = showId ?: VIDEOS_ID
            slug = this.id
            name = episode.name
            type = "show"
            isVideo = true
        }
        val key = seasonId ?: show.id
        episode.show = show
        episode.season = show.seasons.firstOrNull { it.id == key } ?: show.seasons.firstOrNull()
    }

    /**
     * What the signed-in user uploaded, newest first; Library's "Uploads" tab:
     * their own `videos` rows (not other users' public ones) and the episodes
     * they uploaded into one of their shows (register_video makes an episode
     * instead of a video when given a show).
     */
    suspend fun getUploadedVideos(): List<Episode> = safely {
        if (!api.isSignedIn) return@safely emptyList()
        // getCurrentUser() remembers the user's id, which the query filters on.
        val userId = SpacifyAuth.userId(context) ?: getCurrentUser()?.id ?: return@safely emptyList()
        coroutineScope {
            val videos = async {
                safely { api.entitiesWhere("video", "user_id", userId, "created_at", descending = true) }.orEmpty()
                    .map { it.row() to mapVideo(it.row(), it.str("label")) }
            }
            val episodes = async {
                safely { api.entitiesWhere("episode", "user_id", userId, "created_at", descending = true) }.orEmpty()
                    .map { it.row() }
                    .filter { it.str("media_id") != null }
                    .map { it to mapEpisode(it, null) }
            }
            (videos.await() + episodes.await())
                .sortedByDescending { (row, _) -> row.str("created_at").orEmpty() }
                .map { it.second }
        }
    }.orEmpty()

    private suspend fun getVideo(key: String): Episode? {
        // A link (https://play.spacify.se/play/videos/<key>) can name the video by its slug.
        val uuid = if (UUID_PATTERN.matches(key) || !api.isSignedIn) key
            else safely { api.entitiesWhere("video", "slug", key, limit = 1) }?.firstOrNull()?.row()?.str("id") ?: key
        val own = if (api.isSignedIn && UUID_PATTERN.matches(uuid)) safely { api.entity("spacify:video:$uuid") } else null
        val video = if (own != null) {
            val row = own.row()
            mapVideo(row, own.str("label"), row.obj("playback") ?: resolveOwnMedia(row.str("media_id")))
        } else {
            api.publicProgram("video", uuid)?.let { mapVideo(it, null, it.obj("playback")) } ?: return null
        }
        val show = videosShow()
        video.show = show
        video.season = show.seasons.firstOrNull()
        return video
    }

    /** The playback of the user's media file [mediaId] (read through the app API), shaped like public_program()'s. */
    private suspend fun resolveOwnMedia(mediaId: String?): JsonObject? {
        mediaId ?: return null
        val media = safely { api.entity("spacify:media:$mediaId") }?.row() ?: return null
        return JsonObject().apply {
            media.str("kind")?.let { addProperty("kind", it) }
            media.str("mime_type")?.let { addProperty("mime_type", it) }
            val playbackId = media.str("mux_playback_id")
            when {
                media.str("provider") == "mux" ->
                    if (playbackId != null && media.str("mux_status") == "ready") {
                        addProperty("hls_url", "https://stream.mux.com/$playbackId.m3u8")
                    }
                media.str("source") == "link" -> media.str("url")?.let { addProperty("url", it) }
                else -> media.str("storage_path")?.let { addProperty("storage_path", it) }
            }
            media.str("provider")?.let { addProperty("provider", it) }
        }
    }

    override suspend fun getEnclosure(id: String): Enclosure? = safely {
        // VideoPlayerActivity resolves "skyloft:enclosure:<slug>" through
        // this; an enclosure's slug is its episode's id (see enclosureFor).
        val episode = getEpisode(id, false) ?: return@safely null
        episode.enclosure?.takeIf { it.url.startsWith("http") }?.also { it.consumable = episode }
    }

    // ---------------------------------------------------------------------
    // Verticals: 9:16 videos and interactive pages of shows and episodes
    // ---------------------------------------------------------------------

    /**
     * A show's or episode's published verticals, newest first: public ones (public_verticals()),
     * plus the signed-in user's own (their private shows', read through the app API).
     */
    override suspend fun getVerticals(type: String, id: String): List<Vertical> = safely {
        if (type !in setOf("show", "episode") || id == VIDEOS_ID || id.startsWith(VIDEO_PREFIX) || id.isBlank()) {
            return@safely emptyList()
        }
        coroutineScope {
            val public = async { safely { api.publicVerticals(type, id) }.orEmpty().map { mapVertical(it, it.obj("playback")) } }
            val own = async { ownVerticals(type, id) }
            newestFirst((own.await() + public.await()).distinctBy { it.id })
        }
    }.orEmpty()

    private suspend fun ownVerticals(type: String, id: String): List<Vertical> {
        if (!api.isSignedIn || !UUID_PATTERN.matches(id)) return emptyList()
        val now = Date()
        val rows = safely { api.entitiesWhere("vertical", "${type}_id", id, "published_at", descending = true) }.orEmpty()
            .map { it.row() }
            // Scheduled ones stay out of grids until they come out.
            .filter { row -> parseTimestamp(row.str("published_at"))?.after(now) != true }
        return coroutineScope {
            rows.map { row -> async { mapVertical(row, row.obj("playback") ?: resolveOwnMedia(row.str("media_id"))) } }.awaitAll()
        }
    }

    /**
     * A vertical (by uuid or slug) with its feed: public_vertical()'s, else - the signed-in user's own
     * vertical, e.g. on a private show - its episode's or show's verticals.
     */
    override suspend fun getVerticalFeed(key: String): VerticalFeed? = safely {
        safely { api.publicVertical(key) }?.let { json ->
            val current = mapVertical(json, json.obj("playback"))
            val items = json.list("feed").map { mapVertical(it, it.obj("playback")) }
            return@safely VerticalFeed(current, if (items.any { it.id == current.id }) items else listOf(current) + items)
        }
        if (!api.isSignedIn) return@safely null
        val entity = if (UUID_PATTERN.matches(key)) safely { api.entity("spacify:vertical:$key") }
            else safely { api.entitiesWhere("vertical", "slug", key, limit = 1) }?.firstOrNull()
        val row = entity?.row() ?: return@safely null
        val current = mapVertical(row, row.obj("playback") ?: resolveOwnMedia(row.str("media_id")))
        var items = current.episodeId?.let { getVerticals("episode", it) }.orEmpty()
        if (items.isEmpty()) items = current.showId?.let { getVerticals("show", it) }.orEmpty()
        VerticalFeed(current, if (items.any { it.id == current.id }) items else listOf(current) + items)
    }

    private fun newestFirst(verticals: List<Vertical>): List<Vertical> =
        verticals.sortedWith(compareByDescending<Vertical> { it.publishedAt?.time ?: 0L }.thenBy { it.id })

    /** A vertical from public_vertical(s)()'s cards or the app API's fields (with [playback] when its media was resolved). */
    private fun mapVertical(row: JsonObject, playback: JsonObject?): Vertical {
        val id = row.str("id") ?: row.str("entity_id") ?: ""
        val slug = row.str("slug") ?: id
        val isImage = playback?.str("kind") == "image"
        val address = playback?.let { play ->
            play.str("hls_url") ?: play.str("url") ?: play.str("storage_path")?.let { storageUrl(it, play.str("provider")) }
        }
        return Vertical(
            id = id,
            slug = slug,
            title = row.str("title") ?: "",
            description = row.str("description"),
            publishedAt = parseTimestamp(row.str("published_at")),
            imageUrl = imageUrlOf(row.obj("image"), playback.takeUnless { isImage }) ?: address.takeIf { isImage },
            videoUrl = address.takeUnless { isImage },
            pictureUrl = address.takeIf { isImage },
            interactiveUrl = row.str("interactive_url")?.takeIf { it.startsWith("https://") },
            showId = row.str("show_id"),
            showTitle = row.str("show_title"),
            episodeId = row.str("episode_id"),
            shareUrl = SpacifyServiceProvider.verticalUrl(slug),
        )
    }

    // ---------------------------------------------------------------------
    // Browse: the home hub and search
    // ---------------------------------------------------------------------

    override suspend fun getHub(id: String): Hub {
        val hub = Hub()
        hub.name = context.getString(R.string.spacify_hub_title)
        hub.canvasObjectType = "carousel"
        val (ownShows, ownVideos, publicShows, publicVideos) = coroutineScope {
            val ownShows = async {
                if (api.isSignedIn) safely { api.entitiesWhere("show", null, null) }.orEmpty().map { mapShow(it.row(), it.str("label")) }
                else emptyList()
            }
            val ownVideos = async {
                if (api.isSignedIn) safely { api.entitiesWhere("video", null, null) }.orEmpty().map { mapVideo(it.row(), it.str("label")) }
                else emptyList()
            }
            val publicShows = async { safely { api.publicSearch("", "show") }.orEmpty().map { mapShowCard(it) } }
            val publicVideos = async { safely { api.publicSearch("", "video") }.orEmpty().map { mapVideoCard(it) } }
            listOf(ownShows.await(), ownVideos.await(), publicShows.await(), publicVideos.await())
        }
        val shows = (ownShows + publicShows).distinctBy { it.id }
        val videos = (ownVideos + publicVideos).distinctBy { it.id }
        hub.description = context.getString(
            if (shows.isEmpty() && videos.isEmpty()) R.string.spacify_hub_empty else R.string.spacify_hub_description
        )
        hub.objects = (shows.map { blurb(it) } + videos.map { blurb(it) }).toMutableList()
        return hub
    }

    private fun blurb(node: Node): CanvasObject = CanvasObject().apply {
        canvasObjectType = "blurb"
        name = node.name
        description = node.description
        imageUrl = node.imageUrl
        uri = node.uri
    }

    override suspend fun search(q: String, type: String?): SearchResult? {
        val result = SearchResult()
        result.q = q
        if (q.isBlank()) return result
        val wantShows = type == null || type == "show"
        val wantEpisodes = type == null || type == "episode"
        coroutineScope {
            val own = async {
                if (!api.isSignedIn) return@async emptyList<JsonObject>()
                val types = listOfNotNull(
                    "show".takeIf { wantShows },
                    "episode".takeIf { wantEpisodes },
                    "video".takeIf { wantEpisodes }
                ).joinToString(",")
                safely { api.appGet("/entities/search", mapOf("query" to q, "types" to types, "limit" to "50")) }
                    ?.objects().orEmpty()
            }
            val public = async { safely { api.publicSearch(q, null, 100) }.orEmpty() }

            // Search hits are only type, URI and label: read each row (with its cover and playback)
            // so the results get their thumbnails, falling back to the bare hit.
            val ownNodes = own.await().take(MAX_OWN_HITS).map { hit ->
                async { ownSearchHit(hit) }
            }.mapNotNull { it.await() }
            for (node in ownNodes) {
                when (node) {
                    is Show -> result.shows.add(node)
                    is Episode -> result.episodes.add(node)
                }
            }
            for (card in public.await()) {
                when (card.str("entity_type")) {
                    "show" -> if (wantShows) result.shows.add(mapShowCard(card))
                    "video" -> if (wantEpisodes) result.episodes.add(mapVideoCard(card))
                    "episode" -> if (wantEpisodes) result.episodes.add(mapEpisodeCard(card))
                }
            }
        }
        result.shows = result.shows.distinctBy { it.id }.toMutableList()
        result.episodes = result.episodes.distinctBy { it.id }.toMutableList()
        return result
    }

    // ---------------------------------------------------------------------
    // Categories: Spacify's public content categories
    // ---------------------------------------------------------------------

    /** The top public categories, each a coloured box in the Categories tab. */
    override suspend fun getCategories(): List<Category>? = safely {
        api.publicContentCategories().map { mapCategory(it) }
    }

    /**
     * A public category (by uuid or slug) with its sub categories, and the public shows and the
     * episodes and videos filed under it.
     */
    override suspend fun getCategory(id: String): Category? = safely {
        val json = api.publicContentCategory(id) ?: return@safely null
        mapCategory(json).apply {
            categories = json.list("categories").map { mapCategory(it) }.toMutableList()
            shows = json.list("shows").map { mapShowCard(it) }.distinctBy { it.id }.toMutableList()
            episodes = json.list("episodes").map {
                if (it.str("type") == "video") mapVideo(it, null, it.obj("playback")) else mapEpisode(it, null)
            }.toMutableList()
        }
    }

    private fun mapCategory(json: JsonObject): Category = Category().apply {
        val categoryId = json.str("id") ?: ""
        id = categoryId
        slug = json.str("slug") ?: categoryId
        type = "category"
        categoryType = "category"
        name = json.str("name") ?: ""
        description = json.str("description") ?: ""
        json.str("color")?.let { colorHex = it }
        uri = "stadius:category:$categoryId"
        url = "https://${SpacifyConfig.siteDomain}/content-category/${URLEncoder.encode(slug, "UTF-8")}"
        imageUrlOf(json.obj("image"), null)?.let { imageUrl = it }
    }

    /** A search hit of the user's ({type, uri, label}) as a show or episode, with its cover when the row can be read. */
    private suspend fun ownSearchHit(hit: JsonObject): Node? {
        val uri = hit.str("uri") ?: return null
        val key = uri.substringAfterLast(':')
        val label = hit.str("label") ?: ""
        val type = hit.str("type") ?: return null
        if (type !in setOf("show", "episode", "video")) return null
        val entity = safely { api.entity(uri) }
        if (entity != null) {
            val row = entity.row()
            return when (type) {
                "show" -> mapShow(row, entity.str("label"))
                "episode" -> mapEpisode(row, null)
                else -> mapVideo(row, entity.str("label"))
            }
        }
        return when (type) {
            "show" -> Show().apply { fill(this, "show", key, label, null) }
            "episode" -> Episode().apply { fill(this, "episode", key, label, null) }
            else -> Episode().apply { fill(this, "episode", VIDEO_PREFIX + key, label, null) }
        }
    }

    // ---------------------------------------------------------------------
    // Mapping: Spacify rows (public_program() or the app API's fields) -> Stadius models
    // ---------------------------------------------------------------------

    /**
     * The app API's entities carry their columns under "fields", with their
     * cover and media playback beside them; public_program()'s rows have all
     * of it at the top, the cover as "image". This gives both the latter shape.
     */
    private fun JsonObject.row(): JsonObject {
        val fields = obj("fields") ?: return this
        return fields.deepCopy().also { row ->
            obj("cover")?.let { row.add("image", it) }
            obj("playback")?.let { row.add("playback", it) }
            str("availability")?.let { row.addProperty("availability", it) }
        }
    }

    private fun fill(node: Node, type: String, id: String, name: String, description: String?, slug: String? = null) {
        node.id = id
        node.slug = id
        node.type = type
        node.name = name
        node.description = description ?: ""
        node.isVideo = true
        node.uri = "stadius:$type:$id"
        node.url = webUrl(type, id, slug?.takeIf { it.isNotBlank() })
    }

    /**
     * The entity's public address: shows, episodes and videos have a Play
     * page on Spacify Play's site (https://play.spacify.se/play/videos/<slug>,
     * which also opens in the app), seasons their page on app.spacify.se
     * (see Spacify's ENTITY_ROUTES). [slug] is used in place of the id when known.
     */
    private fun webUrl(type: String, id: String, slug: String?): String {
        val (entityType, uuid) = if (id.startsWith(VIDEO_PREFIX)) "video" to id.removePrefix(VIDEO_PREFIX) else type to id
        val key = URLEncoder.encode(slug ?: uuid, "UTF-8")
        return when {
            uuid == VIDEOS_ID -> "https://${SpacifyServiceProvider.PLAY_HOST}/play"
            entityType == "video" -> "https://${SpacifyServiceProvider.PLAY_HOST}/play/videos/$key"
            entityType == "episode" -> "https://${SpacifyServiceProvider.PLAY_HOST}/play/episodes/$key"
            entityType == "show" -> "https://${SpacifyServiceProvider.PLAY_HOST}/play/shows/$key"
            else -> "https://${SpacifyConfig.siteDomain}/$entityType/$key"
        }
    }

    private fun mapShow(row: JsonObject, label: String?): Show = Show().apply {
        fill(this, "show", row.str("id") ?: row.str("entity_id") ?: "", row.str("title") ?: label ?: "", row.str("description"))
        imageUrlOf(row.obj("image"), null)?.let { imageUrl = it }
        editUri = ownUri(row, "show", id)
    }

    private fun mapShowCard(card: JsonObject): Show = Show().apply {
        fill(this, "show", card.str("entity_id") ?: "", card.str("title") ?: "", card.str("description"))
        imageUrlOf(card.obj("image"), null)?.let { imageUrl = it }
    }

    private fun mapSeason(row: JsonObject, show: Show, index: Int): Season = Season().apply {
        val number = row.long("number")?.toInt() ?: (index + 1)
        fill(this, "season", row.str("id") ?: "", row.str("title") ?: context.getString(R.string.spacify_season, number), row.str("description"))
        this.number = number
        this.show = show
    }

    /**
     * An episode, from public_program() (with "playback") or the app API's
     * fields (with [playback] when its media was resolved).
     */
    private fun mapEpisode(row: JsonObject, playback: JsonObject?): Episode = Episode().apply {
        val episodeId = row.str("id") ?: ""
        fill(this, "episode", episodeId, row.str("title") ?: "", row.str("description"))
        number = row.long("number")?.toInt() ?: 0
        duration = row.long("duration_seconds") ?: 0L
        published = parseDate(row.str("aired_on")) ?: parseTimestamp(row.str("published_at"))
        released = parseDate(row.str("aired_on"))
        applyWindow(this, row)
        editUri = ownUri(row, "episode", episodeId)
        val play = playback ?: row.obj("playback")
        imageUrlOf(row.obj("image"), play)?.let { imageUrl = it }
        enclosureFor(this, play, row.str("media_id"))
    }

    private fun mapEpisodeCard(card: JsonObject): Episode = Episode().apply {
        fill(this, "episode", card.str("entity_id") ?: "", card.str("title") ?: "", card.str("description"))
        imageUrlOf(card.obj("image"), null)?.let { imageUrl = it }
        applyWindow(this, card)
        // public_entity_search() cards have no file; getEnclosure() resolves it on play.
        enclosureFor(this, null, "card")
    }

    private fun mapVideo(row: JsonObject, label: String?, playback: JsonObject? = null): Episode = Episode().apply {
        val uuid = row.str("id") ?: row.str("entity_id") ?: ""
        fill(this, "episode", VIDEO_PREFIX + uuid, row.str("title") ?: label ?: "", row.str("description"), row.str("slug"))
        duration = row.long("duration_seconds") ?: 0L
        published = parseDate(row.str("released_on")) ?: parseTimestamp(row.str("published_at"))
        released = parseDate(row.str("released_on"))
        applyWindow(this, row)
        editUri = ownUri(row, "video", uuid)
        val play = playback ?: row.obj("playback")
        imageUrlOf(row.obj("image"), play)?.let { imageUrl = it }
        enclosureFor(this, play, row.str("media_id"))
    }

    private fun mapVideoCard(card: JsonObject): Episode = Episode().apply {
        fill(this, "episode", VIDEO_PREFIX + (card.str("entity_id") ?: ""), card.str("title") ?: "", card.str("description"), card.str("slug"))
        imageUrlOf(card.obj("image"), null)?.let { imageUrl = it }
        applyWindow(this, card)
        enclosureFor(this, null, "card")
    }

    /**
     * Gives [episode] its enclosure: the file's HLS stream on Mux, its link or
     * its place in storage. When the file isn't known yet ([playback] is null
     * but there is a [mediaId]), the enclosure is a placeholder so the play
     * button shows; [getEnclosure] resolves the real address on play.
     */
    private fun enclosureFor(episode: Episode, playback: JsonObject?, mediaId: String?) {
        // Upcoming and expired episodes don't play (the server hands out no playback for them either).
        if (episode.isUpcoming || episode.isExpired) {
            episode.enclosure = null
            episode.enclosures = mutableListOf()
            return
        }
        val address = playback?.let { playableUrl(it) }
        if (address == null && mediaId == null) return
        val enclosure = Enclosure().apply {
            id = episode.id
            slug = episode.id
            type = "enclosure"
            name = episode.name
            url = address?.first ?: "spacify:${episode.type}:${episode.id}"
            contentType = address?.second ?: HLS_CONTENT_TYPE
        }
        episode.enclosure = enclosure
        episode.enclosures = mutableListOf(enclosure)
    }

    /**
     * The URL to play and its content type: video/... (VideoPlayerActivity, HLS included), or
     * audio/... for an audio-only file (the media kind "audio", e.g. a Mux audio-only stream),
     * which plays in the persistent audio player above the tab bar.
     */
    private fun playableUrl(playback: JsonObject): Pair<String, String>? {
        val audio = playback.str("kind") == "audio"
        playback.str("hls_url")?.let { return it to if (audio) AUDIO_HLS_CONTENT_TYPE else HLS_CONTENT_TYPE }
        val url = playback.str("url") ?: playback.str("storage_path")?.let { storageUrl(it, playback.str("provider")) } ?: return null
        val type = if (audio) {
            playback.str("mime_type")?.takeIf { it.startsWith("audio/") } ?: "audio/mpeg"
        } else {
            playback.str("mime_type")?.takeIf { it.startsWith("video/") } ?: "video/mp4"
        }
        return url to type
    }

    /** A cover (public_program()/public_entity_search()'s "image", the app API's "cover"), else a frame of a Mux video. */
    private fun imageUrlOf(image: JsonObject?, playback: JsonObject?): String? {
        if (image != null) {
            val muxId = image.str("mux_playback_id")
            when {
                image.str("provider") == "mux" && muxId != null -> return "https://image.mux.com/$muxId/thumbnail.jpg"
                image.str("source") == "link" -> image.str("url")?.let { return it }
                else -> image.str("storage_path")?.let { return storageUrl(it, image.str("provider")) }
            }
        }
        // Audio-only streams have no frames: fall back to the show's image (Node.imageUrl).
        if (playback?.str("kind") == "audio") return null
        val hls = playback?.str("hls_url") ?: return null
        val playbackId = hls.removePrefix("https://stream.mux.com/").substringBefore('.')
        return "https://image.mux.com/$playbackId/thumbnail.jpg"
    }

    /** A file in Spacify's storage: the public media bucket, or a signed-URL redirect for Google Cloud Storage. */
    private fun storageUrl(path: String, provider: String?): String =
        if (provider == "gcs") "${SpacifyConfig.dbUrl}/functions/v1/media-file?path=${URLEncoder.encode(path, "UTF-8")}"
        else "${SpacifyConfig.dbUrl}/storage/v1/object/public/media/$path"

    /**
     * The publish window of an episode or video (public_program()'s and the
     * cards' published_at/unpublished_at/availability, or the app API's
     * fields): upcoming and expired ones are shown as such and don't play.
     */
    private fun applyWindow(episode: Episode, row: JsonObject) {
        episode.availableFrom = parseTimestamp(row.str("published_at"))
        episode.availableUntil = parseTimestamp(row.str("unpublished_at"))
        val now = Date()
        episode.availability = row.str("availability") ?: when {
            episode.availableUntil?.let { !it.after(now) } == true -> "expired"
            episode.availableFrom?.after(now) == true -> "upcoming"
            episode.availableFrom != null || episode.availableUntil != null -> "available"
            else -> null
        }
    }

    /** spacify:<type>:<id> when [row] (the app API's fields) is the signed-in user's, so the app offers to edit it. */
    private fun ownUri(row: JsonObject, type: String, id: String): String? {
        val owner = row.str("user_id") ?: return null
        if (id.isBlank() || owner != SpacifyAuth.userId(context)) return null
        if (!SpacifyAuth.hasScope(context, SpacifyAuth.SCOPE_ENTITIES_WRITE)) return null
        return "spacify:$type:$id"
    }

    private fun parseDate(value: String?): Date? = value?.let {
        try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(it.take(10))
        } catch (e: Exception) {
            null
        }
    }
}
