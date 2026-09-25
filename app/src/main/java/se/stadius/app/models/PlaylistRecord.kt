package se.stadius.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A playlist's own metadata, stored on the device (see
 * se.stadius.app.service.local.LocalPlaylistStadiusService). Its rows live
 * in [PlaylistRowEntry], keyed by [id]. Kept separate from the richer
 * [Playlist] API model, which a storage-only service builds from this on
 * read - the same split [se.stadius.app.models.WatchHistoryEntry] uses for
 * watch history.
 */
@Entity(tableName = "playlists")
data class PlaylistRecord(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
