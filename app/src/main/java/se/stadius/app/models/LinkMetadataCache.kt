package se.stadius.app.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A cached, best-effort read of a plain http(s) link's Open Graph tags (see
 * se.stadius.app.service.web.WebSkyloftService), keyed by the exact link. Once
 * a link has been resolved - pasted into a playlist's add-item dialog, or
 * played back from a stored [se.stadius.app.models.PlaylistEntry] - it's
 * never re-fetched *as long as [version] still matches [CURRENT_VERSION]*.
 *
 * A row cached under an older version is treated as a miss and re-fetched:
 * without this, fixing a bug in how a link is read (e.g. a relative
 * `og:image` never being resolved to an absolute URL) would never actually
 * fix an already-cached link - the cache would keep serving the old, wrong
 * result forever. Bump [CURRENT_VERSION] whenever the extraction logic in
 * WebSkyloftService changes in a way that would produce a different result
 * for a link already cached.
 */
@Entity(tableName = "link_metadata_cache")
data class LinkMetadataCache(
    @PrimaryKey
    val url: String,
    val title: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val siteName: String? = null,
    val fetchedAt: Long = System.currentTimeMillis(),
    val version: Int = CURRENT_VERSION
) {
    companion object {
        const val CURRENT_VERSION = 2
    }
}
