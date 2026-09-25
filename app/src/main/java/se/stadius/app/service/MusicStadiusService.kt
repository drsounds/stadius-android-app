package se.stadius.app.service

import se.stadius.app.models.*

/**
 * Music: releases, tracks and their streams. For future integration of
 * music services - no registered service provides it yet, so callers must
 * handle [StadiusServices.music] returning null.
 */
interface MusicStadiusService : StadiusService {
    suspend fun getRelease(id: String): Release?
    suspend fun getTrack(id: String): Track?
    suspend fun registerStream(uri: String): Stream?

    /**
     * Non-loading lookup: does this service have a recording matching
     * [isrc]? Used by [se.stadius.app.service.PlaylistEntryResolver] to turn
     * a stored `musik:isrc:` playlist row (see [se.stadius.app.music.MusikUri])
     * back into a playable entry, trying every registered music service in
     * turn, without binding the row to one of them. Defaults to "no match"
     * for a service that can't look up by identifier.
     */
    suspend fun lookupByIsrc(isrc: String): Track? = null

    /**
     * As [lookupByIsrc], but by the RFC-0002 name form - artist, and
     * optionally release, track position, recording name and version - the
     * fallback resolution path when a playlist row has no ISRC.
     */
    suspend fun lookupByName(
        artist: String,
        release: String? = null,
        track: Int? = null,
        name: String? = null,
        version: String? = null
    ): Track? = null
}
