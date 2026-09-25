package se.stadius.app.service.local

import android.content.Context
import se.stadius.app.AppDatabase
import se.stadius.app.models.Playlist
import se.stadius.app.models.PlaylistEntry
import se.stadius.app.models.PlaylistRecord
import se.stadius.app.models.PlaylistRowEntry
import se.stadius.app.service.PlaylistEntryResolver
import se.stadius.app.service.PlaylistStadiusService
import java.util.Date
import java.util.UUID

/**
 * Named playlists, kept on the device in the local Room database (see
 * [AppDatabase]). A row only ever stores its content reference - a
 * `musik:` URI, a `spacify:` deep link, or a plain `http(s)` link (see
 * [PlaylistEntry.uri]) - never a copy of the content itself; [getPlaylist]
 * resolves each row back to a [se.stadius.app.models.Node] on read, through
 * [PlaylistEntryResolver], by asking whichever registered service can load
 * that kind of reference. That's what lets a playlist stay portable: it
 * plays back the same way regardless of which services are installed,
 * as long as one of them can resolve each row.
 *
 * Kept as its own service (rather than folded into
 * [se.stadius.app.service.LibraryStadiusService]) so a playlist-capable
 * service isn't required to also be a full library, and vice versa - see
 * the class doc on [PlaylistStadiusService]. Resolve it through
 * [se.stadius.app.service.StadiusServices.playlist] so every caller shares
 * one instance.
 */
class LocalPlaylistStadiusService(context: Context) : PlaylistStadiusService {
    companion object {
        const val ID = "local-playlists"
    }

    override val id = ID
    override val name = "Playlists"

    private val appContext = context.applicationContext

    private fun dao() = AppDatabase.getInstance(appContext).playlistDao()

    override suspend fun getPlaylist(id: String): Playlist? {
        val record = dao().getById(id) ?: return null
        val rows = dao().getRows(record.id)
        return record.toPlaylist().apply {
            entries = rows.map { row ->
                PlaylistEntry().apply {
                    entryId = row.rowId.toString()
                    uri = row.uri
                    node = PlaylistEntryResolver.resolve(appContext, row.uri)
                }
            }.toMutableList()
        }
    }

    override suspend fun getOwnPlaylists(): List<Playlist>? =
        dao().getAll().map { it.toPlaylist() }

    override suspend fun createPlaylist(name: String, description: String): Playlist? {
        val record = PlaylistRecord(id = UUID.randomUUID().toString(), name = name, description = description)
        dao().insert(record)
        return record.toPlaylist()
    }

    override suspend fun deletePlaylist(playlistId: String): Playlist? {
        val record = dao().getById(playlistId) ?: return null
        dao().deleteRows(record.id)
        dao().delete(record.id)
        return record.toPlaylist()
    }

    override suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry? {
        val record = dao().getById(playlistId) ?: return null
        val rows = dao().getRows(record.id)
        val insertAt = pos.coerceIn(0, rows.size)

        // Make room at insertAt by shifting later rows down one position.
        for (row in rows.filter { it.position >= insertAt }) {
            dao().insertRow(row.copy(position = row.position + 1))
        }
        val rowId = dao().insertRow(PlaylistRowEntry(playlistId = record.id, uri = uri, position = insertAt))

        return PlaylistEntry().apply {
            this.entryId = rowId.toString()
            this.uri = uri
            node = PlaylistEntryResolver.resolve(appContext, uri)
        }
    }

    override suspend fun updatePlaylist(playlistId: String, name: String, description: String): Playlist? {
        val record = dao().getById(playlistId) ?: return null
        val updated = record.copy(name = name, description = description)
        dao().update(updated)
        return updated.toPlaylist()
    }

    override suspend fun removeEntryFromPlaylist(playlistId: String, entryId: String): Boolean {
        val rowId = entryId.toLongOrNull() ?: return false
        dao().deleteRow(playlistId, rowId)
        return true
    }

    override suspend fun moveEntry(playlistId: String, entryId: String, toPosition: Int): Boolean {
        val rowId = entryId.toLongOrNull() ?: return false
        val rows = dao().getRows(playlistId).toMutableList()
        val fromIndex = rows.indexOfFirst { it.rowId == rowId }
        if (fromIndex == -1) return false
        val moved = rows.removeAt(fromIndex)
        val insertAt = toPosition.coerceIn(0, rows.size)
        rows.add(insertAt, moved)
        rows.forEachIndexed { index, row ->
            if (row.position != index) dao().updateRow(row.copy(position = index))
        }
        return true
    }

    override suspend fun reorderEntries(playlistId: String, orderedEntryIds: List<String>): Boolean {
        val rows = dao().getRows(playlistId).associateBy { it.rowId }
        val orderedRowIds = orderedEntryIds.mapNotNull { it.toLongOrNull() }
        if (orderedRowIds.size != rows.size || orderedRowIds.any { it !in rows }) return false
        orderedRowIds.forEachIndexed { index, rowId ->
            val row = rows.getValue(rowId)
            if (row.position != index) dao().updateRow(row.copy(position = index))
        }
        return true
    }

    private fun PlaylistRecord.toPlaylist(): Playlist = Playlist().apply {
        id = this@toPlaylist.id
        slug = this@toPlaylist.id
        type = "playlist"
        name = this@toPlaylist.name
        description = this@toPlaylist.description
        published = Date(createdAt)
    }
}
