package se.stadius.app.service.spacify

import android.content.Context
import android.net.Uri
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** The kinds of program entity Space Play manages, by their Spacify type. */
enum class ProgramType(val type: String) {
    SHOW("show"), SEASON("season"), EPISODE("episode"), VIDEO("video");

    companion object {
        fun of(type: String?): ProgramType? = values().firstOrNull { it.type == type }
    }
}

/**
 * One of the user's shows, seasons, episodes or videos as the management
 * screens edit it. [publishedAt]/[unpublishedAt] summarise the release windows
 * of episodes and videos (the open one, else the next, else the last; see
 * [ReleaseWindow]); [availability] is the server's verdict ("upcoming",
 * "available", "expired").
 */
data class ProgramItem(
    val type: ProgramType,
    val id: String,
    val title: String,
    val description: String? = null,
    val number: Int? = null,
    val showId: String? = null,
    val seasonId: String? = null,
    val publishedAt: Date? = null,
    val unpublishedAt: Date? = null,
    val availability: String? = null,
    val imageUrl: String? = null,
    val mediaId: String? = null,
) {
    val uri: String get() = "spacify:${type.type}:$id"
}

/**
 * One release window of a playable (drsounds/spacify migration
 * 20261217180000_release_windows.sql): it can be played from [startsAt]
 * (null: from the start) until [endsAt] (null: for good). A playable can be
 * played while one of its windows is open, and always when it has none.
 * [id] is null for a window not saved yet.
 */
data class ReleaseWindow(
    val id: String? = null,
    val title: String = "",
    val startsAt: Date? = null,
    val endsAt: Date? = null,
) {
    /** "open", "upcoming" or "closed" at [now]. */
    fun state(now: Date = Date()): String = when {
        startsAt?.after(now) == true -> "upcoming"
        endsAt?.let { !it.after(now) } == true -> "closed"
        else -> "open"
    }

    /** Whether it closes at or before it opens. */
    val invalid: Boolean get() = startsAt != null && endsAt != null && !endsAt.after(startsAt)
}

/**
 * Managing the signed-in user's programs on Spacify: shows › seasons ›
 * episodes, and standalone videos.
 *
 *  - create, read, update and delete through the app API's /entities
 *    (scopes entities:read and entities:write);
 *  - a video becomes an episode of a show (and back) with the content app's
 *    attach_video / detach_episode functions;
 *  - images: create_image_upload hands out a signed upload into the user's
 *    media folder, the image is PUT there, and set_cover makes it the cover.
 *
 * The server enforces availability from the release windows: an upcoming or
 * expired playable comes without playback (migration
 * 20261217180000_release_windows.sql in drsounds/spacify).
 */
class SpacifyPrograms(private val context: Context) {
    private val api = SpacifyApi(context.applicationContext)

    /** Whether the user can manage programs: signed in and allowed entities:write. */
    val canManage: Boolean
        get() = SpacifyAuth.isSignedIn(context) && SpacifyAuth.hasScope(context, SpacifyAuth.SCOPE_ENTITIES_WRITE)

    /**
     * Whether the user may add and change content: [canManage], and on an
     * editorial site only as one of its editors ([SpacifySites]).
     */
    val canEdit: Boolean
        get() = canManage && SpacifySites.mayEditContent(context)

    /**
     * The owner to list rows of: the user, except for an editor of an
     * editorial site, who manages every editor's content there (row level
     * security returns their own rows plus the site's).
     */
    private suspend fun listOwner(): String? = if (SpacifySites.sharesContent(context)) null else userId()

    private suspend fun userId(): String? {
        SpacifyAuth.userId(context)?.let { return it }
        val me = api.appGet("/me")?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        return me.str("id")?.also { SpacifyAuth.setUserId(context, it) }
    }

    // ---------------------------------------------------------------------
    // Reading
    // ---------------------------------------------------------------------

    /**
     * The user's own shows (the API also reaches their workspaces' rows, so
     * this filters on the owner), or for an editor of an editorial site the
     * site's too.
     */
    suspend fun myShows(): List<ProgramItem> {
        val owner = listOwner()
        if (owner == null && !SpacifySites.sharesContent(context)) return emptyList()
        return api.entitiesWhere("show", owner?.let { "user_id" }, owner, "title", 100).mapNotNull { map(it) }
    }

    /** The user's own standalone videos (or the site's, for its editors), newest first. */
    suspend fun myVideos(): List<ProgramItem> {
        val owner = listOwner()
        if (owner == null && !SpacifySites.sharesContent(context)) return emptyList()
        return api.entitiesWhere("video", owner?.let { "user_id" }, owner, "created_at", 100, descending = true).mapNotNull { map(it) }
    }

    suspend fun seasons(showId: String): List<ProgramItem> =
        api.entitiesWhere("season", "show_id", showId, "number", 100).mapNotNull { map(it) }

    suspend fun episodes(showId: String): List<ProgramItem> =
        api.entitiesWhere("episode", "show_id", showId, "number", 100).mapNotNull { map(it) }

    suspend fun get(type: ProgramType, id: String): ProgramItem? = api.entity("spacify:${type.type}:$id")?.let { map(it) }

    /**
     * Whether the signed-in user may edit [type] [id] (so the app offers to):
     * they own it, or it is on a site they are an editor of. Row level
     * security hides site content from everyone but its editors.
     */
    suspend fun owns(type: ProgramType, id: String): Boolean {
        if (!canManage) return false
        val owner = userId() ?: return false
        val uri = "spacify:${type.type}:$id"
        val entity = try {
            api.entity(uri)
        } catch (e: Exception) {
            null
        } ?: return false
        if (entity.obj("fields")?.str("user_id") == owner) return true
        return try {
            SpacifySites.sitesOf(context, uri).any { it.canEdit }
        } catch (e: Exception) {
            false
        }
    }

    // ---------------------------------------------------------------------
    // Writing
    // ---------------------------------------------------------------------

    /** Creates a [type] with [values] (column: value); returns it. */
    suspend fun create(type: ProgramType, values: JsonObject): ProgramItem {
        val created = api.appPost("/entities", JsonObject().apply {
            addProperty("type", type.type)
            add("values", values)
        })?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")
        val item = map(created) ?: throw IOException("Unexpected answer")
        // A show or video an editor makes goes on the site (seasons follow their show).
        if (type == ProgramType.SHOW || type == ProgramType.VIDEO) SpacifySites.putOnSite(context, item.uri)
        return item
    }

    /** Changes [values] (column: value; JSON null clears one) of [type] [id]; returns it. */
    suspend fun update(type: ProgramType, id: String, values: JsonObject): ProgramItem {
        val updated = api.appPatch("/entities/" + encode("spacify:${type.type}:$id"), JsonObject().apply { add("values", values) })
            ?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(404, "Not found")
        return map(updated) ?: throw IOException("Unexpected answer")
    }

    /** Deletes [type] [id] (a show takes its seasons and episodes along, a season its episodes). */
    suspend fun delete(type: ProgramType, id: String) {
        api.appDelete("/entities/" + encode("spacify:${type.type}:$id"))
    }

    /** A new show titled [title]. */
    suspend fun createShow(title: String, description: String? = null): ProgramItem =
        create(ProgramType.SHOW, JsonObject().apply {
            addProperty("title", title)
            description?.takeIf { it.isNotBlank() }?.let { addProperty("description", it) }
        })

    /** A new season of [showId], numbered after its last one unless [number] is given. */
    suspend fun createSeason(showId: String, title: String?, number: Int? = null): ProgramItem {
        val next = number ?: ((seasons(showId).mapNotNull { it.number }.maxOrNull() ?: 0) + 1)
        return create(ProgramType.SEASON, JsonObject().apply {
            addProperty("show_id", showId)
            addProperty("number", next)
            title?.takeIf { it.isNotBlank() }?.let { addProperty("title", it) }
        })
    }

    /** Makes video [videoId] an episode of [showId] (in [seasonId]); returns the episode's id. */
    suspend fun attachVideo(videoId: String, showId: String, seasonId: String?): String {
        val answer = api.callFunction("content", "attach_video", JsonObject().apply {
            addProperty("video_id", videoId)
            addProperty("show_id", showId)
            seasonId?.let { addProperty("season_id", it) }
        })?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")
        return answer.str("id") ?: throw IOException("Unexpected answer")
    }

    /** Makes episode [episodeId] a standalone video; returns the video's id. */
    suspend fun detachEpisode(episodeId: String): String {
        val answer = api.callFunction("content", "detach_episode", JsonObject().apply {
            addProperty("episode_id", episodeId)
        })?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")
        return answer.str("id") ?: throw IOException("Unexpected answer")
    }

    /** [item]'s release windows, by start (the content app's list_release_windows). */
    suspend fun releaseWindows(item: ProgramItem): List<ReleaseWindow> {
        val answer = api.callFunction("content", "list_release_windows", JsonObject().apply {
            addProperty("node_uri", item.uri)
        })?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")
        return windows(answer)
    }

    /**
     * Replaces [item]'s release windows with [windows] (save_release_windows):
     * saved ones change, new ones are added, missing ones are removed.
     */
    suspend fun saveReleaseWindows(item: ProgramItem, windows: List<ReleaseWindow>): List<ReleaseWindow> {
        val answer = api.callFunction("content", "save_release_windows", JsonObject().apply {
            addProperty("node_uri", item.uri)
            add("windows", JsonArray().apply {
                windows.forEach { w ->
                    add(JsonObject().apply {
                        w.id?.let { addProperty("id", it) }
                        if (w.title.isNotBlank()) addProperty("title", w.title.trim())
                        w.startsAt?.let { add("starts_at", timestampJson(it)) }
                        w.endsAt?.let { add("ends_at", timestampJson(it)) }
                    })
                }
            })
        })?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")
        return windows(answer)
    }

    private fun windows(answer: JsonObject): List<ReleaseWindow> =
        answer.get("items")?.takeIf { it.isJsonArray }?.asJsonArray
            ?.mapNotNull { it.takeIf { e -> e.isJsonObject }?.asJsonObject }
            ?.map { w ->
                ReleaseWindow(
                    id = w.str("id"),
                    title = w.str("title").orEmpty(),
                    startsAt = parseTimestamp(w.str("starts_at")),
                    endsAt = parseTimestamp(w.str("ends_at")),
                )
            }
            .orEmpty()

    /** Uploads the image at [image] and makes it [item]'s cover (its square and horizontal images). */
    suspend fun setCover(item: ProgramItem, image: Uri) {
        val mime = context.contentResolver.getType(image)?.lowercase(Locale.ROOT)
            ?.takeIf { it in IMAGE_TYPES } ?: throw IOException("unsupported_image")
        val upload = api.callFunction("content", "create_image_upload", JsonObject().apply { addProperty("mime_type", mime) })
            ?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(401, "Signed out")
        val storagePath = upload.str("storage_path") ?: throw IOException("No storage path")
        val url = upload.str("upload_url") ?: (SpacifyConfig.dbUrl + (upload.str("upload_path") ?: throw IOException("No upload path")))
        val bytes = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(image)?.use { it.readBytes() } ?: throw IOException("Can't read $image")
        }
        withContext(Dispatchers.IO) {
            api.http.newCall(
                Request.Builder().url(url)
                    .header("x-upsert", "false")
                    .put(bytes.toRequestBody(mime.toMediaType()))
                    .build()
            ).execute().use { response ->
                if (!response.isSuccessful) throw IOException("The image upload answered ${response.code}")
            }
        }
        api.callFunction("content", "set_cover", JsonObject().apply {
            addProperty("uri", item.uri)
            addProperty("storage_path", storagePath)
        })
    }

    /** Removes [item]'s cover (its square and horizontal images). */
    suspend fun clearCover(item: ProgramItem) {
        api.callFunction("content", "set_cover", JsonObject().apply { addProperty("uri", item.uri) })
    }

    // ---------------------------------------------------------------------
    // Mapping
    // ---------------------------------------------------------------------

    /** An /entities answer ({type, fields, cover, availability}) as a [ProgramItem]. */
    private fun map(entity: JsonObject): ProgramItem? {
        val type = ProgramType.of(entity.str("type")) ?: return null
        val fields = entity.obj("fields") ?: return null
        val id = fields.str("id") ?: return null
        return ProgramItem(
            type = type,
            id = id,
            title = fields.str("title") ?: entity.str("label") ?: "",
            description = fields.str("description"),
            number = fields.long("number")?.toInt(),
            showId = fields.str("show_id"),
            seasonId = fields.str("season_id"),
            // From the release windows (top level); older servers only had the columns.
            publishedAt = parseTimestamp(entity.str("published_at") ?: fields.str("published_at")),
            unpublishedAt = parseTimestamp(entity.str("unpublished_at") ?: fields.str("unpublished_at")),
            availability = entity.str("availability"),
            imageUrl = spacifyImageUrl(entity.obj("cover")),
            mediaId = fields.str("media_id"),
        )
    }

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    companion object {
        val IMAGE_TYPES = setOf("image/jpeg", "image/png", "image/webp", "image/gif")
    }
}

/** A cover (public_program()'s "image", the app API's "cover") as a URL. */
internal fun spacifyImageUrl(image: JsonObject?): String? {
    image ?: return null
    val muxId = image.str("mux_playback_id")
    return when {
        image.str("provider") == "mux" && muxId != null -> "https://image.mux.com/$muxId/thumbnail.jpg"
        image.str("source") == "link" -> image.str("url")
        else -> image.str("storage_path")?.let { path ->
            if (image.str("provider") == "gcs") "${SpacifyConfig.dbUrl}/functions/v1/media-file?path=${URLEncoder.encode(path, "UTF-8")}"
            else "${SpacifyConfig.dbUrl}/storage/v1/object/public/media/$path"
        }
    }
}

/** An ISO 8601 date-time from Spacify (PostgREST's "2026-12-15T09:00:00+00:00"), or null. */
fun parseTimestamp(value: String?): Date? {
    value ?: return null
    val normalized = value.replace(' ', 'T')
        // Fractions of a second: keep milliseconds only.
        .replace(Regex("\\.(\\d{3})\\d*"), ".$1")
    for (pattern in listOf("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mmXXX")) {
        try {
            return SimpleDateFormat(pattern, Locale.US).parse(normalized)
        } catch (e: Exception) {
            // Try the next shape.
        }
    }
    return null
}

/** [date] as an ISO 8601 date-time in UTC, or JSON null. */
fun timestampJson(date: Date?): JsonElement =
    if (date == null) JsonNull.INSTANCE
    else com.google.gson.JsonPrimitive(SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(date))
