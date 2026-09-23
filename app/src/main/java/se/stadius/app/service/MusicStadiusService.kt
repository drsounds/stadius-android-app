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
}
