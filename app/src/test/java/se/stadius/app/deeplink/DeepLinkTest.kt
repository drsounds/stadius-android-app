package se.stadius.app.deeplink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkTest {
    private val episode = DeepLink("youtube", "episode", "dQw4w9WgXcQ")

    @Test
    fun formatsUriUrlAndRoute() {
        assertEquals("spacify:service:youtube:episode:dQw4w9WgXcQ", episode.uri)
        assertEquals("https://open.spacify.se/service/youtube/episode/dQw4w9WgXcQ", episode.url)
        assertEquals("service/youtube/episode/dQw4w9WgXcQ", episode.route)
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", episode.originalUrl)
    }

    @Test
    fun parsesSpacifyUri() {
        assertEquals(episode, DeepLinks.parse("spacify:service:youtube:episode:dQw4w9WgXcQ"))
        assertEquals(
            DeepLink("youtube", "show", "@veritasium"),
            DeepLinks.parse("spacify:service:youtube:show:@veritasium")
        )
    }

    @Test
    fun parsesWebLink() {
        assertEquals(episode, DeepLinks.parse("https://open.spacify.se/service/youtube/episode/dQw4w9WgXcQ"))
        assertEquals(episode, DeepLinks.parse("http://open.spacify.se/service/youtube/episode/dQw4w9WgXcQ/"))
        assertEquals(episode, DeepLinks.parse("open.spacify.se/service/youtube/episode/dQw4w9WgXcQ"))
        assertEquals(
            DeepLink("youtube", "season", "PL123"),
            DeepLinks.parse("https://open.spacify.se/service/YouTube/season/PL123")
        )
    }

    @Test
    fun roundTrips() {
        for (link in listOf(
            episode,
            DeepLink("youtube", "show", "@veritasium"),
            DeepLink("youtube", "show", "UCHnyfMqiRRG1u-2MsSQLbXA"),
            DeepLink("youtube", "season", "PLrAXtmErZgOeiKm4sgNOknGvNjby9efdf")
        )) {
            assertEquals(link, DeepLinks.parse(link.uri))
            assertEquals(link, DeepLinks.parse(link.url))
            assertEquals(link, DeepLinks.parse(link.originalUrl))
        }
    }

    @Test
    fun parsesYouTubeLinks() {
        assertEquals(episode, DeepLinks.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals(episode, DeepLinks.parse("https://m.youtube.com/watch?feature=share&v=dQw4w9WgXcQ&t=42"))
        assertEquals(episode, DeepLinks.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ&list=PL123"))
        assertEquals(episode, DeepLinks.parse("https://youtu.be/dQw4w9WgXcQ?si=abc"))
        assertEquals(episode, DeepLinks.parse("youtu.be/dQw4w9WgXcQ"))
        assertEquals(episode, DeepLinks.parse("www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals(episode, DeepLinks.parse("https://www.youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals(episode, DeepLinks.parse("https://www.youtube.com/live/dQw4w9WgXcQ"))
        assertEquals(
            DeepLink("youtube", "season", "PL123"),
            DeepLinks.parse("https://www.youtube.com/playlist?list=PL123")
        )
        assertEquals(
            DeepLink("youtube", "show", "UC123"),
            DeepLinks.parse("https://www.youtube.com/channel/UC123/videos")
        )
        assertEquals(
            DeepLink("youtube", "show", "@veritasium"),
            DeepLinks.parse("https://www.youtube.com/@veritasium")
        )
        assertEquals(
            DeepLink("youtube", "show", "@veritasium"),
            DeepLinks.parse("https://www.youtube.com/c/veritasium")
        )
    }

    @Test
    fun rejectsNonLinks() {
        assertNull(DeepLinks.parse(null))
        assertNull(DeepLinks.parse(""))
        assertNull(DeepLinks.parse("lofi hip hop"))
        assertNull(DeepLinks.parse("mr.robot"))
        assertNull(DeepLinks.parse("stadius:episode:1"))
        assertNull(DeepLinks.parse("spacify:service:youtube"))
        assertNull(DeepLinks.parse("spacify:service:vimeo:episode:1"))
        assertNull(DeepLinks.parse("spacify:service:youtube:track:1"))
        assertNull(DeepLinks.parse("https://open.spacify.se/"))
        assertNull(DeepLinks.parse("https://www.youtube.com/"))
        assertNull(DeepLinks.parse("https://www.youtube.com/watch"))
        assertNull(DeepLinks.parse("https://example.com/watch?v=dQw4w9WgXcQ"))
    }
}
