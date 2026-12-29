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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import se.stadius.app.features.manage_content.Choice
import se.stadius.app.features.manage_content.ChoiceField
import se.stadius.app.features.manage_content.rememberMayEditContent
import se.stadius.app.features.manage_content.PublishWindowFields
import se.stadius.app.features.manage_content.TextPromptDialog
import se.stadius.app.features.manage_content.seasonTitle
import se.stadius.app.service.spacify.ProgramItem
import se.stadius.app.service.spacify.ProgramType
import se.stadius.app.service.spacify.SpacifyPrograms
import java.util.Date
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect

/** Whether the signed-in user can upload: signed in to Spacify and allowed videos:write. */
fun canUploadVideos(context: Context): Boolean =
    SpacifyAuth.isSignedIn(context) && SpacifyAuth.hasScope(context, SpacifyAuth.SCOPE_VIDEOS_WRITE)

/**
 * "Upload video" from the bottom nav's "+" menu (Space Play only): pick a
 * video file, give it a title (and a description) and press Upload.
 *
 * It can go into one of the user's shows (and a season of it) as an
 * episode, picked here or created on the fly ("+ New show…", "+ New
 * season…"; [initialShowId] picks one from the show's page), or be a
 * standalone video; and it gets a publish date (empty: right away; a later
 * one shows it as upcoming) and an optional unpublish date (after which it
 * shows as expired), both changeable later in its editor. The upload then runs in
 * [VideoUploadService], a foreground service, so the user can go on using
 * the app (or leave it) while it goes to Mux.
 *
 * Signed out, or signed in from before uploads asked for the videos:write
 * scope, it asks to sign in to Spacify first.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadVideoScreen(navController: NavController, initialShowId: String? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var allowed by remember { mutableStateOf(canUploadVideos(context)) }
    var signingIn by remember { mutableStateOf(false) }
    var file by rememberSaveable { mutableStateOf<Uri?>(null) }
    var fileName by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var recordingUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val programs = remember { SpacifyPrograms(context) }
    var canManage by remember { mutableStateOf(programs.canManage) }
    // On an editorial site only its editors upload from the app.
    val mayEdit = rememberMayEditContent(allowed)
    var shows by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var seasons by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var showId by rememberSaveable { mutableStateOf(initialShowId) }
    var seasonId by rememberSaveable { mutableStateOf<String?>(null) }
    var publishedAt by rememberSaveable { mutableStateOf<Date?>(null) }
    var unpublishedAt by rememberSaveable { mutableStateOf<Date?>(null) }
    var prompt by remember { mutableStateOf<ProgramType?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(canManage) {
        if (canManage) shows = try { programs.myShows() } catch (e: Exception) { emptyList() }
    }
    LaunchedEffect(showId) {
        seasons = showId?.let { try { programs.seasons(it) } catch (e: Exception) { emptyList() } }.orEmpty()
        if (seasons.none { it.id == seasonId }) seasonId = null
    }

    val signIn = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            signingIn = false
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            SpacifyAuth.completeAuthorization(context, SpacifyApi(context).http, result.data?.data)
            allowed = canUploadVideos(context)
            canManage = programs.canManage
            signingIn = false
        }
    }

    fun selectVideo(uri: Uri) {
        file = uri
        val name = displayName(context, uri)
        fileName = name
        if (title.isBlank() && name != null) title = name.substringBeforeLast('.')
    }

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        // Keep reading it after this screen is gone (the upload outlives it).
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Not persistable: the grant still lasts while the app runs.
        }
        selectVideo(uri)
    }

    val recordVideo = rememberLauncherForActivityResult(ActivityResultContracts.CaptureVideo()) { success ->
        recordingUri?.let { uri ->
            if (success) selectVideo(uri) else discardVideoRecording(context, uri)
        }
        recordingUri = null
    }

    fun record() {
        try {
            val uri = createVideoRecording(context)
            if (uri == null) {
                Toast.makeText(context, R.string.upload_video_record_failed, Toast.LENGTH_SHORT).show()
            } else {
                recordingUri = uri
                recordVideo.launch(uri)
            }
        } catch (e: RuntimeException) {
            recordingUri?.let { discardVideoRecording(context, it) }
            recordingUri = null
            Toast.makeText(context, R.string.upload_video_record_failed, Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) record() else Toast.makeText(context, R.string.upload_video_record_failed, Toast.LENGTH_SHORT).show()
    }

    fun startUpload() {
        val uri = file ?: return
        VideoUploadService.start(
            context, uri, title.trim(),
            UploadDetails(
                description = description.trim().takeIf { it.isNotEmpty() },
                showId = showId,
                seasonId = seasonId,
                publishedAt = publishedAt,
                unpublishedAt = unpublishedAt,
            )
        )
        Toast.makeText(context, R.string.upload_video_started, Toast.LENGTH_SHORT).show()
        navController.popBackStack()
    }

    // The upload's progress shows in a notification: ask for that first (Android 13+), uploading either way.
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        startUpload()
    }

    GenericDialog(onDismissRequest = { navController.popBackStack() }) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth().heightIn(max = 640.dp).verticalScroll(rememberScrollState())) {
            LabelText(text = stringResource(id = R.string.upload_video), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            if (allowed && !mayEdit) {
                Text(text = stringResource(id = R.string.editors_only))
            } else if (!allowed) {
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
                Row {
                    PrimaryButton(
                        modifier = Modifier.weight(1f),
                        label = stringResource(id = R.string.upload_video_select_file),
                        onClick = { pickFile.launch(arrayOf("video/*")) }
                    )
                    Spacer(Modifier.width(8.dp))
                    PrimaryButton(
                        modifier = Modifier.weight(1f),
                        label = stringResource(id = R.string.upload_video_record),
                        onClick = {
                            if (recordingNeedsCameraGrant(context)) cameraPermission.launch(Manifest.permission.CAMERA)
                            else record()
                        }
                    )
                }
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
                TextField(
                    value = description,
                    onValueChange = { description = it.take(5000) },
                    label = { Text(stringResource(id = R.string.upload_video_description)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (canManage) {
                    // Into a show as an episode (picked or created on the fly), or standalone.
                    Spacer(Modifier.height(12.dp))
                    ChoiceField(
                        label = stringResource(id = R.string.show),
                        selected = showId,
                        choices = listOf(Choice(null, stringResource(id = R.string.standalone_video))) + shows.map { Choice(it.id, it.title) },
                        onPick = { showId = it },
                        createLabel = stringResource(id = R.string.new_show_ellipsis),
                        onCreate = { prompt = ProgramType.SHOW }
                    )
                    if (showId != null) {
                        ChoiceField(
                            label = stringResource(id = R.string.season),
                            selected = seasonId,
                            choices = listOf(Choice(null, stringResource(id = R.string.no_season))) + seasons.map { Choice(it.id, seasonTitle(context, it)) },
                            onPick = { seasonId = it },
                            createLabel = stringResource(id = R.string.new_season_ellipsis),
                            onCreate = { prompt = ProgramType.SEASON }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                PublishWindowFields(publishedAt, unpublishedAt) { published, unpublished ->
                    publishedAt = published
                    unpublishedAt = unpublished
                }
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    LabelText(text = it, maxLines = 4)
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    label = stringResource(id = R.string.upload),
                    disabled = file == null || title.isBlank() ||
                        (publishedAt != null && unpublishedAt != null && !unpublishedAt!!.after(publishedAt)),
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

    prompt?.let { what ->
        // A show, or a season of the picked show, created on the fly and picked.
        TextPromptDialog(
            title = stringResource(id = if (what == ProgramType.SHOW) R.string.new_show else R.string.new_season),
            label = stringResource(id = R.string.upload_video_title),
            allowBlank = what == ProgramType.SEASON,
            onDismiss = { prompt = null },
            onDone = { text ->
                prompt = null
                scope.launch {
                    try {
                        if (what == ProgramType.SHOW) {
                            val created = programs.createShow(text)
                            shows = shows + created
                            showId = created.id
                        } else {
                            val forShow = showId ?: return@launch
                            val created = programs.createSeason(forShow, text)
                            seasons = seasons + created
                            seasonId = created.id
                        }
                        error = null
                    } catch (e: Exception) {
                        error = e.message ?: context.getString(R.string.manage_content_failed)
                    }
                }
            }
        )
    }
}


private fun displayName(context: Context, uri: Uri): String? =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0) else null
    }
