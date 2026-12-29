package se.stadius.app.service.spacify

import android.content.Context
import com.google.gson.JsonObject
import java.util.Date

/** Where a live episode stands (Spacify's episodes.live_status). */
enum class LiveStatus(val value: String) {
    /** Planned for later. */
    SCHEDULED("scheduled"),

    /** Can go live now (made for now, or its planned start has come). */
    READY("ready"),
    LIVE("live"),

    /** The broadcaster paused: viewers see a slate. */
    PAUSED("paused"),
    ENDED("ended");

    companion object {
        fun of(value: String?): LiveStatus? = entries.firstOrNull { it.value == value }
    }
}

/** One of the user's live episodes. */
data class LiveEpisode(
    val id: String,
    val slug: String,
    val title: String,
    val description: String?,
    val showId: String?,
    val seasonId: String?,
    val status: LiveStatus,
    /** When it's planned to start (null: whenever the broadcaster starts). */
    val startsAt: Date?,
    /** How long it's planned to last, in seconds (null: open-ended). */
    val durationSeconds: Long?,
    val endsAt: Date?,
    val startedAt: Date?,
)

/** Where the app publishes a live episode's camera: Mux's RTMPS address with the stream key. */
data class LiveIngest(val streamUrl: String)

/** Viewer numbers of a live episode from Mux Data; null where Mux Data has none yet. */
data class LiveStats(val viewersNow: Long?, val views: Long?, val ingestHealth: String?)

/**
 * Space Play's live episodes: the content app's live functions on Spacify (the
 * `live-stream` edge function), through the app router as the signed-in user.
 * Creating and running a broadcast needs the videos:write scope.
 */
class SpacifyLive(context: Context) {
    private val api = SpacifyApi(context.applicationContext)

    /**
     * A new live episode of [showId] (and [seasonId]), now or at [startsAt] for
     * [durationSeconds], with the address to publish to.
     */
    suspend fun create(
        title: String,
        description: String?,
        showId: String,
        seasonId: String?,
        startsAt: Date?,
        durationSeconds: Long?,
    ): Pair<LiveEpisode, LiveIngest?> {
        val answer = call("create_live_episode", JsonObject().apply {
            addProperty("title", title)
            description?.takeIf { it.isNotBlank() }?.let { addProperty("description", it) }
            addProperty("show_id", showId)
            seasonId?.let { addProperty("season_id", it) }
            startsAt?.let { add("starts_at", timestampJson(it)) }
            durationSeconds?.let { addProperty("duration_seconds", it) }
        })
        return episodeOf(answer) to answer.obj("ingest")?.str("stream_url")?.let { LiveIngest(it) }
    }

    /** Changes the planned start and duration (and title) of an episode that hasn't ended. */
    suspend fun update(id: String, title: String? = null, startsAt: Date?, durationSeconds: Long?): LiveEpisode =
        episodeOf(call("update_live_episode", JsonObject().apply {
            addProperty("episode_id", id)
            title?.let { addProperty("title", it) }
            add("starts_at", timestampJson(startsAt))
            if (durationSeconds != null) addProperty("duration_seconds", durationSeconds) else add("duration_seconds", com.google.gson.JsonNull.INSTANCE)
        }))

    /** Where to publish [id] (its stream key, read from Mux). */
    suspend fun ingest(id: String): LiveIngest =
        LiveIngest(call("get_live_ingest", JsonObject().apply { addProperty("episode_id", id) }).str("stream_url")
            ?: throw SpacifyApiException(502, "No stream address"))

    /** Tells Spacify the broadcast is live, paused or ended (ending stops it on Mux for good). */
    suspend fun setState(id: String, state: LiveStatus): LiveEpisode =
        episodeOf(call("set_live_state", JsonObject().apply {
            addProperty("episode_id", id)
            addProperty("state", state.value)
        }))

    /** The user's live episodes that haven't ended (and those that ended in the last day). */
    suspend fun mine(): List<LiveEpisode> =
        call("list_live_episodes", JsonObject()).list("items").mapNotNull { runCatching { episodeOf(it) }.getOrNull() }

    /** Viewers now, views so far and ingest health. */
    suspend fun stats(id: String): LiveStats {
        val answer = call("live_stats", JsonObject().apply { addProperty("episode_id", id) })
        return LiveStats(answer.long("viewers_now"), answer.long("views"), answer.str("ingest_health"))
    }

    private suspend fun call(name: String, input: JsonObject): JsonObject =
        api.callFunction("content", name, input)?.takeIf { it.isJsonObject }?.asJsonObject
            ?: throw SpacifyApiException(401, "Signed out")

    companion object {
        fun episodeOf(json: JsonObject): LiveEpisode {
            val live = json.obj("live")
            return LiveEpisode(
                id = json.str("id") ?: throw IllegalArgumentException("No id"),
                slug = json.str("slug") ?: json.str("id")!!,
                title = json.str("title").orEmpty(),
                description = json.str("description"),
                showId = json.str("show_id"),
                seasonId = json.str("season_id"),
                status = LiveStatus.of(live?.str("status")) ?: LiveStatus.READY,
                startsAt = parseTimestamp(live?.str("starts_at")),
                durationSeconds = live?.long("duration_seconds"),
                endsAt = parseTimestamp(live?.str("ends_at")),
                startedAt = parseTimestamp(live?.str("started_at")),
            )
        }
    }
}
