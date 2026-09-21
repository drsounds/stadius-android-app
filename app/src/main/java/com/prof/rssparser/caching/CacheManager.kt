package com.prof.rssparser.caching

import android.content.Context
import com.prof.rssparser.Channel

/**
 * RSS feed caching is disabled: this app's content now comes entirely from
 * YouTubeStadiusService, so the RSS parser (vendored from the original
 * Skyloft-era codebase) is only reachable via a legacy feed-URL navigation
 * route and its cache is never meaningfully populated. The Room-backed
 * implementation this replaced (CacheDatabase/CachedFeedDao/CachedFeed) used
 * suspend DAO methods that Room's kapt annotation processor - even with K2
 * kapt enabled - cannot generate correct Java stubs for under this project's
 * Kotlin 2.1 toolchain, so it's removed rather than fought with. Every
 * caller already treats a cache miss / no-op as the normal, expected case.
 */
internal class CacheManager {
    suspend fun flushAllCache() {}

    suspend fun flushCachedFeed(url: String) {}

    suspend fun cacheFeed(
        url: String, channel: Channel,
        cachedDate: Long = System.currentTimeMillis(),
        libraryVersion: Int = 0
    ) {}

    suspend fun getCachedFeed(url: String): Channel? = null

    companion object {
        private var INSTANCE: CacheManager? = null
        private val lock = Any()

        fun getInstance(context: Context, cacheDurationMillis: Long): CacheManager {
            if (INSTANCE == null) {
                synchronized(lock) {
                    if (INSTANCE == null) {
                        INSTANCE = CacheManager()
                    }
                    return INSTANCE as CacheManager
                }
            }
            return INSTANCE as CacheManager
        }
    }
}
