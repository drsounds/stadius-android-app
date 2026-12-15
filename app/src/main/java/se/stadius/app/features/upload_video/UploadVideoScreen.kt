package se.stadius.app.features.upload_video

import GenericDialog
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.features.login.SpacifyOAuthActivity
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.service.spacify.SpacifyAuth
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton

/** Whether the signed-in user can upload: signed in to Spacify and allowed videos:write. */
fun canUploadVideos(context: Context): Boolean =
    SpacifyAuth.isSignedIn(context) && SpacifyAuth.hasScope(context, SpacifyAuth.SCOPE_VIDEOS_WRITE)

/**
 * "Upload video" from the bottom nav's "+" menu (Space Play only): pick a
 * video file, give it a title and press Upload. The upload then runs in
 * [VideoUploadService], a foreground service, so the user can go on using
 * the app (or leave it) while it goes to Mux.
 *
 * Signed out, or signed in from before uploads asked for the videos:write
 * scope, it asks to sign in to Spacify first.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadVideoScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var allowed by remember { mutableStateOf(canUploadVideos(context)) }
    var signingIn by remember { mutableStateOf(false) }
    var file by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }

    val signIn = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            signingIn = false
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            SpacifyAuth.completeAuthorization(context, SpacifyApi(context).http, result.data?.data)
            allowed = canUploadVideos(context)
            signingIn = false
        }
    }

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        // Keep reading it after this screen is gone (the upload outlives it).
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Not persistable: the grant still lasts while the app runs.
        }
        file = uri
        val name = displayName(context, uri)
        fileName = name
        if (title.isBlank() && name != null) title = name.substringBeforeLast('.')
    }

    fun startUpload() {
        val uri = file ?: return
        VideoUploadService.start(context, uri, title.trim())
        Toast.makeText(context, R.string.upload_video_started, Toast.LENGTH_SHORT).show()
        navController.popBackStack()
    }

    // The upload's progress shows in a notification: ask for that first (Android 13+), uploading either way.
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        startUpload()
    }

    GenericDialog(onDismissRequest = { navController.popBackStack() }) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            LabelText(text = stringResource(id = R.string.upload_video), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            if (!allowed) {
                Text(
                    text = stringResource(
                        id = if (SpacifyAuth.isSignedIn(context)) R.string.upload_video_needs_permission
                        else R.string.upload_video_sign_in
                    )
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    label = stringResource(id = R.string.sign_in_to_service, "Spacify"),
                    disabled = signingIn || !SpacifyAuth.isConfigured,
                    onClick = {
                        signingIn = true
                        signIn.launch(Intent(context, SpacifyOAuthActivity::class.java))
                    }
                )
            } else {
                PrimaryButton(
                    label = stringResource(id = R.string.upload_video_select_file),
                    onClick = { pickFile.launch(arrayOf("video/*")) }
                )
                fileName?.let { name ->
                    Spacer(Modifier.height(8.dp))
                    LabelText(text = name)
                }
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = title,
                    onValueChange = { title = it.take(300) },
                    label = { Text(stringResource(id = R.string.upload_video_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    label = stringResource(id = R.string.upload),
                    disabled = file == null || title.isBlank(),
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            startUpload()
                        }
                    }
                )
            }
        }
    }
}

private fun displayName(context: Context, uri: Uri): String? =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
    }
