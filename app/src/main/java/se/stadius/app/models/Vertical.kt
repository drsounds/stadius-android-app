package se.stadius.app.models

import java.util.Date

/**
 * A vertical: a short 9:16 piece attached to a show and/or an episode (Spacify's `verticals`,
 * supabase/migrations/20261220200000_verticals.sql in drsounds/spacify) - a vertical video, an
 * image, or an interactive page ([interactiveUrl], opened full screen in a WebView). Shows and
 * episodes list theirs in a grid of 9:16 tiles, newest first, and VerticalFeedActivity plays them
 * as a swipeable feed.
 */
data class Vertical(
    val id: String,
    /** Its address key (slug, else id), for links. */
    val slug: String,
    val title: String,
    val description: String? = null,
    val publishedAt: Date? = null,
    /** The still shown on its tile and before it plays. */
    val imageUrl: String? = null,
    /** A video to play (HLS or a file), when its media is a video. */
    val videoUrl: String? = null,
    /** An image to show full screen, when its media is an image. */
    val pictureUrl: String? = null,
    /** An https page to open full screen (or, beside a video, a link). */
    val interactiveUrl: String? = null,
    val showId: String? = null,
    val showTitle: String? = null,
    val episodeId: String? = null,
    /** Where it's shared: its feed page on Spacify Play's site. */
    val shareUrl: String? = null,
) {
    /** A page and nothing to play: the feed opens the page itself. */
    val isInteractive: Boolean get() = videoUrl == null && pictureUrl == null && interactiveUrl != null
}

/** A vertical with the feed around it (its episode's verticals, else its show's), newest first. */
data class VerticalFeed(val current: Vertical, val items: List<Vertical>) {
    /** Where [current] is in [items]. */
    val startIndex: Int get() = items.indexOfFirst { it.id == current.id }.coerceAtLeast(0)
}
