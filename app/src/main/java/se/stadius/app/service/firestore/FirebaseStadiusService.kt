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
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Hub
import se.stadius.app.models.HubEntry
import se.stadius.app.models.SearchResult
import se.stadius.app.service.BrowseStadiusService
import se.stadius.app.service.PlaylistEntryResolver
import java.util.Date
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Awaits a Play Services [Task] without pulling in the kotlinx-coroutines-play-services artifact for just this. */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}

/**
 * Named hubs the signed-in user owns, kept in Cloud Firestore rather than on
 * the device: `users/{uid}/hubs/{id}`, with each row of a hub a document in
 * that hub's `entries` subcollection, ordered by a `position` field - the
 * same shape [se.stadius.app.service.firestore.FirestorePlaylistStadiusService]
 * uses for playlists. A row only ever stores its content reference (see
 * [HubEntry.uri]), resolved back to a playable
 * [se.stadius.app.models.Node] on read through [PlaylistEntryResolver], so
 * hubs stay portable and in sync across the user's devices rather than
 * mirroring content.
 *
 * Unlike the curated [BrowseStadiusService]s (YouTube, Skyloft...), this
 * service doesn't build hubs from an editorial feed, so [getHub] only ever
 * resolves a hub this same service created, and [search] has nothing of its
 * own to contribute.
 *
 * Registered by FirestoreHubPlugin (see StadiusServices.DEFAULT_HUB_ID).
 */
class FirebaseStadiusService(context: Context) : BrowseStadiusService {
    companion object {
        const val ID = "firestore-hubs"

        private const val TAG = "FirebaseHubs"

        private const val FIELD_NAME = "name"
        private const val FIELD_DESCRIPTION = "description"
        private const val FIELD_CREATED_AT = "createdAt"
        private const val FIELD_UPDATED_AT = "updatedAt"
        private const val FIELD_URI = "uri"
        private const val FIELD_POSITION = "position"
        private const val FIELD_ADDED_AT = "addedAt"
        private const val FIELD_SECTIONS = "sections"
        private const val FIELD_BLOCK_ID = "id"
        private const val FIELD_CANVAS_OBJECT_TYPE = "canvasObjectType"
        private const val FIELD_SUB_TYPE = "subType"
        private const val FIELD_BODY = "body"
        private const val FIELD_IMAGE_URL = "imageUrl"
        private const val FIELD_OBJECTS = "objects"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_HUBS = "hubs"
        private const val COLLECTION_ENTRIES = "entries"
    }

    override val id = ID
    override val name = "Cloud Hubs"

    private val appContext = context.applicationContext
    private val db get() = Firebase.firestore

    private suspend fun hubsRef(): CollectionReference =
        db.collection(COLLECTION_USERS).document(StadiusAuth.uid()).collection(COLLECTION_HUBS)

    private suspend fun entriesRef(hubId: String) =
        hubsRef().document(hubId).collection(COLLECTION_ENTRIES)

    override suspend fun getHub(id: String): Hub? = try {
        val doc = hubsRef().document(id).get().await()
        if (!doc.exists()) {
            null
        } else {
            val entryDocs = entriesRef(id).orderBy(FIELD_POSITION, Query.Direction.ASCENDING).get().await()
            doc.toHub().apply {
                entries = entryDocs.documents.map { entryDoc ->
                    val uri = entryDoc.getString(FIELD_URI) ?: ""
                    HubEntry().apply {
                        this.entryId = entryDoc.id
                        this.uri = uri
                        node = PlaylistEntryResolver.resolve(appContext, uri)
                    }
                }.toMutableList()
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't load hub $id", e)
        null
    }

    override suspend fun updateHubSections(hubId: String, sections: List<CanvasObject>): Boolean = try {
        val ref = hubsRef().document(hubId)
        ref.update(
            mapOf(
                FIELD_SECTIONS to sections.map { it.toSectionMap() },
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
        ).await()
        true
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't update sections for hub $hubId", e)
        false
    }

    /** This service curates nothing of its own to search - hubs are private, storage-backed lists. */
    override suspend fun search(q: String, type: String?): SearchResult? = null

    override suspend fun getOwnHubs(): List<Hub>? = try {
        val snapshot = hubsRef().orderBy(FIELD_CREATED_AT, Query.Direction.DESCENDING).get().await()
        snapshot.documents.map { it.toHub() }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't load own hubs", e)
        null
    }

    override suspend fun createHub(name: String, description: String): Hub? = try {
        val ref = hubsRef().document()
        ref.set(
            mapOf(
                FIELD_NAME to name,
                FIELD_DESCRIPTION to description,
                FIELD_CREATED_AT to FieldValue.serverTimestamp(),
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
        ).await()
        ref.get().await().toHub()
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't create hub $name", e)
        null
    }

    override suspend fun updateHub(hubId: String, name: String, description: String): Hub? = try {
        val ref = hubsRef().document(hubId)
        ref.update(
            mapOf(
                FIELD_NAME to name,
                FIELD_DESCRIPTION to description,
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
        ).await()
        val doc = ref.get().await()
        if (!doc.exists()) null else doc.toHub()
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't update hub $hubId", e)
        null
    }

    override suspend fun deleteHub(hubId: String): Hub? = try {
        val ref = hubsRef().document(hubId)
        val doc = ref.get().await()
        if (!doc.exists()) {
            null
        } else {
            val hub = doc.toHub()
            val entryDocs = entriesRef(hubId).get().await()
            val batch = db.batch()
            for (entryDoc in entryDocs.documents) batch.delete(entryDoc.reference)
            batch.delete(ref)
            batch.commit().await()
            hub
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't delete hub $hubId", e)
        null
    }

    override suspend fun addNodeToHub(uri: String, hubId: String, pos: Int): HubEntry? = try {
        val entries = entriesRef(hubId)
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
        batch.update(hubsRef().document(hubId), FIELD_UPDATED_AT, FieldValue.serverTimestamp())
        batch.commit().await()

        HubEntry().apply {
            this.entryId = newRef.id
            this.uri = uri
            node = PlaylistEntryResolver.resolve(appContext, uri)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't add $uri to hub $hubId", e)
        null
    }

    override suspend fun removeEntryFromHub(hubId: String, entryId: String): Boolean = try {
        entriesRef(hubId).document(entryId).delete().await()
        true
    } catch (e: Exception) {
        Log.e(TAG, "Couldn't remove entry $entryId from hub $hubId", e)
        false
    }

    override suspend fun reorderHubEntries(hubId: String, orderedEntryIds: List<String>): Boolean = try {
        val docs = entriesRef(hubId).get().await().documents.associateBy { it.id }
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
        Log.e(TAG, "Couldn't reorder hub $hubId", e)
        false
    }

    private fun DocumentSnapshot.toHub(): Hub = Hub().apply {
        id = this@toHub.id
        slug = this@toHub.id
        type = "hub"
        name = getString(FIELD_NAME) ?: ""
        description = getString(FIELD_DESCRIPTION) ?: ""
        published = getTimestamp(FIELD_CREATED_AT)?.toDate() ?: Date()
        val rawSections = get(FIELD_SECTIONS) as? List<*> ?: emptyList<Any?>()
        sections = rawSections.mapNotNull { (it as? Map<*, *>)?.toCanvasObject() }.toMutableList()
    }

    /** Encodes a section/block (see [se.stadius.app.models.Hub.sections]) as a nested Firestore map, recursing into [CanvasObject.objects]. */
    private fun CanvasObject.toSectionMap(): Map<String, Any?> {
        if (id.isBlank()) id = UUID.randomUUID().toString()
        return mapOf(
            FIELD_BLOCK_ID to id,
            FIELD_CANVAS_OBJECT_TYPE to canvasObjectType,
            FIELD_SUB_TYPE to subType,
            FIELD_NAME to name,
            FIELD_DESCRIPTION to description,
            FIELD_BODY to body,
            FIELD_IMAGE_URL to _imageUrl,
            FIELD_URI to uri,
            FIELD_OBJECTS to objects.map { it.toSectionMap() }
        )
    }

    /** The inverse of [toSectionMap]. */
    private fun Map<*, *>.toCanvasObject(): CanvasObject = CanvasObject().apply {
        id = this@toCanvasObject[FIELD_BLOCK_ID] as? String ?: UUID.randomUUID().toString()
        canvasObjectType = this@toCanvasObject[FIELD_CANVAS_OBJECT_TYPE] as? String ?: "blurb"
        subType = this@toCanvasObject[FIELD_SUB_TYPE] as? String
        name = this@toCanvasObject[FIELD_NAME] as? String ?: ""
        description = this@toCanvasObject[FIELD_DESCRIPTION] as? String ?: ""
        body = this@toCanvasObject[FIELD_BODY] as? String
        _imageUrl = this@toCanvasObject[FIELD_IMAGE_URL] as? String
        (this@toCanvasObject[FIELD_URI] as? String)?.let { uri = it }
        val rawObjects = this@toCanvasObject[FIELD_OBJECTS] as? List<*> ?: emptyList<Any?>()
        objects = rawObjects.mapNotNull { (it as? Map<*, *>)?.toCanvasObject() }.toMutableList()
    }
}
