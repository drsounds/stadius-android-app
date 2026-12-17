package se.stadius.app.features.live

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class VirtualScheduleTest {
    private fun ms(iso: String) = Instant.parse(iso).toEpochMilli().toDouble()

    private fun item(n: Int, seconds: Int) = """
        {"uri": "spacify:episode:$n", "type": "episode", "title": "Episode $n", "show_title": "The show",
         "duration_seconds": $seconds, "file_start": 0,
         "playback": {"kind": "video", "hls_url": "https://stream.mux.com/p$n.m3u8"}}
    """

    // public_play_channel()'s answer: an automatic broadcast from 11:50 joined 5 minutes in, a break,
    // and a premiere at 12:30 (an older server's "uri" instead of "node_uri").
    private val channel = VirtualSchedule.parseChannel(
        JsonParser.parseString(
            """
            {"id": "c", "slug": "kanal-1", "identifier": "50jq4Xzr6Ly9kikXeKO9Xc", "name": "Kanal 1",
             "image": {"source": "link", "url": "https://example.com/logo.png"},
             "interstitial": {"color": "#123456", "text": "Welcome",
                              "background": {"source": "link", "url": "https://example.com/bg.jpg"}},
             "loop": [],
             "broadcasts": [
               {"id": "a", "node_uri": "spacify:episode:1", "starts_at": "2026-12-15T11:50:00+00:00",
                "duration_seconds": 1200, "starting_position": 300, "auto_scheduled": true, "item": ${item(1, 1800)}},
               {"id": "b", "uri": "spacify:episode:3", "title": "Premiere",
                "starts_at": "2026-12-15T12:30:00+00:00", "item": ${item(3, 600)}}]}
            """
        ).asJsonObject
    )!!

    @Test
    fun parsesTheChannel() {
        assertEquals("kanal-1", channel.key)
        assertEquals("Kanal 1", channel.name)
        assertEquals("https://example.com/logo.png", channel.imageUrl)
        assertEquals(2, channel.items.size)
        assertEquals("The show", channel.items["spacify:episode:3"]?.showTitle)
        assertEquals("https://stream.mux.com/p3.m3u8", channel.items["spacify:episode:3"]?.streamUrl)
        assertEquals(LiveInterstitial("#123456", "Welcome", "https://example.com/logo.png", "https://example.com/bg.jpg"), channel.interstitial)
    }

    @Test
    fun airsFromTheStartingPosition() {
        val (onAir, next) = VirtualSchedule.nowAndNext(channel, ms("2026-12-15T12:00:00Z"))
        assertEquals("a", onAir!!.key)
        assertEquals(300.0, onAir.offset, 0.001)
        assertTrue(onAir.autoScheduled)
        assertEquals(ms("2026-12-15T12:10:00Z"), onAir.endMs, 0.0)
        assertEquals("Premiere", next!!.title)
    }

    @Test
    fun aBreakBetweenBroadcasts() {
        val (onAir, next) = VirtualSchedule.nowAndNext(channel, ms("2026-12-15T12:20:00Z"))
        assertNull(onAir)
        assertEquals("b", next!!.key)
        // No length: the rest of the item.
        assertEquals(ms("2026-12-15T12:40:00Z"), next.endMs, 0.0)
        assertEquals(0.0, next.offset, 0.001)
    }

    @Test
    fun aLaterBroadcastThatOverlapsJoinsLate() {
        val overlapping = channel.copy(
            broadcasts = listOf(
                LiveBroadcast("x", "spacify:episode:1", null, ms("2026-12-15T12:00:00Z"), null),
                LiveBroadcast("y", "spacify:episode:3", null, ms("2026-12-15T12:25:00Z"), null),
            )
        )
        val y = VirtualSchedule.timeline(overlapping, ms("2026-12-15T12:00:00Z"), ms("2026-12-15T13:00:00Z")).first { it.key == "y" }
        assertEquals(ms("2026-12-15T12:30:00Z"), y.startMs, 0.0)
        assertEquals(300.0, y.offset, 0.001)
    }

    @Test
    fun nothingScheduledIsOffAir() {
        val empty = channel.copy(broadcasts = emptyList())
        assertNull(VirtualSchedule.nowAndNext(empty, ms("2026-12-15T12:00:00Z")).first)
    }
}
