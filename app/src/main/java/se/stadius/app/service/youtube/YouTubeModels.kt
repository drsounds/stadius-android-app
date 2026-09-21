package se.stadius.app.service.youtube

// Minimal subset of the YouTube Data API v3 JSON schema - only the fields
// YouTubeStadiusService actually reads. See:
// https://developers.google.com/youtube/v3/docs

data class YouTubeThumbnail(
    val url: String? = null
)

data class YouTubeThumbnails(
    val default: YouTubeThumbnail? = null,
    val medium: YouTubeThumbnail? = null,
    val high: YouTubeThumbnail? = null,
    val standard: YouTubeThumbnail? = null,
    val maxres: YouTubeThumbnail? = null
) {
    fun bestUrl(): String? =
        maxres?.url ?: standard?.url ?: high?.url ?: medium?.url ?: default?.url
}

data class YouTubeChannelSnippet(
    val title: String? = null,
    val description: String? = null,
    val customUrl: String? = null,
    val thumbnails: YouTubeThumbnails? = null
)

data class YouTubeChannelResource(
    val id: String? = null,
    val snippet: YouTubeChannelSnippet? = null
)

data class YouTubeChannelListResponse(
    val items: List<YouTubeChannelResource>? = null
)

data class YouTubePlaylistSnippet(
    val title: String? = null,
    val description: String? = null,
    val channelId: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnails? = null
)

data class YouTubePlaylistContentDetails(
    val itemCount: Int? = null
)

data class YouTubePlaylistResource(
    val id: String? = null,
    val snippet: YouTubePlaylistSnippet? = null,
    val contentDetails: YouTubePlaylistContentDetails? = null
)

data class YouTubePlaylistListResponse(
    val items: List<YouTubePlaylistResource>? = null,
    val nextPageToken: String? = null
)

data class YouTubeResourceId(
    val videoId: String? = null
)

data class YouTubePlaylistItemSnippet(
    val title: String? = null,
    val description: String? = null,
    val position: Int? = null,
    val thumbnails: YouTubeThumbnails? = null,
    val resourceId: YouTubeResourceId? = null
)

data class YouTubePlaylistItemContentDetails(
    val videoId: String? = null,
    val videoPublishedAt: String? = null
)

data class YouTubePlaylistItemResource(
    val id: String? = null,
    val snippet: YouTubePlaylistItemSnippet? = null,
    val contentDetails: YouTubePlaylistItemContentDetails? = null
)

data class YouTubePlaylistItemListResponse(
    val items: List<YouTubePlaylistItemResource>? = null,
    val nextPageToken: String? = null
)

data class YouTubeVideoSnippet(
    val title: String? = null,
    val description: String? = null,
    val channelId: String? = null,
    val channelTitle: String? = null,
    val publishedAt: String? = null,
    val thumbnails: YouTubeThumbnails? = null
)

data class YouTubeVideoContentDetails(
    val duration: String? = null
)

data class YouTubeVideoResource(
    val id: String? = null,
    val snippet: YouTubeVideoSnippet? = null,
    val contentDetails: YouTubeVideoContentDetails? = null
)

data class YouTubeVideoListResponse(
    val items: List<YouTubeVideoResource>? = null
)

data class YouTubeSearchId(
    val kind: String? = null,
    val videoId: String? = null,
    val channelId: String? = null,
    val playlistId: String? = null
)

data class YouTubeSearchSnippet(
    val title: String? = null,
    val description: String? = null,
    val channelId: String? = null,
    val channelTitle: String? = null,
    val thumbnails: YouTubeThumbnails? = null
)

data class YouTubeSearchResource(
    val id: YouTubeSearchId? = null,
    val snippet: YouTubeSearchSnippet? = null
)

data class YouTubeSearchListResponse(
    val items: List<YouTubeSearchResource>? = null,
    val nextPageToken: String? = null
)

data class YouTubeSubscriptionResourceId(
    val channelId: String? = null
)

data class YouTubeSubscriptionSnippet(
    val title: String? = null,
    val description: String? = null,
    val thumbnails: YouTubeThumbnails? = null,
    val resourceId: YouTubeSubscriptionResourceId? = null
)

data class YouTubeSubscriptionResource(
    val snippet: YouTubeSubscriptionSnippet? = null
)

data class YouTubeSubscriptionListResponse(
    val items: List<YouTubeSubscriptionResource>? = null,
    val nextPageToken: String? = null
)
