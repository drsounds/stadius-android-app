package se.stadius.app.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row of the local watch/play history: how far the user got in a
 * playable (an episode, a track, ...), keyed by its URI. Positions and
 * durations are in milliseconds regardless of which player recorded them.
 */
@Entity(tableName = "watch_history")
data class WatchHistoryEntry(
    @PrimaryKey
    val uri: String,
    val name: String = "",
    val type: String = "",
    val slug: String = "",
    @ColumnInfo(name = "image_url")
    val imageUrl: String? = null,
    @ColumnInfo(name = "is_video")
    val isVideo: Boolean = false,
    val position: Long = 0,
    val duration: Long = 0,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    /** Fraction watched, from 0 to 1 (0 when the duration isn't known yet). */
    val progress: Float
        get() = if (duration > 0) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

    /** Close enough to the end that playback should start over next time. */
    val isFinished: Boolean
        get() = duration > 0 && progress >= FINISHED_THRESHOLD

    /** Where to start playback from next time, in milliseconds. */
    val resumePosition: Long
        get() = if (isFinished) 0 else position

    companion object {
        const val FINISHED_THRESHOLD = 0.95f
    }
}
