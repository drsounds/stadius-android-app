package se.stadius.app.service.soundcloud

import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit client for SoundCloud's official public API
 * (https://developers.soundcloud.com/docs/api/reference). Every call needs
 * an `Authorization: OAuth <token>` header - added by an OkHttp interceptor
 * in SoundCloudStadiusService, not repeated as a parameter here - since the
 * API has no unauthenticated key/client_id query param the way the old,
 * unofficial API v2 did.
 */
interface SoundCloudApi {

    /** Turns a soundcloud.com permalink URL into the track/playlist/user it names (a 302 redirect OkHttp follows automatically). */
    @GET("resolve")
    suspend fun resolve(@Query("url") url: String): JsonObject

    @GET("tracks/{track_urn}")
    suspend fun getTrack(@Path("track_urn") trackUrn: String): SoundCloudTrack

    @GET("tracks/{track_urn}/streams")
    suspend fun getStreams(@Path("track_urn") trackUrn: String): SoundCloudStreams

    @GET("playlists/{playlist_urn}")
    suspend fun getPlaylist(
        @Path("playlist_urn") playlistUrn: String,
        @Query("show_tracks") showTracks: Boolean = true
    ): SoundCloudPlaylist

    @GET("tracks")
    suspend fun searchTracks(
        @Query("q") q: String,
        @Query("limit") limit: Int = 25
    ): SoundCloudSearchResponse<SoundCloudTrack>

    @GET("playlists")
    suspend fun searchPlaylists(
        @Query("q") q: String,
        @Query("limit") limit: Int = 25
    ): SoundCloudSearchResponse<SoundCloudPlaylist>
}
