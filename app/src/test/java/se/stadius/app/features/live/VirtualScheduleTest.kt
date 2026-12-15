package se.stadius.app.features.live

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    // public_play_channel()'s answer: a 30 + 20 minute loop and a 10 minute premiere at 12:30.
    private val channel = VirtualSchedule.parseChannel(
        JsonParser.parseString(
            """
            {"id": "c", "slug": "kanal-1", "identifier": "50jq4Xzr6Ly9kikXeKO9Xc", "name": "Kanal 1",
             "image": {"source": "link", "url": "https://example.com/logo.png"},
             "loop": [${item(1, 1800)}, ${item(2, 1200)}],
             "broadcasts": [{"id": "b", "uri": "spacify:episode:3", "title": "Premiere",
                             "starts_at": "2026-12-15T12:30:00+00:00", "item": ${item(3, 600)}}]}
            """
        ).asJsonObject
    )!!

    @Test
    fun parsesTheChannel() {
        assertEquals("kanal-1", channel.key)
        assertEquals("Kanal 1", channel.name)
        assertEquals("https://example.com/logo.png", channel.imageUrl)
        assertEquals(2, channel.loop.size)
        assertEquals(3, channel.items.size)
        assertEquals("The show", channel.items["spacify:episode:3"]?.showTitle)
    }

    @Test
    fun theLoopRunsOnTheWallClock() {
        // The loop is 50 minutes long and started at 2000-01-01 00:00 UTC, so 2026-12-15 11:00 UTC is
        // (9845 days * 1440 + 660) minutes in = 14,177,460 minutes, 10 minutes into a lap.
        val now = ms("2026-12-15T11:00:00Z")
        val (onAir, next) = VirtualSchedule.nowAndNext(channel, now)
        assertNotNull(onAir)
        assertEquals("Episode 1", onAir!!.title)
        assertEquals(ms("2026-12-15T10:50:00Z"), onAir.startMs, 0.0)
        assertEquals(ms("2026-12-15T11:20:00Z"), onAir.endMs, 0.0)
        assertEquals("Episode 2", next?.title)
        assertEquals(1f / 3f, onAir.progress(now), 0.001f)
    }

    @Test
    fun aBroadcastCutsTheLoopAndAirsAtItsTime() {
        val timeline = VirtualSchedule.timeline(channel, ms("2026-12-15T12:00:00Z"), ms("2026-12-15T13:00:00Z"))
        val before = VirtualSchedule.airingAt(timeline, ms("2026-12-15T12:29:00Z"))!!
        assertEquals(ms("2026-12-15T12:30:00Z"), before.endMs, 0.0)
        val premiere = VirtualSchedule.airingAt(timeline, ms("2026-12-15T12:35:00Z"))!!
        assertEquals("Premiere", premiere.title)
        assertTrue(premiere.isBroadcast)
        assertEquals(ms("2026-12-15T12:40:00Z"), premiere.endMs, 0.0)
        // The loop goes on where it would have been after the broadcast.
        val after = VirtualSchedule.airingAt(timeline, ms("2026-12-15T12:41:00Z"))!!
        assertTrue(!after.isBroadcast)
    }

    @Test
    fun aChannelWithNothingIsOffAir() {
        val empty = channel.copy(loop = emptyList(), broadcasts = emptyList())
        assertNull(VirtualSchedule.nowAndNext(empty, ms("2026-12-15T12:00:00Z")).first)
    }
}
