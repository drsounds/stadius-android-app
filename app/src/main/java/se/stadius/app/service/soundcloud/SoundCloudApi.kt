package se.stadius.app.service.soundcloud

import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Thin Retrofit client for the parts of SoundCloud's undocumented API v2
 * that SoundCloudStadiusService needs: resolving a permalink, tracks,
 * playlists (sets) and search. There's no official schema to generate this
 * from (see SoundCloudModels) - every endpoint here is reverse-engineered
 * from what soundcloud.com's own web client requests.
 */
interface SoundCloudApi {

    /** Turns a soundcloud.com permalink URL into the track/playlist/user it names. */
    @GET("resolve")
    suspend fun resolve(
        @Query("url") url: String,
        @Query("client_id") clientId: String
    ): JsonObject

    @GET("tracks/{id}")
    suspend fun getTrack(
        @Path("id") id: String,
        @Query("client_id") clientId: String
    ): SoundCloudTrack

    @GET("playlists/{id}")
    suspend fun getPlaylist(
        @Path("id") id: String,
        @Query("representation") representation: String = "full",
        @Query("client_id") clientId: String
    ): SoundCloudPlaylist

    @GET("search/tracks")
    suspend fun searchTracks(
        @Query("q") q: String,
        @Query("limit") limit: Int = 25,
        @Query("client_id") clientId: String
    ): SoundCloudSearchResponse<SoundCloudTrack>

    @GET("search/playlists")
    suspend fun searchPlaylists(
        @Query("q") q: String,
        @Query("limit") limit: Int = 25,
        @Query("client_id") clientId: String
    ): SoundCloudSearchResponse<SoundCloudPlaylist>

    /**
     * A transcoding's `url` (see [SoundCloudMedia.transcodings]) is an API
     * endpoint, not a directly playable stream - GETting it with the
     * client_id returns the actual signed CDN url. [url] is already
     * absolute, so it's taken whole rather than built from the client's base
     * url.
     */
    @GET
    suspend fun resolveStreamUrl(
        @Url url: String,
        @Query("client_id") clientId: String
    ): SoundCloudStreamUrl
}
