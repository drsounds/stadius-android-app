package se.stadius.app.service.soundcloud

// SoundCloud's official public API (https://developers.soundcloud.com,
// OpenAPI spec at https://github.com/soundcloud/api/blob/master/openapi/api.yaml)
// - only the fields SoundCloudStadiusService actually reads. Every resource
// is keyed by a "urn" string (e.g. "soundcloud:tracks:308946187"), not a
// bare numeric id.

data class SoundCloudUser(
    val urn: String? = null,
    val username: String? = null,
    val avatar_url: String? = null,
    val permalink_url: String? = null
)

data class SoundCloudTrack(
    val urn: String? = null,
    val kind: String? = null,
    val title: String? = null,
    val description: String? = null,
    /** Milliseconds. */
    val duration: Long? = null,
    val artwork_url: String? = null,
    val permalink_url: String? = null,
    val isrc: String? = null,
    val streamable: Boolean? = null,
    val user: SoundCloudUser? = null
)

data class SoundCloudPlaylist(
    val urn: String? = null,
    val kind: String? = null,
    val title: String? = null,
    val description: String? = null,
    val artwork_url: String? = null,
    val permalink_url: String? = null,
    val user: SoundCloudUser? = null,
    val tracks: List<SoundCloudTrack>? = null
)

data class SoundCloudSearchResponse<T>(
    val collection: List<T>? = null
)

/** The response of GET /tracks/{track_urn}/streams - see SoundCloudApi.getStreams. */
data class SoundCloudStreams(
    val hls_aac_160_url: String? = null,
    val hls_aac_96_url: String? = null,
    /**
     * Deprecated by SoundCloud in favor of the AAC HLS urls above (removed
     * 2025-11-15) - kept as a fallback for accounts/tracks the migration
     * hasn't reached, since a null field costs nothing.
     */
    val hls_mp3_128_url: String? = null,
    /** A short (~30s) preview, the only stream some tracks/tiers allow. */
    val preview_mp3_128_url: String? = null
)

/** The response of POST https://secure.soundcloud.com/oauth/token. */
data class SoundCloudTokenResponse(
    val access_token: String? = null,
    /** Seconds. */
    val expires_in: Long? = null
)
