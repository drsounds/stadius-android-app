package se.stadius.app.service

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import se.stadius.app.BuildConfig
import se.stadius.app.models.*
import se.stadius.app.service.soundcloud.SoundCloudApi
import se.stadius.app.service.soundcloud.SoundCloudPlaylist
import se.stadius.app.service.soundcloud.SoundCloudTrack
import se.stadius.app.service.soundcloud.SoundCloudUser

/**
 * StadiusService backed by SoundCloud's API v2 (api-v2.soundcloud.com) -
 * the undocumented one soundcloud.com's own web client uses. SoundCloud
 * closed public API registration in 2015, so - like most third-party
 * SoundCloud clients - this authenticates every call with a client_id
 * scraped from that web client's own JS bundle rather than a registered app
 * key (see [BuildConfig.SOUNDCLOUD_CLIENT_ID] and the Local setup section of
 * the README).
 *
 * Provides music ([MusicStadiusService]): a SoundCloud track is a [Track],
 * a playlist/set is a [Release]. It also implements [BrowseStadiusService]
 * so tracks and sets are discoverable through search - e.g. from the "Add to
 * playlist" dialog (see se.stadius.app.features.add_playlist_entry).
 *
 * Playing a track needs an extra request per stream: [SoundCloudApi.getTrack]
 * only returns transcoding *endpoints* (see [SoundCloudTrack.media]), not a
 * direct url - GETting one of those with the client_id returns the actual
 * signed CDN url, which ExoPlayer can then play directly. That extra round
 * trip only happens in [getTrack] (see [mapTrack]'s `resolveStream`): a
 * track nested in a release's track list, a search result, or an
 * ISRC/name lookup are metadata only, since tapping any of them navigates to
 * `track/<id>` (see se.stadius.app.ui.component.GenericRow), which reloads
 * the full track - stream included - through [getTrack] again.
 */
class SoundCloudStadiusService(private val context: Context) : MusicStadiusService, BrowseStadiusService {

    companion object {
        const val ID = "soundcloud"
        private const val BASE_URL = "https://api-v2.soundcloud.com/"
    }

    override val id = ID
    override val name = "SoundCloud"

    private val clientId: String = BuildConfig.SOUNDCLOUD_CLIENT_ID

    private val gson = Gson()

    private val api: SoundCloudApi by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            })
            .build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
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
    // Tracks
    // ---------------------------------------------------------------------

    override suspend fun getTrack(id: String): Track? = safely {
        if (clientId.isBlank()) return@safely null
        val resource = fetchTrackResource(id) ?: return@safely null
        mapTrack(resource, resolveStream = true)
    }

    private suspend fun fetchTrackResource(reference: String): SoundCloudTrack? =
        if (reference.toLongOrNull() != null) {
            api.getTrack(reference, clientId = clientId)
        } else {
            resolvePermalink(reference)?.let { gson.fromJson(it, SoundCloudTrack::class.java) }
        }

    /** Resolves a soundcloud.com permalink URL, or a bare "artist/track-slug" reference, to its raw JSON resource. */
    private suspend fun resolvePermalink(reference: String): JsonObject? {
        val url = if (reference.startsWith("http", ignoreCase = true)) reference else "https://soundcloud.com/$reference"
        return api.resolve(url, clientId)
    }

    /**
     * Maps a SoundCloud track resource to a [Track]. [resolveStream] resolves
     * the actual playable CDN url (an extra request) - see the class doc for
     * when that's needed.
     */
    private suspend fun mapTrack(resource: SoundCloudTrack, resolveStream: Boolean, release: Release? = null, index: Int = 0): Track {
        val track = Track()
        val trackId = (resource.id ?: 0L).toString()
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
        if (resolveStream) {
            resolveEnclosure(resource)?.let {
                track.enclosure = it
                track.enclosures = mutableListOf(it)
            }
        }
        return track
    }

    private fun mapArtist(artist: SoundCloudUser): Creator {
        val creator = Creator()
        val artistId = (artist.id ?: 0L).toString()
        creator.id = artistId
        creator.slug = artistId
        creator.name = artist.username ?: ""
        creator.type = "creator"
        artist.avatar_url?.let { artworkUrl(it)?.let { url -> creator.imageUrl = url } }
        artist.permalink_url?.let { creator.url = it }
        return creator
    }

    /**
     * Resolves the track's playable stream, preferring a progressive (plain
     * mp3) transcoding - directly playable, no container demuxing needed -
     * and falling back to HLS (which ExoPlayer also plays) for tracks that
     * only offer that. Returns null for a track with no available
     * transcoding (e.g. Go+-only), leaving the mapped [Track] unplayable
     * rather than broken.
     */
    private suspend fun resolveEnclosure(resource: SoundCloudTrack): Enclosure? {
        val transcodings = resource.media?.transcodings.orEmpty()
        val transcoding = transcodings.firstOrNull { it.format?.protocol == "progressive" }
            ?: transcodings.firstOrNull { it.format?.protocol == "hls" }
            ?: return null
        val endpoint = transcoding.url ?: return null
        val streamUrl = safely { api.resolveStreamUrl(endpoint, clientId).url } ?: return null

        val trackId = (resource.id ?: 0L).toString()
        val enclosure = Enclosure()
        enclosure.id = trackId
        enclosure.slug = trackId
        enclosure.type = "enclosure"
        enclosure.contentType = if (transcoding.format?.protocol == "hls") "audio/x-mpegURL" else "audio/mpeg"
        enclosure.url = streamUrl
        return enclosure
    }

    // SoundCloud artwork/avatar urls default to a small "-large" variant;
    // every size soundcloud.com itself serves is documented as a suffix
    // swap on that same url, so ask for a bigger one instead of a second
    // request.
    private fun artworkUrl(url: String?): String? = url?.replace("-large.", "-t500x500.")

    // ---------------------------------------------------------------------
    // Releases == playlists/sets
    // ---------------------------------------------------------------------

    override suspend fun getRelease(id: String): Release? = safely {
        if (clientId.isBlank()) return@safely null
        val resource = fetchPlaylistResource(id) ?: return@safely null
        mapRelease(resource)
    }

    private suspend fun fetchPlaylistResource(reference: String): SoundCloudPlaylist? =
        if (reference.toLongOrNull() != null) {
            api.getPlaylist(reference, clientId = clientId)
        } else {
            resolvePermalink(reference)?.let { gson.fromJson(it, SoundCloudPlaylist::class.java) }
        }

    private suspend fun mapRelease(resource: SoundCloudPlaylist): Release {
        val release = Release()
        val releaseId = (resource.id ?: 0L).toString()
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
        if (clientId.isBlank() || isrc.isBlank()) return@safely null
        api.searchTracks(isrc, limit = 10, clientId = clientId).collection.orEmpty()
            .firstOrNull { it.publisher_metadata?.isrc.equals(isrc, ignoreCase = true) }
            ?.let { mapTrack(it, resolveStream = false) }
    }

    override suspend fun lookupByName(
        artist: String,
        release: String?,
        track: Int?,
        name: String?,
        version: String?
    ): Track? = safely {
        if (clientId.isBlank()) return@safely null
        val q = listOfNotNull(artist, name ?: release).joinToString(" ")
        if (q.isBlank()) return@safely null
        api.searchTracks(q, limit = 10, clientId = clientId).collection.orEmpty()
            .firstOrNull { resource ->
                val title = resource.title.orEmpty()
                val artistName = resource.user?.username.orEmpty()
                artistName.contains(artist, ignoreCase = true) && (name == null || title.contains(name, ignoreCase = true))
            }
            ?.let { mapTrack(it, resolveStream = false) }
    }

    /**
     * SoundCloud's v2 API has no documented endpoint for anonymously
     * registering a play (its own web client's client-side play counting
     * isn't part of the reverse-engineered surface this service relies on -
     * see the class doc), so this is a no-op like [MusicStadiusService]'s
     * default lookups: no stream record to hand back.
     */
    override suspend fun registerStream(uri: String): Stream? = null

    // ---------------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------------

    override suspend fun getHub(id: String): Hub? = null

    override suspend fun search(q: String, type: String?): SearchResult? {
        val result = SearchResult()
        result.q = q
        if (clientId.isBlank() || q.isBlank()) return result
        if (type == null || type == "track") {
            safely { api.searchTracks(q, limit = 25, clientId = clientId).collection }.orEmpty()
                .forEach { result.tracks.add(mapTrack(it, resolveStream = false)) }
        }
        if (type == null || type == "release") {
            safely { api.searchPlaylists(q, limit = 25, clientId = clientId).collection }.orEmpty()
                .forEach { result.releases.add(mapRelease(it)) }
        }
        return result
    }
}
