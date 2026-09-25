package se.stadius.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One stored row of a [PlaylistRecord]: [uri] is a portable content
 * reference - a `musik:` URI, a legacy `spacify:` content ref, a `spacify:`
 * app deep link, or a plain `http(s)` link (see
 * se.stadius.app.service.PlaylistEntryResolver) - never a vendor-bound copy
 * of the content, so the playlist stays portable across services.
 */
@Entity(tableName = "playlist_rows")
data class PlaylistRowEntry(
    @PrimaryKey(autoGenerate = true)
    val rowId: Long = 0,
    val playlistId: String,
    val uri: String,
    val position: Int,
    val addedAt: Long = System.currentTimeMillis()
)
