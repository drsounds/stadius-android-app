package se.stadius.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A cached, best-effort read of a plain http(s) link's Open Graph tags (see
 * se.stadius.app.service.web.WebSkyloftService), keyed by the exact link. Once
 * a link has been resolved - pasted into a playlist's add-item dialog, or
 * played back from a stored [se.stadius.app.models.PlaylistEntry] - it's
 * never re-fetched.
 */
@Entity(tableName = "link_metadata_cache")
data class LinkMetadataCache(
    @PrimaryKey
    val url: String,
    val title: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val siteName: String? = null,
    val fetchedAt: Long = System.currentTimeMillis()
)
