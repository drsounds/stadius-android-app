package se.stadius.app.features.concerts

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class ConcertTest {
    private fun ms(iso: String) = Instant.parse(iso).toEpochMilli()

    private fun parse(json: String) = Concert.parse(JsonParser.parseString(json).asJsonObject)

    // public_concert()'s answer: a performer credited twice, and no cover.
    private val concert = parse(
        """
        {"type": "concert", "id": "c", "slug": "new-year", "title": "New Year", "description": null,
         "starts_at": "2026-12-31T22:30:00.123456+00:00", "ends_at": "2027-01-01T00:00:00.123456+00:00",
         "duration_seconds": 5400, "image": null,
         "creators": [{"id": "1", "name": "Astrid", "role": "performer", "image": null},
                      {"id": "1", "name": "Astrid", "role": "composer", "image": null},
                      {"id": "2", "name": "Bo", "role": "performer", "image": null}]}
        """
    )!!

    @Test
    fun parsesTheConcert() {
        assertEquals("New Year", concert.title)
        assertNull(concert.description)
        assertNull(concert.imageUrl)
        assertEquals(ms("2026-12-31T22:30:00.123Z"), concert.startsAtMs)
        assertEquals("Astrid, Bo", concert.performers)
    }

    @Test
    fun isLiveFromItsStartUntilItsEnd() {
        assertEquals(ConcertStatus.UPCOMING, concert.status(concert.startsAtMs - 1))
        assertEquals(ConcertStatus.LIVE, concert.status(concert.startsAtMs))
        assertEquals(ConcertStatus.LIVE, concert.status(concert.endsAtMs - 1))
        assertEquals(ConcertStatus.ENDED, concert.status(ms("2027-01-01T00:00:00.123Z")))
    }

    @Test
    fun skipsAConcertWithoutAValidStart() {
        assertNull(parse("""{"id": "c", "title": "x", "duration_seconds": 60}"""))
        assertNull(parse("""{"id": "c", "title": "x", "starts_at": "soon", "duration_seconds": 60}"""))
    }
}
