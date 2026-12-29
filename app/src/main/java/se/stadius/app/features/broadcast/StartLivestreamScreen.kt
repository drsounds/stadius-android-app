package se.stadius.app.features.broadcast

import GenericDialog
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import se.stadius.app.features.manage_content.Choice
import se.stadius.app.features.manage_content.ChoiceField
import se.stadius.app.features.manage_content.DateTimeField
import se.stadius.app.features.manage_content.TextPromptDialog
import se.stadius.app.features.manage_content.rememberMayEditContent
import se.stadius.app.features.manage_content.seasonTitle
import se.stadius.app.features.upload_video.canUploadVideos
import se.stadius.app.service.spacify.LiveEpisode
import se.stadius.app.service.spacify.LiveStatus
import se.stadius.app.service.spacify.ProgramItem
import se.stadius.app.service.spacify.ProgramType
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.service.spacify.SpacifyApiException
import se.stadius.app.service.spacify.SpacifyAuth
import se.stadius.app.service.spacify.SpacifyLive
import se.stadius.app.service.spacify.SpacifyPrograms
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton
import java.util.Date

const val START_LIVESTREAM_ROUTE = "start_livestream"

/** Planned lengths offered for a live episode, in minutes (null: open-ended). */
private val DURATIONS: List<Int?> = listOf(null, 30, 60, 90, 120, 180, 240)

/**
 * "+" › "Start a livestream" (Space Play): a live episode of one of the user's
 * shows (and a season), named here, either now, which opens the camera
 * ([LiveFlavor.broadcastIntent]), or scheduled for later with a planned
 * duration. Below the form are the user's live episodes that haven't ended:
 * "Go live" opens the camera for one, tapping a scheduled one changes its time
 * and duration.
 *
 * Broadcasting needs the camera and microphone (asked for before the camera opens)
 * and the videos:write scope; signed out it asks to sign in first.
 */
@Composable
fun StartLivestreamScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val live = remember { SpacifyLive(context) }
    val programs = remember { SpacifyPrograms(context) }
    var allowed by remember { mutableStateOf(canUploadVideos(context)) }
    val mayEdit = rememberMayEditContent(allowed)
    var signingIn by remember { mutableStateOf(false) }

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var showId by rememberSaveable { mutableStateOf<String?>(null) }
    var seasonId by rememberSaveable { mutableStateOf<String?>(null) }
    var later by rememberSaveable { mutableStateOf(false) }
    var startsAt by rememberSaveable { mutableStateOf<Date?>(null) }
    var durationMinutes by rememberSaveable { mutableStateOf<Int?>(60) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }

    var shows by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var seasons by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var episodes by remember { mutableStateOf<List<LiveEpisode>>(emptyList()) }
    var prompt by remember { mutableStateOf<ProgramType?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    /** The episode to open the camera for once the permissions are answered. */
    var pending by remember { mutableStateOf<Pair<LiveEpisode, String?>?>(null) }

    suspend fun reload() {
        episodes = try {
            live.mine().filter { it.status != LiveStatus.ENDED }.sortedBy { it.startsAt ?: Date(0) }
        } catch (e: Exception) {
            episodes
        }
    }

    LaunchedEffect(allowed) {
        if (!allowed) return@LaunchedEffect
        shows = try { programs.myShows() } catch (e: Exception) { emptyList() }
        if (showId == null) showId = shows.firstOrNull()?.id
        reload()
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
            signingIn = false
        }
    }

    fun openCamera(episode: LiveEpisode, streamUrl: String?) {
        val intent = LiveFlavor.broadcastIntent(context, episode.id, episode.title, streamUrl) ?: return
        context.startActivity(intent)
        navController.popBackStack()
    }

    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        val (episode, url) = pending ?: return@rememberLauncherForActivityResult
        pending = null
        val camera = granted[Manifest.permission.CAMERA] ?: hasPermission(context, Manifest.permission.CAMERA)
        val mic = granted[Manifest.permission.RECORD_AUDIO] ?: hasPermission(context, Manifest.permission.RECORD_AUDIO)
        if (camera && mic) openCamera(episode, url)
        else error = context.getString(R.string.livestream_needs_camera)
    }

    /** Asks for the camera, microphone and notifications first, then opens the camera. */
    fun goLive(episode: LiveEpisode, streamUrl: String?) {
        val needed = buildList {
            add(Manifest.permission.CAMERA)
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }.filterNot { hasPermission(context, it) }
        if (needed.isEmpty()) openCamera(episode, streamUrl)
        else {
            pending = episode to streamUrl
            permissions.launch(needed.toTypedArray())
        }
    }

    fun errorText(e: Exception): String = when ((e as? SpacifyApiException)?.status) {
        401 -> context.getString(R.string.upload_video_signed_out)
        403 -> context.getString(R.string.upload_video_needs_permission)
        else -> e.message ?: context.getString(R.string.manage_content_failed)
    }

    fun resetForm() {
        editingId = null
        title = ""
        description = ""
        later = false
        startsAt = null
        durationMinutes = 60
    }

    fun submit() {
        val show = showId ?: return
        val start = if (later) startsAt else null
        val duration = durationMinutes?.let { it * 60L }
        busy = true
        error = null
        scope.launch {
            try {
                val editing = editingId
                if (editing != null) {
                    live.update(editing, title.trim(), start, duration)
                    Toast.makeText(context, R.string.livestream_saved, Toast.LENGTH_SHORT).show()
                    resetForm()
                    reload()
                } else {
                    val (episode, ingest) = live.create(
                        title.trim(), description.trim().takeIf { it.isNotEmpty() }, show, seasonId, start, duration
                    )
                    if (later) {
                        Toast.makeText(context, R.string.livestream_scheduled, Toast.LENGTH_SHORT).show()
                        resetForm()
                        reload()
                    } else {
                        goLive(episode, ingest?.streamUrl)
                    }
                }
            } catch (e: Exception) {
                error = errorText(e)
            } finally {
                busy = false
            }
        }
    }

    GenericDialog(onDismissRequest = { navController.popBackStack() }) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth().heightIn(max = 680.dp).verticalScroll(rememberScrollState())) {
            LabelText(
                text = stringResource(id = if (editingId != null) R.string.livestream_edit else R.string.start_livestream),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            if (allowed && !mayEdit) {
                Text(text = stringResource(id = R.string.editors_only))
                return@Column
            }
            if (!allowed) {
                Text(
                    text = stringResource(
                        id = if (SpacifyAuth.isSignedIn(context)) R.string.upload_video_needs_permission
                        else R.string.livestream_sign_in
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
                return@Column
            }

            TextField(
                value = title,
                onValueChange = { title = it.take(300) },
                label = { Text(stringResource(id = R.string.livestream_episode_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (editingId == null) {
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = description,
                    onValueChange = { description = it.take(5000) },
                    label = { Text(stringResource(id = R.string.upload_video_description)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                // A live episode belongs to a show (picked or made here), optionally a season of it.
                Spacer(Modifier.height(12.dp))
                ChoiceField(
                    label = stringResource(id = R.string.show),
                    selected = showId,
                    choices = shows.map { Choice(it.id, it.title) },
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
            ChoiceField(
                label = stringResource(id = R.string.livestream_when),
                selected = if (later) "later" else "now",
                choices = listOf(
                    Choice("now", stringResource(id = R.string.livestream_now)),
                    Choice("later", stringResource(id = R.string.livestream_later)),
                ),
                onPick = {
                    later = it == "later"
                    if (later && startsAt == null) startsAt = Date(System.currentTimeMillis() + 60 * 60 * 1000L)
                }
            )
            if (later) {
                DateTimeField(
                    label = stringResource(id = R.string.livestream_starts_at),
                    value = startsAt,
                    emptyText = stringResource(id = R.string.livestream_pick_time),
                    onChange = { startsAt = it },
                    error = startsAt?.takeIf { it.before(Date()) }?.let { stringResource(id = R.string.livestream_time_passed) }
                )
            }
            ChoiceField(
                label = stringResource(id = R.string.livestream_duration),
                selected = durationMinutes?.toString(),
                choices = DURATIONS.map { Choice(it?.toString(), durationLabel(context, it)) },
                onPick = { durationMinutes = it?.toIntOrNull() }
            )
            error?.let {
                Spacer(Modifier.height(8.dp))
                LabelText(text = it, maxLines = 4)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (editingId != null) {
                    PrimaryButton(
                        modifier = Modifier.weight(1f),
                        label = stringResource(id = R.string.cancel),
                        onClick = { resetForm() }
                    )
                    Spacer(Modifier.width(8.dp))
                }
                PrimaryButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(
                        id = when {
                            editingId != null -> R.string.save
                            later -> R.string.livestream_schedule
                            else -> R.string.livestream_open_camera
                        }
                    ),
                    disabled = busy || title.isBlank() || (editingId == null && showId == null) ||
                        (later && (startsAt == null || startsAt!!.before(Date()))),
                    onClick = { submit() }
                )
            }

            if (episodes.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                LabelText(text = stringResource(id = R.string.livestream_yours), fontWeight = FontWeight.Bold)
                episodes.forEach { episode ->
                    LiveEpisodeRow(
                        episode = episode,
                        onGoLive = { goLive(episode, null) },
                        onEdit = {
                            editingId = episode.id
                            title = episode.title
                            later = episode.startsAt?.after(Date()) == true
                            startsAt = episode.startsAt
                            durationMinutes = episode.durationSeconds?.let { (it / 60).toInt() }
                        }
                    )
                }
            }
        }
    }

    prompt?.let { what ->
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
                        error = errorText(e)
                    }
                }
            }
        )
    }
}

@Composable
private fun LiveEpisodeRow(episode: LiveEpisode, onGoLive: () -> Unit, onEdit: () -> Unit) {
    val context = LocalContext.current
    val running = episode.status == LiveStatus.LIVE || episode.status == LiveStatus.PAUSED
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f).clickable(enabled = !running, onClick = onEdit)) {
                LabelText(text = episode.title, fontWeight = FontWeight.Bold)
                LabelText(text = describe(context, episode), maxLines = 2)
            }
            Spacer(Modifier.width(8.dp))
            PrimaryButton(
                label = stringResource(id = if (running) R.string.livestream_return else R.string.livestream_go_live),
                onClick = onGoLive
            )
        }
    }
}

private fun describe(context: Context, episode: LiveEpisode): String {
    val status = context.getString(
        when (episode.status) {
            LiveStatus.SCHEDULED -> R.string.livestream_status_scheduled
            LiveStatus.READY -> R.string.livestream_ready
            LiveStatus.LIVE -> R.string.livestream_live_badge
            LiveStatus.PAUSED -> R.string.livestream_paused
            LiveStatus.ENDED -> R.string.livestream_ended
        }
    )
    val time = episode.startsAt?.let {
        "${DateFormat.getMediumDateFormat(context).format(it)} ${DateFormat.getTimeFormat(context).format(it)}"
    }
    val minutes = episode.durationSeconds?.let { (it / 60).toInt() }
    return listOfNotNull(status, time, minutes?.let { durationLabel(context, it) }).joinToString(" · ")
}

private fun durationLabel(context: Context, minutes: Int?): String = when {
    minutes == null -> context.getString(R.string.livestream_open_ended)
    minutes % 60 == 0 -> context.resources.getQuantityString(R.plurals.livestream_hours, minutes / 60, minutes / 60)
    minutes > 60 -> context.getString(R.string.livestream_hours_minutes, minutes / 60, minutes % 60)
    else -> context.resources.getQuantityString(R.plurals.livestream_minutes, minutes, minutes)
}

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
