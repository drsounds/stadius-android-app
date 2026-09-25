package se.stadius.app.service.firestore

import android.content.Context
import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.suspendCancellableCoroutine
import se.stadius.app.models.Playlist
import se.stadius.app.models.PlaylistEntry
import se.stadius.app.service.PlaylistEntryResolver
import se.stadius.app.service.PlaylistStadiusService
import java.util.Date
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Awaits a Play Services [Task] without pulling in the kotlinx-coroutines-play-services artifact for just this. */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}

/**
 * Named playlists, kept in Cloud Firestore under the signed-in user (see
 * [StadiusAuth]) rather than on the device: `users/{uid}/playlists/{id}`,
 * with each row of a playlist a document in that playlist's `entries`
 * subcollection, ordered by a `position` field. Like
 * [se.stadius.app.service.local.LocalPlaylistStadiusService], a row only
 * ever stores its content reference (see [PlaylistEntry.uri]), resolved back
 * to a playable [se.stadius.app.models.Node] on read through
 * [PlaylistEntryResolver] - Firestore is playlist storage, not a content
 * mirror, so playlists stay portable and in sync across the user's devices.
 *
 * Registered by FirestorePlaylistPlugin as the default playlist service
 * (see StadiusServices.DEFAULT_PLAYLIST_ID); LocalPlaylistStadiusService
 * stays registered too as a fallback if Firestore is disabled or fails.
 */
class FirestorePlaylistStadiusService(context: Context) : PlaylistStadiusService {
    companion object {
        const val ID = "firestore-playlists"

        private const val TAG = "FirestorePlaylists"

        private const val FIELD_NAME = "name"
        private const val FIELD_DESCRIPTION = "description"
        private const val FIELD_CREATED_AT = "createdAt"
        private const val FIELD_UPDATED_AT = "updatedAt"
        private const val FIELD_URI = "uri"
        private const val FIELD_POSITION = "position"
        private const val FIELD_ADDED_AT = "addedAt"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_PLAYLISTS = "playlists"
        private const val COLLECTION_ENTRIES = "entries"
    }

    override val id = ID
    override val name = "Playlists"

    private val appContext = context.applicationContext
    private val db get() = Firebase.firestore

    private suspend fun playlistsRef(): CollectionReference =
        db.collection(COLLECTION_USERS).document(StadiusAuth.uid()).collection(COLLECTION_PLAYLISTS)

    private suspend fun entriesRef(playlistId: String) =
        playlistsRef().document(playlistId).collection(COLLECTION_ENTRIES)

    override suspend fun getPlaylist(id: String): Playlist? = try {
        val doc = playlistsRef().document(id).get().await()
        if (!doc.exists()) {
            null
        } else {
            val entryDocs = entriesRef(id).orderBy(FIELD_POSITION, Query.Direction.ASCENDING).get().await()
            doc.toPlaylist().apply {
                entries = entryDocs.documents.map { entryDoc ->
                    val uri = entryDoc.getString(FIELD_URI) ?: ""
                    PlaylistEntry().apply {
                        this.entryId = entryDoc.id
                        this.uri = uri
                        node = PlaylistEntryResolver.resolve(appContext, uri)
                    }
                }.toMutableList()
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't load playlist $id", e)
        null
    }

    override suspend fun getOwnPlaylists(): List<Playlist>? = try {
        val snapshot = playlistsRef().orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING).get().await()
        snapshot.documents.map { it.toPlaylist() }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't load own playlists", e)
        null
    }

    override suspend fun createPlaylist(name: String, description: String): Playlist? = try {
        val ref = playlistsRef().document()
        ref.set(
            mapOf(
                FIELD_NAME to name,
                FIELD_DESCRIPTION to description,
                FIELD_CREATED_AT to FieldValue.serverTimestamp(),
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
        ).await()
        ref.get().await().toPlaylist()
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't create playlist $name", e)
        null
    }

    override suspend fun deletePlaylist(playlistId: String): Playlist? = try {
        val ref = playlistsRef().document(playlistId)
        val doc = ref.get().await()
        if (!doc.exists()) {
            null
        } else {
            val playlist = doc.toPlaylist()
            val entryDocs = entriesRef(playlistId).get().await()
            val batch = db.batch()
            for (entryDoc in entryDocs.documents) batch.delete(entryDoc.reference)
            batch.delete(ref)
            batch.commit().await()
            playlist
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't delete playlist $playlistId", e)
        null
    }

    override suspend fun addNodeToPlaylist(uri: String, playlistId: String, pos: Int): PlaylistEntry? = try {
        val entries = entriesRef(playlistId)
        val existing = entries.orderBy(FIELD_POSITION, Query.Direction.ASCENDING).get().await().documents
        val insertAt = pos.coerceIn(0, existing.size)

        val batch = db.batch()
        for (entryDoc in existing) {
            val currentPosition = (entryDoc.getLong(FIELD_POSITION) ?: 0L).toInt()
            if (currentPosition >= insertAt) {
                batch.update(entryDoc.reference, FIELD_POSITION, currentPosition + 1)
            }
        }
        val newRef = entries.document()
        batch.set(
            newRef,
            mapOf(FIELD_URI to uri, FIELD_POSITION to insertAt, FIELD_ADDED_AT to FieldValue.serverTimestamp())
        )
        batch.update(playlistsRef().document(playlistId), FIELD_UPDATED_AT, FieldValue.serverTimestamp())
        batch.commit().await()

        PlaylistEntry().apply {
            this.entryId = newRef.id
            this.uri = uri
            node = PlaylistEntryResolver.resolve(appContext, uri)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't add $uri to playlist $playlistId", e)
        null
    }

    override suspend fun updatePlaylist(playlistId: String, name: String, description: String): Playlist? = try {
        val ref = playlistsRef().document(playlistId)
        ref.update(
            mapOf(
                FIELD_NAME to name,
                FIELD_DESCRIPTION to description,
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
        ).await()
        val doc = ref.get().await()
        if (!doc.exists()) null else doc.toPlaylist()
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't update playlist $playlistId", e)
        null
    }

    override suspend fun removeEntryFromPlaylist(playlistId: String, entryId: String): Boolean = try {
        entriesRef(playlistId).document(entryId).delete().await()
        true
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't remove entry $entryId from playlist $playlistId", e)
        false
    }

    override suspend fun moveEntry(playlistId: String, entryId: String, toPosition: Int): Boolean = try {
        val entries = entriesRef(playlistId)
        val docs = entries.orderBy(FIELD_POSITION, Query.Direction.ASCENDING).get().await().documents.toMutableList()
        val fromIndex = docs.indexOfFirst { it.id == entryId }
        if (fromIndex == -1) {
            false
        } else {
            val moved = docs.removeAt(fromIndex)
            val insertAt = toPosition.coerceIn(0, docs.size)
            docs.add(insertAt, moved)
            val batch = db.batch()
            docs.forEachIndexed { index, entryDoc -> batch.update(entryDoc.reference, FIELD_POSITION, index) }
            batch.commit().await()
            true
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't move entry $entryId in playlist $playlistId", e)
        false
    }

    override suspend fun reorderEntries(playlistId: String, orderedEntryIds: List<String>): Boolean = try {
        val docs = entriesRef(playlistId).get().await().documents.associateBy { it.id }
        if (orderedEntryIds.size != docs.size || orderedEntryIds.any { it !in docs }) {
            false
        } else {
            val batch = db.batch()
            orderedEntryIds.forEachIndexed { index, entryId ->
                batch.update(docs.getValue(entryId).reference, FIELD_POSITION, index)
            }
            batch.commit().await()
            true
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't reorder playlist $playlistId", e)
        false
    }

    private fun DocumentSnapshot.toPlaylist(): Playlist = Playlist().apply {
        id = this@toPlaylist.id
        slug = this@toPlaylist.id
        type = "playlist"
        name = getString(FIELD_NAME) ?: ""
        description = getString(FIELD_DESCRIPTION) ?: ""
        published = getTimestamp(FIELD_CREATED_AT)?.toDate() ?: Date()
    }
}
