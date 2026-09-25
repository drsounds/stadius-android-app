package se.stadius.app.service.youtube

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/**
 * Thin Retrofit client for the parts of the YouTube Data API v3 that
 * YouTubeStadiusService needs: channels (shows), playlists (seasons),
 * playlist items and videos (episodes), and search.
 */
interface YouTubeApi {

    @GET("channels")
    suspend fun getChannels(
        @Query("part") part: String = "snippet",
        @Query("id") id: String? = null,
        @Query("forHandle") forHandle: String? = null,
        @Query("forUsername") forUsername: String? = null,
        @Query("key") key: String
    ): YouTubeChannelListResponse

    @GET("playlists")
    suspend fun getPlaylists(
        @Query("part") part: String = "snippet,contentDetails",
        @Query("id") id: String? = null,
        @Query("channelId") channelId: String? = null,
        @Query("maxResults") maxResults: Int = 25,
        @Query("pageToken") pageToken: String? = null,
        @Query("key") key: String
    ): YouTubePlaylistListResponse

    @GET("playlistItems")
    suspend fun getPlaylistItems(
        @Query("part") part: String = "snippet,contentDetails",
        @Query("playlistId") playlistId: String,
        @Query("maxResults") maxResults: Int = 50,
        @Query("pageToken") pageToken: String? = null,
        @Query("key") key: String
    ): YouTubePlaylistItemListResponse

    @GET("videos")
    suspend fun getVideos(
        @Query("part") part: String = "snippet,contentDetails",
        @Query("id") id: String,
        @Query("key") key: String
    ): YouTubeVideoListResponse

    @GET("search")
    suspend fun search(
        @Query("part") part: String = "snippet",
        @Query("q") q: String,
        @Query("type") type: String? = null,
        @Query("maxResults") maxResults: Int = 25,
        @Query("key") key: String
    ): YouTubeSearchListResponse

    /**
     * The signed-in user's own subscriptions. Unlike the calls above, this is
     * authenticated with an OAuth access token (see YouTubeStadiusService.completeSignIn)
     * rather than the app's API key, since "my subscriptions" is per-user
     * data the API key alone can't read.
     */
    @GET("subscriptions")
    suspend fun getMySubscriptions(
        @Query("part") part: String = "snippet",
        @Query("mine") mine: Boolean = true,
        @Query("maxResults") maxResults: Int = 50,
        @Query("pageToken") pageToken: String? = null,
        @Header("Authorization") authorization: String
    ): YouTubeSubscriptionListResponse
}
