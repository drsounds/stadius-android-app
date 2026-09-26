package se.stadius.app.service.podcastindex

// Minimal subset of the PodcastIndex API JSON schema - only the fields
// PodcastIndexService actually reads. See:
// https://podcastindex-org.github.io/docs-api/

data class PodcastIndexFeed(
    val id: Long? = null,
    val title: String? = null,
    // The feed's own RSS URL - what PodcastIndexService hands off to
    // RSSFeedStadiusService to actually load seasons and episodes.
    val url: String? = null,
    val link: String? = null,
    val description: String? = null,
    val author: String? = null,
    val image: String? = null,
    val artwork: String? = null
)

data class PodcastIndexFeedResponse(
    val status: String? = null,
    val feed: PodcastIndexFeed? = null
)

data class PodcastIndexFeedListResponse(
    val status: String? = null,
    val feeds: List<PodcastIndexFeed>? = null,
    val count: Int? = null
)
