package se.stadius.app.features.live

import com.google.gson.JsonObject
import se.stadius.app.service.spacify.SpacifyConfig
import java.net.URLEncoder
import java.time.OffsetDateTime
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Spacify's virtual live channels (Play › channels in drsounds/spacify): a channel airs a schedule
 * worked out on the wall clock - its broadcasts (an episode, segment, video or recording at a set
 * time) and, in the gaps, its shows' episodes back to back in a loop that started at [LOOP_EPOCH_MS],
 * so whoever tunes in lands mid-programme, as on live TV.
 *
 * A channel its owner made public comes from public_play_channel()/public_play_channels()
 * (migration 20261215160000_public_play_channels.sql in drsounds/spacify). [VirtualSchedule] is a
 * port of spacify's channelTimeline()/airingAt() (src/apps/content/models/broadcasts.ts), so the
 * channel guide shows what the channel's web player (which [VirtualLiveActivity] embeds) is airing.
 */
data class LiveItem(
    val uri: String,
    val type: String,
    val title: String,
    val showTitle: String?,
    /** Its length in seconds, when known. */
    val durationSeconds: Double?,
    /** Where in its file it starts (a segment that is a chapter of its episode's file). */
    val fileStart: Double,
    val imageUrl: String?,
    /**
     * Its file's address when the channel hands it out (public_play_channel()'s "playback": the Mux
     * HLS stream, a link or a file in storage), so it can be cast; null when it has none.
     */
    val streamUrl: String? = null,
    /** [streamUrl]'s content type: HLS for Mux streams, else the file's own. */
    val streamContentType: String? = null,
)

data class LiveBroadcast(
    val id: String,
    val uri: String,
    /** Overrides the item's title in the schedule. */
    val title: String?,
    val startsAtMs: Double,
    /** Null: the item's own length. */
    val durationSeconds: Double?,
)

data class LiveChannel(
    val id: String,
    val slug: String?,
    val identifier: String?,
    /** Its channel number: guides list channels by it, then by name (null last). */
    val number: Int?,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val broadcasts: List<LiveBroadcast>,
    val loop: List<LiveItem>,
    /** Every item it airs, by URI. */
    val items: Map<String, LiveItem>,
) {
    /** Its address: the slug, else the identifier, else the uuid (public_play_channel() takes any). */
    val key: String get() = slug ?: identifier ?: id
}

/** One stretch of a channel's schedule. */
data class LiveAiring(
    /** Stable while the same airing is on: the broadcast's id, or the loop's lap and index. */
    val key: String,
    val title: String,
    val item: LiveItem,
    val startMs: Double,
    val endMs: Double,
    val isBroadcast: Boolean,
) {
    /** How far into it [nowMs] is, 0-1. */
    fun progress(nowMs: Double): Float {
        val length = endMs - startMs
        return if (length > 0) ((nowMs - startMs) / length).coerceIn(0.0, 1.0).toFloat() else 0f
    }
}

object VirtualSchedule {
    /** The loop runs from here (2000-01-01 UTC), so every viewer sees the same programme. */
    const val LOOP_EPOCH_MS = 946_684_800_000.0

    /** A broadcast of something with no known length runs this long, or until the next one. */
    private const val FALLBACK_SECONDS = 3600.0
    private const val MAX_AIRINGS = 1000

    /** What's on at [nowMs], or null when the channel is off air. */
    fun airingAt(timeline: List<LiveAiring>, nowMs: Double): LiveAiring? =
        timeline.firstOrNull { it.startMs <= nowMs && nowMs < it.endMs }

    /** What's on now and what's next, worked out over the coming [hours]. */
    fun nowAndNext(channel: LiveChannel, nowMs: Double, hours: Int = 12): Pair<LiveAiring?, LiveAiring?> {
        val timeline = timeline(channel, nowMs, nowMs + hours * 3_600_000.0)
        return airingAt(timeline, nowMs) to timeline.firstOrNull { it.startMs > nowMs }
    }

    /**
     * The airings that overlap [fromMs]-[toMs]: the channel's broadcasts (an earlier one wins where
     * two overlap, the later one joins late) and the loop filling the gaps. Airings keep their real
     * start and end, so the first one may have started before [fromMs].
     */
    fun timeline(channel: LiveChannel, fromMs: Double, toMs: Double): List<LiveAiring> {
        val sorted = channel.broadcasts.sortedBy { it.startsAtMs }
        val out = mutableListOf<LiveAiring>()
        var cursor = fromMs
        var notBefore = Double.NEGATIVE_INFINITY
        sorted.forEachIndexed { i, b ->
            val item = channel.items[b.uri] ?: return@forEachIndexed
            if (out.size >= MAX_AIRINGS) return@forEachIndexed
            val (spanStart, spanEnd) = broadcastSpan(b, item, sorted.getOrNull(i + 1))
            if (spanEnd <= cursor || spanStart >= toMs) return@forEachIndexed
            if (spanStart > cursor) loopAirings(channel.loop, cursor, spanStart, notBefore, true, out)
            val start = max(spanStart, notBefore)
            out.add(
                LiveAiring(
                    key = b.id,
                    title = b.title?.trim()?.takeIf { it.isNotEmpty() } ?: item.title,
                    item = item,
                    startMs = start,
                    endMs = spanEnd,
                    isBroadcast = true,
                )
            )
            cursor = max(cursor, spanEnd)
            notBefore = cursor
        }
        if (cursor < toMs) loopAirings(channel.loop, cursor, toMs, notBefore, false, out)
        return out
    }

    private fun broadcastSpan(b: LiveBroadcast, item: LiveItem, next: LiveBroadcast?): Pair<Double, Double> {
        val start = b.startsAtMs
        val seconds = b.durationSeconds ?: item.durationSeconds
        if (seconds != null && seconds != 0.0) return start to start + seconds * 1000
        val fallback = start + FALLBACK_SECONDS * 1000
        return start to if (next != null) min(fallback, max(start, next.startsAtMs)) else fallback
    }

    private fun loopAirings(loop: List<LiveItem>, from: Double, to: Double, notBefore: Double, cut: Boolean, out: MutableList<LiveAiring>) {
        val cycle = loop.sumOf { (it.durationSeconds ?: 0.0) * 1000 }
        if (cycle == 0.0 || from >= to) return
        val round = floor((from - LOOP_EPOCH_MS) / cycle).toLong()
        var natural = LOOP_EPOCH_MS + round * cycle
        var index = 0
        // Walk to the item that's on at `from`.
        while (natural + (loop[index].durationSeconds ?: 0.0) * 1000 <= from) {
            natural += (loop[index].durationSeconds ?: 0.0) * 1000
            index += 1
            if (index == loop.size) return
        }
        var lap = round
        while (natural < to && out.size < MAX_AIRINGS) {
            val item = loop[index]
            val length = (item.durationSeconds ?: 0.0) * 1000
            val start = max(natural, notBefore)
            out.add(
                LiveAiring(
                    key = "loop:$lap:$index",
                    title = item.title,
                    item = item,
                    startMs = start,
                    endMs = if (cut) min(natural + length, to) else natural + length,
                    isBroadcast = false,
                )
            )
            natural += length
            index += 1
            if (index == loop.size) {
                index = 0
                lap += 1
            }
        }
    }

    // ---- public_play_channel()'s JSON -----------------------------------------------------

    fun parseChannel(json: JsonObject): LiveChannel? {
        val id = json.text("id") ?: return null
        val items = linkedMapOf<String, LiveItem>()
        val loop = json.objects("loop").mapNotNull { parseItem(it) }
        loop.forEach { items[it.uri] = it }
        val broadcasts = json.objects("broadcasts").mapNotNull { b ->
            val item = b.get("item")?.takeIf { it.isJsonObject }?.asJsonObject?.let { parseItem(it) } ?: return@mapNotNull null
            items[item.uri] = item
            LiveBroadcast(
                id = b.text("id") ?: return@mapNotNull null,
                uri = item.uri,
                title = b.text("title"),
                startsAtMs = b.text("starts_at")?.let { parseTime(it) } ?: return@mapNotNull null,
                durationSeconds = b.number("duration_seconds"),
            )
        }
        return LiveChannel(
            id = id,
            slug = json.text("slug"),
            identifier = json.text("identifier"),
            number = json.number("number")?.toInt(),
            name = json.text("name") ?: json.text("title") ?: "",
            description = json.text("description"),
            imageUrl = imageUrl(json.get("image")?.takeIf { it.isJsonObject }?.asJsonObject),
            broadcasts = broadcasts,
            loop = loop,
            items = items,
        )
    }

    private fun parseItem(json: JsonObject): LiveItem? {
        val uri = json.text("uri") ?: return null
        val playback = json.get("playback")?.takeIf { it.isJsonObject }?.asJsonObject
        return LiveItem(
            uri = uri,
            type = json.text("type") ?: uri.split(':').getOrElse(1) { "" },
            title = json.text("title") ?: "",
            showTitle = json.text("show_title"),
            durationSeconds = json.number("duration_seconds"),
            fileStart = json.number("file_start") ?: 0.0,
            imageUrl = imageUrl(json.get("image")?.takeIf { it.isJsonObject }?.asJsonObject),
            streamUrl = playback?.let { streamUrl(it) },
            streamContentType = playback?.let { streamContentType(it) },
        )
    }

    /** The address to play a channel item's file from (public_media_playback()'s shape). */
    private fun streamUrl(playback: JsonObject): String? =
        playback.text("hls_url") ?: playback.text("url") ?: playback.text("storage_path")?.let { path ->
            if (playback.text("provider") == "gcs") "${SpacifyConfig.dbUrl}/functions/v1/media-file?path=${URLEncoder.encode(path, "UTF-8")}"
            else "${SpacifyConfig.dbUrl}/storage/v1/object/public/media/$path"
        }

    private fun streamContentType(playback: JsonObject): String? = when {
        playback.text("hls_url") != null -> "application/x-mpegURL"
        else -> playback.text("mime_type")
    }

    private fun parseTime(iso: String): Double? =
        try {
            OffsetDateTime.parse(iso).toInstant().toEpochMilli().toDouble()
        } catch (e: Exception) {
            null
        }

    /** A cover as the public functions give it (a link, a file in storage or a Mux frame). */
    private fun imageUrl(image: JsonObject?): String? {
        if (image == null) return null
        val muxId = image.text("mux_playback_id")
        return when {
            image.text("provider") == "mux" && muxId != null -> "https://image.mux.com/$muxId/thumbnail.jpg"
            image.text("source") == "link" -> image.text("url")
            else -> image.text("storage_path")?.let { path ->
                if (image.text("provider") == "gcs") "${SpacifyConfig.dbUrl}/functions/v1/media-file?path=${URLEncoder.encode(path, "UTF-8")}"
                else "${SpacifyConfig.dbUrl}/storage/v1/object/public/media/$path"
            }
        }
    }

    private fun JsonObject.text(key: String): String? =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotEmpty() }

    private fun JsonObject.number(key: String): Double? =
        get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asDouble

    private fun JsonObject.objects(key: String): List<JsonObject> =
        get(key)?.takeIf { it.isJsonArray }?.asJsonArray?.filter { it.isJsonObject }?.map { it.asJsonObject }.orEmpty()
}
