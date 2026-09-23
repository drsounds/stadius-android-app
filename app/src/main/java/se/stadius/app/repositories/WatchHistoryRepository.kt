package se.stadius.app.repositories

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import se.stadius.app.AppDatabase
import se.stadius.app.models.Node
import se.stadius.app.models.WatchHistoryEntry
import java.util.concurrent.ConcurrentHashMap

/**
 * Watch/play history backed by the local Room database (see AppDatabase).
 * Players report their position through [recordProgress]; UI reads it back
 * with [observe] / [observeAll].
 */
object WatchHistoryRepository {
    // Players report their position several times a second - only hit the
    // database this often per item, unless the caller forces a write (on
    // pause/stop/close, where the latest position must not be lost).
    private const val SAVE_INTERVAL_MS = 5000L

    // Writes outlive whichever screen/activity reported the position, so
    // they can't be tied to a ViewModel or lifecycle scope.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lastSavedAt = ConcurrentHashMap<String, Long>()

    private fun dao(context: Context) = AppDatabase.getInstance(context).watchHistoryDao()

    fun observe(context: Context, uri: String): Flow<WatchHistoryEntry?> =
        dao(context).observeByUri(uri)

    fun observeAll(context: Context): Flow<List<WatchHistoryEntry>> =
        dao(context).observeAll()

    suspend fun get(context: Context, uri: String): WatchHistoryEntry? =
        dao(context).getByUri(uri)

    /**
     * Records that [node] has been played up to [position] out of [duration]
     * (both in milliseconds).
     */
    fun recordProgress(
        context: Context,
        node: Node,
        position: Long,
        duration: Long,
        force: Boolean = false,
        isVideo: Boolean = node.isVideo
    ) {
        val uri = node.uri
        if (uri.isEmpty() || position < 0 || duration <= 0) return
        val now = System.currentTimeMillis()
        if (!force && now - (lastSavedAt[uri] ?: 0L) < SAVE_INTERVAL_MS) return
        lastSavedAt[uri] = now
        val entry = WatchHistoryEntry(
            uri = uri,
            name = node.name,
            type = node.type,
            slug = node.slug,
            imageUrl = node.imageUrl,
            isVideo = isVideo,
            position = position.coerceAtMost(duration),
            duration = duration,
            updatedAt = now
        )
        val appContext = context.applicationContext
        scope.launch {
            try {
                dao(appContext).upsert(entry)
            } catch (e: Exception) {
                Log.e("WatchHistory", "Couldn't save progress for $uri", e)
            }
        }
    }

    fun remove(context: Context, uri: String) {
        val appContext = context.applicationContext
        lastSavedAt.remove(uri)
        scope.launch { dao(appContext).deleteByUri(uri) }
    }

    fun clear(context: Context) {
        val appContext = context.applicationContext
        lastSavedAt.clear()
        scope.launch { dao(appContext).clear() }
    }
}
