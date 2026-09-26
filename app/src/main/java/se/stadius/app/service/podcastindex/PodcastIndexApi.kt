package se.stadius.app.service.podcastindex

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Thin Retrofit client for the parts of the PodcastIndex API
 * (https://podcastindex-org.github.io/docs-api/) that [PodcastIndexService]
 * needs: search, a single feed by its PodcastIndex id or its own feed URL,
 * and the trending chart. Every call needs the auth headers PodcastIndex
 * requires (X-Auth-Date/X-Auth-Key/Authorization) - see
 * PodcastIndexAuthInterceptor in PodcastIndexService.kt, which adds them to
 * every request rather than each call declaring them here.
 */
interface PodcastIndexApi {

    @GET("search/byterm")
    suspend fun searchByTerm(
        @Query("q") q: String,
        @Query("max") max: Int = 25
    ): PodcastIndexFeedListResponse

    @GET("podcasts/byfeedid")
    suspend fun podcastByFeedId(@Query("id") id: String): PodcastIndexFeedResponse

    @GET("podcasts/byfeedurl")
    suspend fun podcastByFeedUrl(@Query("url") url: String): PodcastIndexFeedResponse

    @GET("podcasts/trending")
    suspend fun trending(@Query("max") max: Int = 25): PodcastIndexFeedListResponse
}
