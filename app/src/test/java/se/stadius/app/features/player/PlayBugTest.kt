package se.stadius.app.features.player

import android.view.Gravity
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayBugTest {
    @Test
    fun defaultsToTheDogInTheUpperRight() {
        val bug = PlayBug.from(null)
        assertEquals(PlayBug.DEFAULT_IMAGE, bug.image)
        assertEquals(Gravity.END or Gravity.TOP, bug.gravity)
    }

    @Test
    fun readsTheServersAnswer() {
        val json = JsonParser.parseString("""{"show":false,"image":"https://x/b.png","width":30,"x":12,"y":-8}""").asJsonObject
        val bug = PlayBug.from(json)
        assertEquals(PlayBug(show = false, image = "https://x/b.png", width = 30.0, x = 12.0, y = -8.0), bug)
        assertEquals(Gravity.START or Gravity.BOTTOM, bug.gravity)
    }

    @Test
    fun ignoresBadValues() {
        val json = JsonParser.parseString("""{"image":"http://insecure","width":"wide","x":null}""").asJsonObject
        assertEquals(PlayBug(), PlayBug.from(json))
    }
}
