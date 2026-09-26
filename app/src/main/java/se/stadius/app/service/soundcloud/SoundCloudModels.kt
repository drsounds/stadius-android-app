package se.stadius.app.service.soundcloud

// Minimal subset of SoundCloud's API v2 JSON schema - only the fields
// SoundCloudStadiusService actually reads. Unlike the YouTube Data API,
// SoundCloud closed public API registration in 2015 and never published a
// v2 schema; this is reverse-engineered from the fields soundcloud.com's own
// web client requests (see SoundCloudStadiusService's class doc).

data class SoundCloudUser(
    val id: Long? = null,
    val username: String? = null,
    val avatar_url: String? = null,
    val permalink_url: String? = null
)

data class SoundCloudPublisherMetadata(
    val isrc: String? = null
)

data class SoundCloudTranscodingFormat(
    val protocol: String? = null,
    val mime_type: String? = null
)

data class SoundCloudTranscoding(
    val url: String? = null,
    val format: SoundCloudTranscodingFormat? = null,
    val snipped: Boolean? = null
)

data class SoundCloudMedia(
    val transcodings: List<SoundCloudTranscoding>? = null
)

data class SoundCloudTrack(
    val id: Long? = null,
    val kind: String? = null,
    val title: String? = null,
    val description: String? = null,
    /** Milliseconds. */
    val duration: Long? = null,
    val artwork_url: String? = null,
    val permalink_url: String? = null,
    val user: SoundCloudUser? = null,
    val media: SoundCloudMedia? = null,
    val publisher_metadata: SoundCloudPublisherMetadata? = null
)

data class SoundCloudPlaylist(
    val id: Long? = null,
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

/** The response of GETting a transcoding's endpoint - see [SoundCloudApi.resolveStreamUrl]. */
data class SoundCloudStreamUrl(
    val url: String? = null
)
