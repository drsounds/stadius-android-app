package se.stadius.app.features.concerts

import com.google.gson.JsonObject
import se.stadius.app.service.spacify.list
import se.stadius.app.service.spacify.long
import se.stadius.app.service.spacify.obj
import se.stadius.app.service.spacify.spacifyImageUrl
import se.stadius.app.service.spacify.str
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

enum class ConcertStatus { UPCOMING, LIVE, ENDED }

/** A creator credited on a concert. */
data class ConcertCreator(val id: String, val name: String, val role: String?)

/** A virtual performance: a public concert from Spacify's venflow app. */
data class Concert(
    val id: String,
    val slug: String?,
    val title: String,
    val description: String?,
    val startsAtMs: Long,
    val durationSeconds: Long,
    val imageUrl: String?,
    val creators: List<ConcertCreator>
) {
    val endsAtMs: Long get() = startsAtMs + durationSeconds * 1000

    /** The performers' names; one credited in several roles is named once. */
    val performers: String get() = creators.distinctBy { it.id }.joinToString(", ") { it.name }

    fun status(nowMs: Long): ConcertStatus = when {
        nowMs < startsAtMs -> ConcertStatus.UPCOMING
        nowMs < endsAtMs -> ConcertStatus.LIVE
        else -> ConcertStatus.ENDED
    }

    companion object {
        /** A concert as public_concerts() and public_concert() give it, or null if it lacks an id, a start or a duration. */
        fun parse(json: JsonObject): Concert? {
            return Concert(
                id = json.str("id") ?: return null,
                slug = json.str("slug"),
                title = json.str("title").orEmpty(),
                description = json.str("description"),
                startsAtMs = json.str("starts_at")?.let { parseMs(it) } ?: return null,
                durationSeconds = json.long("duration_seconds") ?: return null,
                imageUrl = spacifyImageUrl(json.obj("image")),
                creators = json.list("creators").mapNotNull {
                    ConcertCreator(it.str("id") ?: return@mapNotNull null, it.str("name") ?: return@mapNotNull null, it.str("role"))
                }
            )
        }

        private fun parseMs(iso: String): Long? = try {
            OffsetDateTime.parse(iso).toInstant().toEpochMilli()
        } catch (e: DateTimeParseException) {
            null
        }
    }
}
