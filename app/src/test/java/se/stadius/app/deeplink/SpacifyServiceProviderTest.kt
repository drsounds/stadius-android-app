package se.stadius.app.deeplink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class SpacifyServiceProviderTest {
    private val provider = SpacifyServiceProvider

    @Test
    fun parsesPlayVideoPages() {
        assertEquals(
            DeepLink("spacify", "episode", "video-my-first-video"),
            provider.parseOriginalUrl(URI("https://play.spacify.se/play/videos/my-first-video"))
        )
        assertEquals(
            DeepLink("spacify", "episode", "video-0f8e2c1a-1111-4222-8333-944455556666"),
            provider.parseOriginalUrl(URI("https://play.spacify.se/play/videos/0f8e2c1a-1111-4222-8333-944455556666/"))
        )
        assertEquals(
            DeepLink("spacify", "show", "my-show"),
            provider.parseOriginalUrl(URI("https://play.spacify.se/play/shows/my-show"))
        )
        assertNull(provider.parseOriginalUrl(URI("https://example.com/play/videos/abc")))
    }

    @Test
    fun sharesPlayPages() {
        assertEquals(
            "https://play.spacify.se/play/videos/my-first-video",
            provider.shareUrl(DeepLink("spacify", "episode", "video-my-first-video"))
        )
        assertEquals(
            "https://play.spacify.se/play/episodes/ep-1",
            provider.shareUrl(DeepLink("spacify", "episode", "ep-1"))
        )
        assertEquals(
            "https://play.spacify.se/play/shows/my-show",
            provider.shareUrl(DeepLink("spacify", "show", "my-show"))
        )
        assertNull(provider.shareUrl(DeepLink("spacify", "show", "videos")))
        assertNull(provider.shareUrl(DeepLink("spacify", "season", "s1")))
    }

    @Test
    fun recognizesPlayUrls() {
        assertTrue(provider.isPlayUrl("https://play.spacify.se/play/videos/abc"))
        assertFalse(provider.isPlayUrl("https://app.spacify.se/video/abc"))
        assertFalse(provider.isPlayUrl(null))
    }

    @Test
    fun verticalLinks() {
        assertEquals("https://play.spacify.se/play/verticals/my-clip", provider.verticalUrl("my-clip"))
        assertEquals("my-clip", provider.verticalKey("https://play.spacify.se/play/verticals/my-clip"))
        assertEquals("abc", provider.verticalKey("https://app.spacify.se/vertical/abc/"))
        assertNull(provider.verticalKey("https://play.spacify.se/play/videos/abc"))
        assertNull(provider.verticalKey("https://example.com/play/verticals/abc"))
        assertNull(provider.verticalKey("https://play.spacify.se/play/verticals/"))
        assertNull(provider.verticalKey(null))
        // Not a deep link of its own: MainActivity forwards it to the feed instead of a route.
        assertNull(DeepLinks.parse("https://play.spacify.se/play/verticals/my-clip"))
    }
}
