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
    fun scalesWithThePictureLikeMux() {
        assertEquals(0.5, PlayBug.referenceScale(960, 540), 1e-9)
        assertEquals(2.0, PlayBug.referenceScale(3840, 2160), 1e-9)
        assertEquals(0.5, PlayBug.referenceScale(720, 540), 1e-9) // 4:3 fits 1440x1080
        assertEquals(0.5, PlayBug.referenceScale(540, 960), 1e-9) // upright fits 1080x1920
    }

    @Test
    fun ignoresBadValues() {
        val json = JsonParser.parseString("""{"image":"http://insecure","width":"wide","x":null}""").asJsonObject
        assertEquals(PlayBug(), PlayBug.from(json))
    }
}

class PlayBugLayoutTest {
    @Test
    fun scalesWithThePictureOnly() {
        // A 1080 px wide phone picture: 0.5625 px/pt, whatever the screen density.
        assertEquals(0.5625, PlayBug.bugScale(1080, 608), 1e-6)
        assertEquals(1.0, PlayBug.bugScale(1920, 1080), 1e-9)
    }

    @Test
    fun sizesTheBugLikeTheWebCss() {
        // 160 pt at 1 px/pt on a 1920x1080 picture, square image.
        assertEquals(160 to 160, PlayBug.bugSize(160.0, 1.0, 1.0, 1920, 1080))
        // A small width stays small: no minimum size.
        assertEquals(9 to 9, PlayBug.bugSize(16.0, 0.5625, 1.0, 1080, 608))
        // At most 40 % of the picture's height, keeping the aspect.
        assertEquals(40 to 80, PlayBug.bugSize(160.0, 1.0, 0.5, 1920, 200))
    }

    @Test
    fun findsTheOpaquePixels() {
        val pixels = IntArray(6 * 5)
        pixels[1 * 6 + 1] = 0xFF000000.toInt()
        pixels[3 * 6 + 3] = 0xFF000000.toInt()
        assertEquals(listOf(1, 1, 3, 3), PlayBug.opaqueBounds(pixels, 6, 5)?.toList())
        assertEquals(null, PlayBug.opaqueBounds(IntArray(9), 3, 3))
    }
}
