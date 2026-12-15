package se.stadius.app.features.upload_video

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow

/**
 * Finished uploads, as the app's navigation route of the new video's page
 * (see DeepLink.route). [VideoUploadService] emits one when register_video
 * answers; MainActivity opens it while it is in the foreground. Otherwise
 * nothing waits for it: the "Uploaded" notification opens the page instead.
 */
object VideoUploads {
    val uploaded = MutableSharedFlow<String>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
}
