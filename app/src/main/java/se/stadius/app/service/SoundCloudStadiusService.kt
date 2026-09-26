package se.stadius.app.service

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import se.stadius.app.BuildConfig
import se.stadius.app.models.*
import se.stadius.app.service.soundcloud.SoundCloudApi
import se.stadius.app.service.soundcloud.SoundCloudPlaylist
import se.stadius.app.service.soundcloud.SoundCloudStreams
import se.stadius.app.service.soundcloud.SoundCloudTokenResponse
import se.stadius.app.service.soundcloud.SoundCloudTrack
import se.stadius.app.service.soundcloud.SoundCloudUser
import java.util.concurrent.TimeUnit

/**
 * StadiusService backed by SoundCloud's *official* public API
 * (https://developers.soundcloud.com, https://api.soundcloud.com) - not the
 * unofficial, reverse-engineered api-v2.soundcloud.com the web client itself
 * uses. Registering an app needs a SoundCloud Artist Pro subscription
 * (via https://soundcloud.com/you/apps or the `sc-api-auth.mjs` CLI in
 * https://github.com/soundcloud/api); see the Local setup section of the
 * README for [BuildConfig.SOUNDCLOUD_CLIENT_ID]/[BuildConfig.SOUNDCLOUD_CLIENT_SECRET].
 *
 * Authenticates with OAuth 2.1's client_credentials grant against
 * `secure.soundcloud.com/oauth/token`: app-level access to public resources
 * (search, resolve, track/playlist metadata, streams) with no per-user
 * sign-in, so there's nothing for this service to expose through
 * [StadiusService.authMethod]. The resulting token is cached and reused
 * ([ensureAccessToken]) rather than requested per call - SoundCloud
 * rate-limits token issuance (50 tokens/12h per app) far tighter than the
 * API itself.
 *
 * Provides music ([MusicStadiusService]): a SoundCloud track is a [Track],
 * a playlist is a [Release]. It also implements [BrowseStadiusService] so
 * tracks and playlists are discoverable through search - e.g. from the
 * "Add to playlist" dialog (see se.stadius.app.features.add_playlist_entry).
 *
 * Playing a track needs a second call: [SoundCloudApi.getTrack] only
 * returns metadata, not a playable url - [SoundCloudApi.getStreams] is a
 * separate, OAuth-gated endpoint for that (see [resolveEnclosure]). That
 * only happens in [getTrack] (see [mapTrack]'s `resolveStream`): a track
 * nested in a release's track list, a search result, or an ISRC/name lookup
 * are metadata only, since tapping any of them navigates to `track/<id>`
 * (see se.stadius.app.ui.component.GenericRow), which reloads the full
 * track - stream included - through [getTrack] again. The stream urls
 * SoundCloud hands back have themselves been reported to require the same
 * OAuth header to fetch (see [Enclosure.httpHeaders], which
 * [se.stadius.app.service.AudioPlayerService] attaches when playing), on
 * top of whatever signing SoundCloud's CDN already does.
 */
class SoundCloudStadiusService(private val context: Context) : MusicStadiusService, BrowseStadiusService {

    companion object {
        const val ID = "soundcloud"
        private const val API_BASE_URL = "https://api.soundcloud.com/"
        private const val TOKEN_URL = "https://secure.soundcloud.com/oauth/token"
        // Refresh a little before actual expiry so a call never race the token dying mid-flight.
        private const val EXPIRY_SAFETY_MARGIN_MS = 30_000L
    }

    override val id = ID
    override val name = "SoundCloud"

    private val clientId: String = BuildConfig.SOUNDCLOUD_CLIENT_ID
    private val clientSecret: String = BuildConfig.SOUNDCLOUD_CLIENT_SECRET

    private val gson = Gson()
    private val tokenMutex = Mutex()
    private var accessToken: String? = null
    private var accessTokenExpiresAt: Long = 0L

    private val tokenHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .build()
    }

    private val api: SoundCloudApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .build()
        Retrofit.Builder()
            .baseUrl(API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SoundCloudApi::class.java)
    }

    /** Runs a SoundCloud API call, turning network/API failures into a null result instead of a crash. */
    private suspend fun <T> safely(block: suspend () -> T): T? = try {
        block()
    } catch (e: Exception) {
        null
    }

    // ---------------------------------------------------------------------
    // OAuth 2.1 client_credentials - see the class doc.
    // ---------------------------------------------------------------------

    /** A cached, still-valid access token, fetching a new one only if there isn't one. */
    private suspend fun ensureAccessToken(): String? {
        if (clientId.isBlank() || clientSecret.isBlank()) return null
        accessToken?.let { if (System.currentTimeMillis() < accessTokenExpiresAt) return it }
        return tokenMutex.withLock {
            accessToken?.let { if (System.currentTimeMillis() < accessTokenExpiresAt) return@withLock it }
            fetchAccessToken()
        }
    }

    private fun fetchAccessToken(): String? {
        val body = FormBody.Builder()
            .add("grant_type", "client_credentials")
            .add("client_id", clientId)
            .add("client_secret", clientSecret)
            .build()
        val request = Request.Builder().url(TOKEN_URL).post(body).build()
        return try {
            tokenHttpClient.newCall(request).execute().use { response ->
                val responseBody = response.body ?: return null
                if (!response.isSuccessful) return null
                val token = gson.fromJson(responseBody.charStream(), SoundCloudTokenResponse::class.java)
                val accessToken = token.access_token ?: return null
                val expiresInMs = TimeUnit.SECONDS.toMillis(token.expires_in ?: 0L)
                this.accessToken = accessToken
                this.accessTokenExpiresAt = System.currentTimeMillis() + expiresInMs - EXPIRY_SAFETY_MARGIN_MS
                accessToken
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Attaches the OAuth token to every call; on a 401 (an expired/invalid token), fetches a fresh one and retries once. */
    private inner class AuthInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val token = runBlocking { ensureAccessToken() }
            val response = chain.proceed(if (token != null) authorize(chain.request(), token) else chain.request())
            if (response.code != 401) return response
            val freshToken = runBlocking {
                accessToken = null
                ensureAccessToken()
            } ?: return response
            response.close()
            return chain.proceed(authorize(chain.request(), freshToken))
        }

        private fun authorize(request: Request, token: String): Request =
            request.newBuilder().header("Authorization", "OAuth $token").build()
    }

    // ---------------------------------------------------------------------
    // Tracks
    // ---------------------------------------------------------------------

    override suspend fun getTrack(id: String): Track? = safely {
        val resource = fetchTrackResource(id) ?: return@safely null
        mapTrack(resource, resolveStream = true)
    }

    private suspend fun fetchTrackResource(reference: String): SoundCloudTrack? =
        if (reference.toLongOrNull() != null) {
            api.getTrack(trackUrn(reference))
        } else {
            resolvePermalink(reference)?.let { gson.fromJson(it, SoundCloudTrack::class.java) }
        }

    /** Resolves a soundcloud.com permalink URL, or a bare "artist/track-slug" reference, to its raw JSON resource. */
    private suspend fun resolvePermalink(reference: String): JsonObject? {
        val url = if (reference.startsWith("http", ignoreCase = true)) reference else "https://soundcloud.com/$reference"
        return safely { api.resolve(url) }
    }

    private fun trackUrn(id: String): String = if (id.startsWith("soundcloud:tracks:")) id else "soundcloud:tracks:$id"
    private fun playlistUrn(id: String): String = if (id.startsWith("soundcloud:playlists:")) id else "soundcloud:playlists:$id"

    /** The bare numeric id Stadius routes/uris use, out of a track/playlist "soundcloud:tracks:123" urn. */
    private fun bareId(urn: String?): String = urn?.substringAfterLast(':') ?: ""

    /**
     * Maps a SoundCloud track resource to a [Track]. [resolveStream] resolves
     * the actual playable url (an extra request) - see the class doc for
     * when that's needed.
     */
    private suspend fun mapTrack(resource: SoundCloudTrack, resolveStream: Boolean, release: Release? = null, index: Int = 0): Track {
        val track = Track()
        val trackId = bareId(resource.urn)
        track.id = trackId
        track.slug = trackId
        track.name = resource.title ?: ""
        track.description = resource.description ?: ""
        track.type = "track"
        track.number = index + 1
        track.duration = (resource.duration ?: 0L) / 1000
        artworkUrl(resource.artwork_url)?.let { track.imageUrl = it }
        track.uri = "stadius:track:$trackId"
        resource.permalink_url?.let { track.url = it }
        resource.user?.let { track.creators.add(mapArtist(it)) }
        if (release != null) track.release = release
        if (resolveStream && resource.urn != null) {
            resolveEnclosure(resource.urn, trackId)?.let {
                track.enclosure = it
                track.enclosures = mutableListOf(it)
            }
        }
        return track
    }

    private fun mapArtist(artist: SoundCloudUser): Creator {
        val creator = Creator()
        val artistId = bareId(artist.urn)
        creator.id = artistId
        creator.slug = artistId
        creator.name = artist.username ?: ""
        creator.type = "creator"
        artist.avatar_url?.let { artworkUrl(it)?.let { url -> creator.imageUrl = url } }
        artist.permalink_url?.let { creator.url = it }
        return creator
    }

    /**
     * Resolves the track's playable stream via [SoundCloudApi.getStreams],
     * preferring the current AAC HLS format and falling back through the
     * formats SoundCloud is retiring, down to a short preview for a
     * track/tier that offers nothing else (see [SoundCloudStreams]).
     * [Enclosure.httpHeaders] carries the same OAuth header this request
     * used, in case the returned CDN url needs it too - see the class doc.
     */
    private suspend fun resolveEnclosure(trackUrn: String, trackId: String): Enclosure? {
        val token = ensureAccessToken()
        val streams = safely { api.getStreams(trackUrn) } ?: return null
        val (streamUrl, contentType) = listOfNotNull(
            streams.hls_aac_160_url?.let { it to "audio/x-mpegURL" },
            streams.hls_aac_96_url?.let { it to "audio/x-mpegURL" },
            streams.hls_mp3_128_url?.let { it to "audio/x-mpegURL" },
            streams.preview_mp3_128_url?.let { it to "audio/mpeg" }
        ).firstOrNull() ?: return null

        val enclosure = Enclosure()
        enclosure.id = trackId
        enclosure.slug = trackId
        enclosure.type = "enclosure"
        enclosure.contentType = contentType
        enclosure.url = streamUrl
        if (token != null) {
            enclosure.httpHeaders = mapOf("Authorization" to "OAuth $token")
        }
        return enclosure
    }

    // SoundCloud artwork/avatar urls default to a small "-large" variant;
    // every size soundcloud.com itself serves is documented as a suffix
    // swap on that same url, so ask for a bigger one instead of a second
    // request.
    private fun artworkUrl(url: String?): String? = url?.replace("-large.", "-t500x500.")

    // ---------------------------------------------------------------------
    // Releases == playlists
    // ---------------------------------------------------------------------

    override suspend fun getRelease(id: String): Release? = safely {
        val resource = fetchPlaylistResource(id) ?: return@safely null
        mapRelease(resource)
    }

    private suspend fun fetchPlaylistResource(reference: String): SoundCloudPlaylist? =
        if (reference.toLongOrNull() != null) {
            api.getPlaylist(playlistUrn(reference))
        } else {
            resolvePermalink(reference)?.let { gson.fromJson(it, SoundCloudPlaylist::class.java) }
        }

    private suspend fun mapRelease(resource: SoundCloudPlaylist): Release {
        val release = Release()
        val releaseId = bareId(resource.urn)
        release.id = releaseId
        release.slug = releaseId
        release.name = resource.title ?: ""
        release.description = resource.description ?: ""
        release.type = "release"
        release.isPlayable = true
        artworkUrl(resource.artwork_url)?.let { release.imageUrl = it }
        release.uri = "stadius:release:$releaseId"
        resource.permalink_url?.let { release.url = it }
        resource.user?.let { release.creators.add(mapArtist(it)) }
        release.tracks = resource.tracks.orEmpty()
            .mapIndexed { index, trackResource -> mapTrack(trackResource, resolveStream = false, release = release, index = index) }
            .toMutableList()
        return release
    }

    // ---------------------------------------------------------------------
    // ISRC / name lookup - see MusicStadiusService and PlaylistEntryResolver.
    // Metadata only (resolveStream = false): these feed a playlist row's
    // display, not playback directly - see the class doc.
    // ---------------------------------------------------------------------

    override suspend fun lookupByIsrc(isrc: String): Track? = safely {
        if (isrc.isBlank()) return@safely null
        api.searchTracks(isrc, limit = 10).collection.orEmpty()
            .firstOrNull { it.isrc.equals(isrc, ignoreCase = true) }
            ?.let { mapTrack(it, resolveStream = false) }
    }

    override suspend fun lookupByName(
        artist: String,
        release: String?,
        track: Int?,
        name: String?,
        version: String?
    ): Track? = safely {
        val q = listOfNotNull(artist, name ?: release).joinToString(" ")
        if (q.isBlank()) return@safely null
        api.searchTracks(q, limit = 10).collection.orEmpty()
            .firstOrNull { resource ->
                val title = resource.title.orEmpty()
                val artistName = resource.user?.username.orEmpty()
                artistName.contains(artist, ignoreCase = true) && (name == null || title.contains(name, ignoreCase = true))
            }
            ?.let { mapTrack(it, resolveStream = false) }
    }

    /**
     * SoundCloud's official API has no endpoint for registering a play (see
     * its OpenAPI spec) - the closest thing, `playback_count` on a track, is
     * read-only - so this is a no-op like [MusicStadiusService]'s default
     * lookups: no stream record to hand back.
     */
    override suspend fun registerStream(uri: String): Stream? = null

    // ---------------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------------

    override suspend fun getHub(id: String): Hub? = null

    override suspend fun search(q: String, type: String?): SearchResult? {
        val result = SearchResult()
        result.q = q
        if (q.isBlank()) return result
        if (type == null || type == "track") {
            safely { api.searchTracks(q, limit = 25).collection }.orEmpty()
                .forEach { result.tracks.add(mapTrack(it, resolveStream = false)) }
        }
        if (type == null || type == "release") {
            safely { api.searchPlaylists(q, limit = 25).collection }.orEmpty()
                .forEach { result.releases.add(mapRelease(it)) }
        }
        return result
    }
}
