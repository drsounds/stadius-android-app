package se.stadius.app.features.upload_video

import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VideoRecordingTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun recordingIsReadableInSharedVideoLibrary() {
        val uri = requireNotNull(createVideoRecording(context))
        try {
            val original = byteArrayOf(1, 2, 3, 4)
            requireNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(original) }
            val saved = requireNotNull(context.contentResolver.openInputStream(uri)).use { it.readBytes() }
            assertArrayEquals(original, saved)
            context.contentResolver.query(
                uri, arrayOf(MediaStore.Video.Media.MIME_TYPE, MediaStore.Video.Media.RELATIVE_PATH),
                null, null, null
            ).use { cursor ->
                assertNotNull(cursor)
                requireNotNull(cursor).moveToFirst()
                assertEquals("video/mp4", cursor.getString(0))
                assertEquals("Movies/", cursor.getString(1))
            }
        } finally {
            discardVideoRecording(context, uri)
        }
    }

    @Test
    fun cancelledRecordingIsRemoved() {
        val uri = requireNotNull(createVideoRecording(context))
        discardVideoRecording(context, uri)
        context.contentResolver.query(uri, arrayOf(MediaStore.Video.Media._ID), null, null, null).use { cursor ->
            if (cursor != null && cursor.moveToFirst()) {
                discardVideoRecording(context, uri)
                throw AssertionError("Cancelled recording is still in the video library")
            }
        }
    }
}
