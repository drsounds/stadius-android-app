package se.stadius.app.service.spacify

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import java.io.IOException
import java.net.URLEncoder
import java.util.Date

/** A Play channel as the channel editor edits it (spacify type play_channel). */
data class ChannelItem(
    val id: String,
    val slug: String?,
    val name: String,
    val number: Int? = null,
    val description: String? = null,
    /** The server writes broadcasts from its shows' episodes (schedule_play_channel()). */
    val autoSchedule: Boolean = false,
    val gapSeconds: Int = 60,
    val scheduleHours: Int = 48,
    val interstitialColor: String? = null,
    val interstitialText: String? = null,
    val imageUrl: String? = null,
) {
    val uri: String get() = "spacify:play_channel:$id"

    /** Its address for public_play_channel() and the schedule screen. */
    val key: String get() = slug ?: id
}

/**
 * One broadcast on a channel's schedule (spacify type play_broadcast): [nodeUri]
 * (an episode, video, segment or recording) airs from [startsAt] for
 * [durationSeconds] (null: the rest of it), joined [startingPosition] seconds in.
 * [autoScheduled] ones are written by the server's automatic schedule.
 */
data class BroadcastItem(
    val id: String?,
    val channelId: String,
    val nodeUri: String,
    val startsAt: Date,
    val durationSeconds: Int? = null,
    val startingPosition: Int = 0,
    val autoScheduled: Boolean = false,
    val title: String? = null,
)

/**
 * Managing Play channels and their schedules on Spacify, like the web's Play
 * app: channels and broadcasts through the app API's /entities, a channel's
 * shows through the content app's list_channel_shows / save_channel_shows,
 * and its automatic schedule through schedule_channel.
 *
 * On an editorial site only its editors manage channels (the server enforces
 * it; see [SpacifySites]), and they manage every editor's channels there.
 */
class SpacifyChannels(private val context: Context) {
    private val api = SpacifyApi(context.applicationContext)

    /** Whether the user may manage channels here. */
    val canEdit: Boolean get() = SpacifyPrograms(context).canEdit

    // ---------------------------------------------------------------------
    // Channels
    // ---------------------------------------------------------------------

    /** The channels the user manages: their own, or for a site's editor the site's too. */
    suspend fun myChannels(): List<ChannelItem> {
        val owner = if (SpacifySites.sharesContent(context)) null else (SpacifyAuth.userId(context) ?: myId() ?: return emptyList())
        return api.entitiesWhere("play_channel", owner?.let { "user_id" }, owner, "name", 100)
            .mapNotNull { mapChannel(it) }
            .sortedWith(compareBy<ChannelItem>({ it.number ?: Int.MAX_VALUE }, { it.name.lowercase() }))
    }

    suspend fun channel(id: String): ChannelItem? = api.entity("spacify:play_channel:$id")?.let { mapChannel(it) }

    /** The channel whose slug, identifier or id is [key] among the user's, if they manage it. */
    suspend fun channelByKey(key: String): ChannelItem? =
        myChannels().firstOrNull { it.slug == key || it.id == key } ?: try {
            channel(key)
        } catch (e: Exception) {
            null
        }

    /** Creates or (with [id]) changes a channel from [channel]'s fields; returns it. */
    suspend fun saveChannel(id: String?, channel: ChannelItem): ChannelItem {
        val values = JsonObject().apply {
            addProperty("name", channel.name.trim())
            if (channel.number != null) addProperty("number", channel.number) else add("number", JsonNull.INSTANCE)
            channel.description?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("description", it) } ?: add("description", JsonNull.INSTANCE)
            addProperty("auto_schedule", channel.autoSchedule)
            addProperty("schedule_gap_seconds", channel.gapSeconds.coerceIn(0, 3600))
            addProperty("schedule_hours", channel.scheduleHours.coerceIn(1, 336))
            channel.interstitialColor?.takeIf { Regex("^#[0-9A-Fa-f]{6}$").matches(it) }?.let { addProperty("interstitial_color", it) }
                ?: add("interstitial_color", JsonNull.INSTANCE)
            channel.interstitialText?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("interstitial_text", it) }
                ?: add("interstitial_text", JsonNull.INSTANCE)
        }
        val answer = if (id == null) {
            api.appPost("/entities", JsonObject().apply {
                addProperty("type", "play_channel")
                add("values", values)
            })
        } else {
            api.appPatch("/entities/" + encode("spacify:play_channel:$id"), JsonObject().apply { add("values", values) })
        }?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(if (id == null) 401 else 404, "Not saved")
        val saved = mapChannel(answer) ?: throw IOException("Unexpected answer")
        if (id == null) SpacifySites.putOnSite(context, saved.uri)
        return saved
    }

    suspend fun deleteChannel(id: String) {
        api.appDelete("/entities/" + encode("spacify:play_channel:$id"))
    }

    /** The ids of the shows [channelId] curates, in order. */
    suspend fun channelShows(channelId: String): List<String> {
        val answer = api.callFunction("content", "list_channel_shows", JsonObject().apply { addProperty("channel_id", channelId) })
            ?.takeIf { it.isJsonObject }?.asJsonObject ?: return emptyList()
        return answer.list("items").mapNotNull { it.str("show_id") }
    }

    /** Replaces [channelId]'s shows with [showIds], in that order. */
    suspend fun saveChannelShows(channelId: String, showIds: List<String>) {
        api.callFunction("content", "save_channel_shows", JsonObject().apply {
            addProperty("channel_id", channelId)
            add("show_ids", JsonArray().apply { showIds.forEach { add(it) } })
        })
    }

    /**
     * Fills [channelId]'s automatic schedule (only for channels with it on):
     * tops it up, or with [replan] writes it again from now. Returns how many
     * broadcasts were written.
     */
    suspend fun schedule(channelId: String, replan: Boolean = false): Int {
        val answer = api.callFunction("content", "schedule_channel", JsonObject().apply {
            addProperty("channel_id", channelId)
            addProperty("replan", replan)
        })?.takeIf { it.isJsonObject }?.asJsonObject
        return answer?.long("written")?.toInt() ?: 0
    }

    // ---------------------------------------------------------------------
    // Broadcasts
    // ---------------------------------------------------------------------

    /** [channelId]'s broadcasts from [from] on, by start. */
    suspend fun broadcasts(channelId: String, from: Date): List<BroadcastItem> {
        val rows = api.appPost("/entities/query", JsonObject().apply {
            addProperty("type", "play_broadcast")
            add("conditions", JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("field", "channel_id")
                    addProperty("op", "eq")
                    addProperty("value", channelId)
                })
                add(JsonObject().apply {
                    addProperty("field", "starts_at")
                    addProperty("op", "gte")
                    add("value", timestampJson(from))
                })
            })
            addProperty("order_by", "starts_at")
            addProperty("limit", 100)
        })?.pageItems().orEmpty()
        return rows.mapNotNull { mapBroadcast(it) }.sortedBy { it.startsAt }
    }

    /** Creates or (with its id) changes [broadcast]; returns it. Hand-made broadcasts are never auto_scheduled. */
    suspend fun saveBroadcast(broadcast: BroadcastItem): BroadcastItem {
        val values = JsonObject().apply {
            addProperty("node_uri", broadcast.nodeUri)
            add("starts_at", timestampJson(broadcast.startsAt))
            if (broadcast.durationSeconds != null) addProperty("duration_seconds", broadcast.durationSeconds) else add("duration_seconds", JsonNull.INSTANCE)
            addProperty("starting_position", broadcast.startingPosition.coerceAtLeast(0))
            addProperty("auto_scheduled", false)
        }
        val answer = if (broadcast.id == null) {
            api.appPost("/entities", JsonObject().apply {
                addProperty("type", "play_broadcast")
                add("values", values.apply { addProperty("channel_id", broadcast.channelId) })
            })
        } else {
            api.appPatch("/entities/" + encode("spacify:play_broadcast:${broadcast.id}"), JsonObject().apply { add("values", values) })
        }?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(if (broadcast.id == null) 401 else 404, "Not saved")
        return mapBroadcast(answer) ?: throw IOException("Unexpected answer")
    }

    suspend fun deleteBroadcast(id: String) {
        api.appDelete("/entities/" + encode("spacify:play_broadcast:$id"))
    }

    // ---------------------------------------------------------------------
    // Mapping
    // ---------------------------------------------------------------------

    private suspend fun myId(): String? {
        val me = api.appGet("/me")?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        return me.str("id")?.also { SpacifyAuth.setUserId(context, it) }
    }

    private fun mapChannel(entity: JsonObject): ChannelItem? {
        val fields = entity.obj("fields") ?: return null
        return ChannelItem(
            id = fields.str("id") ?: return null,
            slug = fields.str("slug"),
            name = fields.str("name") ?: entity.str("label").orEmpty(),
            number = fields.long("number")?.toInt(),
            description = fields.str("description"),
            autoSchedule = fields.get("auto_schedule")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false,
            gapSeconds = fields.long("schedule_gap_seconds")?.toInt() ?: 60,
            scheduleHours = fields.long("schedule_hours")?.toInt() ?: 48,
            interstitialColor = fields.str("interstitial_color"),
            interstitialText = fields.str("interstitial_text"),
            imageUrl = spacifyImageUrl(entity.obj("cover")),
        )
    }

    private fun mapBroadcast(entity: JsonObject): BroadcastItem? {
        val fields = entity.obj("fields") ?: return null
        return BroadcastItem(
            id = fields.str("id") ?: return null,
            channelId = fields.str("channel_id") ?: return null,
            nodeUri = fields.str("node_uri") ?: return null,
            startsAt = parseTimestamp(fields.str("starts_at")) ?: return null,
            durationSeconds = fields.long("duration_seconds")?.toInt(),
            startingPosition = fields.get("starting_position")?.takeIf { it.isJsonPrimitive }?.asDouble?.toInt() ?: 0,
            autoScheduled = fields.get("auto_scheduled")?.takeIf { it.isJsonPrimitive }?.asBoolean ?: false,
            title = entity.str("label"),
        )
    }

    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")
}

/** One of the user's (or, for a site's editors, the site's) verticals as the vertical editor edits it. */
data class VerticalItem(
    val id: String,
    val title: String,
    val description: String? = null,
    val mediaId: String? = null,
    val interactiveUrl: String? = null,
    val showId: String? = null,
    val episodeId: String? = null,
    val publishedAt: Date? = null,
    val imageUrl: String? = null,
) {
    val uri: String get() = "spacify:vertical:$id"
}

/**
 * Managing verticals (short 9:16 videos or interactive pages on shows and
 * episodes; spacify type vertical) through the app API's /entities. Like
 * videos, on an editorial site only its editors manage them.
 */
class SpacifyVerticals(private val context: Context) {
    private val api = SpacifyApi(context.applicationContext)

    suspend fun myVerticals(): List<VerticalItem> {
        val owner = if (SpacifySites.sharesContent(context)) null else (SpacifyAuth.userId(context) ?: return emptyList())
        return api.entitiesWhere("vertical", owner?.let { "user_id" }, owner, "published_at", 100, descending = true).mapNotNull { map(it) }
    }

    suspend fun get(id: String): VerticalItem? = api.entity("spacify:vertical:$id")?.let { map(it) }

    /** Creates or (with [id]) changes a vertical from [item]'s fields; returns it. */
    suspend fun save(id: String?, item: VerticalItem): VerticalItem {
        val values = JsonObject().apply {
            addProperty("title", item.title.trim())
            item.description?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("description", it) } ?: add("description", JsonNull.INSTANCE)
            if (item.mediaId != null) addProperty("media_id", item.mediaId) else add("media_id", JsonNull.INSTANCE)
            item.interactiveUrl?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("interactive_url", it) } ?: add("interactive_url", JsonNull.INSTANCE)
            // An episode's show is filled in by the server when it's left empty.
            if (item.showId != null) addProperty("show_id", item.showId) else add("show_id", JsonNull.INSTANCE)
            if (item.episodeId != null) addProperty("episode_id", item.episodeId) else add("episode_id", JsonNull.INSTANCE)
            add("published_at", timestampJson(item.publishedAt ?: Date()))
        }
        val answer = if (id == null) {
            api.appPost("/entities", JsonObject().apply {
                addProperty("type", "vertical")
                add("values", values)
            })
        } else {
            api.appPatch("/entities/" + URLEncoder.encode("spacify:vertical:$id", "UTF-8"), JsonObject().apply { add("values", values) })
        }?.takeIf { it.isJsonObject }?.asJsonObject ?: throw SpacifyApiException(if (id == null) 401 else 404, "Not saved")
        val saved = map(answer) ?: throw IOException("Unexpected answer")
        if (id == null) SpacifySites.putOnSite(context, saved.uri)
        return saved
    }

    suspend fun delete(id: String) {
        api.appDelete("/entities/" + URLEncoder.encode("spacify:vertical:$id", "UTF-8"))
    }

    private fun map(entity: JsonObject): VerticalItem? {
        val fields = entity.obj("fields") ?: return null
        return VerticalItem(
            id = fields.str("id") ?: return null,
            title = fields.str("title") ?: entity.str("label").orEmpty(),
            description = fields.str("description"),
            mediaId = fields.str("media_id"),
            interactiveUrl = fields.str("interactive_url"),
            showId = fields.str("show_id"),
            episodeId = fields.str("episode_id"),
            publishedAt = parseTimestamp(fields.str("published_at")),
            imageUrl = spacifyImageUrl(entity.obj("cover")),
        )
    }
}
