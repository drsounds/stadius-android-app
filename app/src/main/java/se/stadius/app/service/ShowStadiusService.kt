package se.stadius.app.service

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

    /**
     * The published verticals of a show or an episode ([type] "show" or "episode", by [id]), newest
     * first; nothing from services without verticals.
     */
    suspend fun getVerticals(type: String, id: String): List<Vertical> = emptyList()

    /** A vertical by its key (uuid or slug) with the feed around it, or null. */
    suspend fun getVerticalFeed(key: String): VerticalFeed? = null
    suspend fun generateAudiobook(language: String, name: String, description: String, text: String): Book? = null
}
