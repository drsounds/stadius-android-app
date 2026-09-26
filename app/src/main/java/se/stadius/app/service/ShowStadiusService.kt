package se.stadius.app.service

import android.content.Context
import se.stadius.app.models.*

/**
 * Shows, seasons and episodes (and the enclosures that play them) - what
 * YouTubeStadiusService maps channels, playlists and videos onto.
 *
 * The functions with a default implementation are optional: a service that
 * can't provide them (e.g. a read-only video platform has no segments or
 * books) just returns nothing, and screens depending on them degrade
 * gracefully instead of crashing.
 */
interface ShowStadiusService : StadiusService {
    suspend fun getShow(id: String, refresh: Boolean): Show?
    suspend fun getSeasonById(id: String): Season?
    suspend fun getEpisode(id: String, refresh: Boolean): Episode?
    suspend fun getEnclosure(id: String): Enclosure?

    /** Adds a show by its feed/channel URL (see AddShowViewModel). */
    suspend fun registerShowFeed(url: String): Show? = null

    suspend fun getPublisher(id: String): Publisher? = null
    suspend fun getPublisherById(id: String): Publisher? = null

    suspend fun getSegment(id: String): Segment? = null
    suspend fun createSegmentFromPosition(episodeId: String, name: String, pos: Long, duration: Long): Segment? = null

    suspend fun getBook(id: String): Book? = null
    suspend fun generateAudiobook(language: String, name: String, description: String, text: String): Book? = null
}

/**
 * Tries [url] against every enabled [ShowStadiusService]'s [ShowStadiusService.registerShowFeed]
 * in turn, returning the first hit together with the id of the service that
 * loaded it (so callers - see ShowDetailsViewModel/AddShowViewModel - can
 * remember which service to route later getSeasonById/getEpisode calls
 * through, instead of guessing).
 *
 * A pasted URL could be a YouTube channel, a bare podcast RSS feed, or
 * anything else a plugin's service knows how to load - the caller has no way
 * to know which up front, so every candidate is asked until one says yes.
 */
suspend fun StadiusServices.registerShowFeedWithAnyService(context: Context, url: String): Pair<Show, String>? {
    for (service in all<ShowStadiusService>(context)) {
        val show = try {
            service.registerShowFeed(url)
        } catch (e: Exception) {
            null
        }
        if (show != null) return show to service.id
    }
    return null
}
