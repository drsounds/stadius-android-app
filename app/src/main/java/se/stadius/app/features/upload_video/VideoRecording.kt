package se.stadius.app.features.upload_video

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore

internal fun createVideoRecording(context: Context): Uri? =
    context.contentResolver.insert(
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
        ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "VIDEO_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES)
        }
    )

internal fun discardVideoRecording(context: Context, uri: Uri) {
    try {
        context.contentResolver.delete(uri, null, null)
    } catch (e: RuntimeException) {
        // The media item may already have been removed by the camera.
    }
}

/**
 * Whether the camera app may only be asked to record once CAMERA is granted: an app
 * that declares the CAMERA permission (Space Play does, for livestreaming) can't start
 * ACTION_VIDEO_CAPTURE without it.
 */
internal fun recordingNeedsCameraGrant(context: Context): Boolean {
    val declared = try {
        context.packageManager
            .getPackageInfo(context.packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(android.Manifest.permission.CAMERA) == true
    } catch (e: android.content.pm.PackageManager.NameNotFoundException) {
        false
    }
    return declared && androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) !=
        android.content.pm.PackageManager.PERMISSION_GRANTED
}
