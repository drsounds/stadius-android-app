package se.stadius.app.music

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * A parsed `musik:` content reference (RFC-0002) - Bungalow's portable,
 * service-agnostic name for a recording, work, release, artist, genre or
 * mood. Because it carries identity rather than a vendor's row id, the same
 * reference resolves on whatever Services a given install has; it's the
 * atom playlist rows are built from (see PlaylistEntry.uri).
 *
 * https://github.com/drsounds/bungalow/blob/main/docs/musik-uri-scheme.md
 */
sealed class MusikRef {
    /** For an unresolved row: what to show instead of a resolved node's own name. */
    abstract val displayName: String

    data class Isrc(val isrc: String) : MusikRef() {
        override val displayName get() = isrc
    }

    data class Iswc(val iswc: String) : MusikRef() {
        override val displayName get() = iswc
    }

    data class Upc(val upc: String) : MusikRef() {
        override val displayName get() = upc
    }

    data class Isni(val isni: String) : MusikRef() {
        override val displayName get() = isni
    }

    data class Ipi(val ipi: String) : MusikRef() {
        override val displayName get() = ipi
    }

    data class Genre(val slug: String) : MusikRef() {
        override val displayName get() = slug
    }

    data class Mood(val slug: String) : MusikRef() {
        override val displayName get() = slug
    }

    /**
     * The name form: `artist[:release[[:track]:name[:version]]]` (or the
     * equivalent `track?` query form) - a recording (or coarser, an artist
     * or release) addressed by human-readable coordinates, used when no
     * identifier is known.
     */
    data class Name(
        val artist: String,
        val release: String? = null,
        val track: Int? = null,
        val name: String? = null,
        val version: String? = null
    ) : MusikRef() {
        override val displayName get() = listOfNotNull(artist, name ?: release).joinToString(" – ")
    }
}

/**
 * Parses and builds `musik:` URIs, and the legacy `spacify:` content refs
 * that predate them (RFC-0001 §7): `spacify:isrc:`, `spacify:recording:isrc:`
 * and `spacify:artist:...:recording:...:version:...`, all treated as
 * equivalent so playlists written before RFC-0002 keep resolving.
 *
 * This does not parse the app's own `spacify:service:...` deep links (see
 * se.stadius.app.deeplink.DeepLinks) - those name app views/navigation, not
 * portable content.
 */
object MusikUri {
    private const val SCHEME = "musik"
    private const val LEGACY_SCHEME = "spacify"

    /** Parses [uri], or returns null if it isn't a `musik:` or legacy content reference. */
    fun parse(uri: String): MusikRef? {
        val trimmed = uri.trim()
        val colon = trimmed.indexOf(':')
        if (colon < 0) return null
        val scheme = trimmed.substring(0, colon).lowercase()
        val rest = trimmed.substring(colon + 1)
        return when (scheme) {
            SCHEME -> parseMusik(rest)
            LEGACY_SCHEME -> parseLegacy(rest)
            else -> null
        }
    }

    /** The ISRC of [uri], if it names a recording by ISRC (either scheme). */
    fun isrcOf(uri: String): String? = (parse(uri) as? MusikRef.Isrc)?.isrc

    /** Builds the canonical `musik:` URI for [ref], for storing in a playlist row. */
    fun build(ref: MusikRef): String = when (ref) {
        is MusikRef.Isrc -> "musik:isrc:${ref.isrc}"
        is MusikRef.Iswc -> "musik:iswc:${ref.iswc}"
        is MusikRef.Upc -> "musik:upc:${ref.upc}"
        is MusikRef.Isni -> "musik:isni:${ref.isni}"
        is MusikRef.Ipi -> "musik:ipi:${ref.ipi}"
        is MusikRef.Genre -> "musik:genre:${ref.slug}"
        is MusikRef.Mood -> "musik:mood:${ref.slug}"
        is MusikRef.Name -> buildString {
            append("musik:artist:").append(encode(ref.artist))
            if (ref.release != null) append(":release:").append(encode(ref.release))
            if (ref.track != null) append(":track:").append(ref.track)
            if (ref.name != null) append(":name:").append(encode(ref.name))
            if (ref.version != null) append(":version:").append(encode(ref.version))
        }
    }

    private fun parseMusik(rest: String): MusikRef? {
        if (rest.startsWith("track?")) return parseQueryForm(rest.substringAfter('?'))
        val segments = rest.split(':')
        return when (segments.getOrNull(0)) {
            "isrc" -> segments.getOrNull(1)?.let { MusikRef.Isrc(it) }
            "iswc" -> segments.getOrNull(1)?.let { MusikRef.Iswc(it) }
            "upc" -> segments.getOrNull(1)?.let { MusikRef.Upc(it) }
            "isni" -> segments.getOrNull(1)?.let { MusikRef.Isni(it) }
            "ipi" -> segments.getOrNull(1)?.let { MusikRef.Ipi(it) }
            "genre" -> segments.getOrNull(1)?.let { MusikRef.Genre(it) }
            "mood" -> segments.getOrNull(1)?.let { MusikRef.Mood(it) }
            "artist" -> parseNameSegments(segments, 1)
            else -> null
        }
    }

    /** `spacify:isrc:`, `spacify:recording:isrc:` and `spacify:artist:...:recording:...:version:...`. */
    private fun parseLegacy(rest: String): MusikRef? {
        val segments = rest.split(':')
        return when (segments.getOrNull(0)) {
            "isrc" -> segments.getOrNull(1)?.let { MusikRef.Isrc(it) }
            "recording" -> if (segments.getOrNull(1) == "isrc") {
                segments.getOrNull(2)?.let { MusikRef.Isrc(it) }
            } else null
            "artist" -> parseLegacyArtistForm(segments)
            else -> null
        }
    }

    // artist : <artist> [ : release : <release> [ : track : <n> ] : name : <name> [ : version : <version> ] ]
    // segments[startIndex] is <artist>; startIndex+1 onward is the tail.
    private fun parseNameSegments(segments: List<String>, startIndex: Int): MusikRef.Name? {
        val artist = segments.getOrNull(startIndex)?.let(::decode) ?: return null
        var i = startIndex + 1
        var release: String? = null
        var track: Int? = null
        var name: String? = null
        var version: String? = null
        while (i < segments.size - 1) {
            val key = segments[i]
            val value = segments[i + 1]
            when (key) {
                "release" -> release = decode(value)
                "track" -> track = value.toIntOrNull()
                "name" -> name = decode(value)
                "version" -> version = decode(value)
            }
            i += 2
        }
        return MusikRef.Name(artist, release, track, name, version)
    }

    // spacify:artist:<artist>:recording:<name>:version:<version>
    private fun parseLegacyArtistForm(segments: List<String>): MusikRef.Name? {
        if (segments.size < 4 || segments[2] != "recording") return null
        val artist = decode(segments[1])
        val name = decode(segments[3])
        val version = if (segments.getOrNull(4) == "version") segments.getOrNull(5)?.let(::decode) else null
        return MusikRef.Name(artist = artist, name = name, version = version)
    }

    // musik:track?name=<name>&artist_name=<artist>&release_name=<release>&number=<n>&version=<version>
    private fun parseQueryForm(query: String): MusikRef.Name? {
        val params = query.split('&').mapNotNull { pair ->
            val parts = pair.split('=', limit = 2)
            if (parts.size == 2) parts[0] to decode(parts[1]) else null
        }.toMap()
        val name = params["name"] ?: return null
        val artist = params["artist_name"] ?: return null
        return MusikRef.Name(
            artist = artist,
            release = params["release_name"],
            track = params["number"]?.toIntOrNull(),
            name = name,
            version = params["version"]
        )
    }

    private fun decode(value: String): String = try {
        URLDecoder.decode(value, "UTF-8")
    } catch (e: Exception) {
        value
    }

    private fun encode(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
