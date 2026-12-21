package se.stadius.app.features.manage_content

import GenericDialog
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberImagePainter
import getAccentColor
import getForegroundColor
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.sp
import se.stadius.app.service.spacify.ReleaseWindow
import se.stadius.app.service.spacify.SpacifyApiException
import se.stadius.app.R
import se.stadius.app.service.spacify.ProgramItem
import se.stadius.app.service.spacify.ProgramType
import se.stadius.app.service.spacify.SpacifyPrograms
import se.stadius.app.service.spacify.timestampJson
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.ui.component.WebImage
import java.util.Date

/**
 * Creates (shows and seasons) or edits (shows, seasons, episodes and
 * videos) one of the user's programs on Spacify: its title, description,
 * number, show and season, image, and for episodes and videos their release
 * windows (when they can be played: any number of windows, each opening and
 * closing at an optional time; added, moved and removed here). A video can be put in a show (it becomes an episode) and an
 * episode taken out of its show (it becomes a standalone video). Episodes
 * and videos are created by uploading.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditContentScreen(navController: NavController, typeName: String, id: String?, newInShowId: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val programs = remember { SpacifyPrograms(context) }
    val type = ProgramType.of(typeName) ?: ProgramType.VIDEO
    val creating = id.isNullOrBlank()

    var allowed by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(allowed)
    var loaded by remember { mutableStateOf<ProgramItem?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var showId by remember { mutableStateOf(newInShowId) }
    var seasonId by remember { mutableStateOf<String?>(null) }
    // Release windows: loaded from the server, saved only when edited. An older
    // server without release windows gets the first one as the old columns.
    var windows by remember { mutableStateOf<List<ReleaseWindow>>(emptyList()) }
    var windowsEdited by remember { mutableStateOf(false) }
    var windowsSupported by remember { mutableStateOf(true) }
    var pickedImage by remember { mutableStateOf<Uri?>(null) }
    var removeImage by remember { mutableStateOf(false) }
    var shows by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var seasons by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    // "New show…" / "New season…" on the fly: what the prompt creates.
    var prompt by remember { mutableStateOf<ProgramType?>(null) }
    // A video's "Put in a show": where it goes.
    var attachShowId by remember { mutableStateOf<String?>(null) }
    var attachSeasonId by remember { mutableStateOf<String?>(null) }
    var attachSeasons by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }

    fun failed(e: Exception) {
        error = e.message ?: context.getString(R.string.manage_content_failed)
        busy = false
    }

    LaunchedEffect(allowed, type, id) {
        if (!allowed) return@LaunchedEffect
        try {
            if (!creating) {
                val item = programs.get(type, id!!) ?: throw IllegalStateException(context.getString(R.string.manage_content_not_found))
                loaded = item
                title = item.title
                description = item.description.orEmpty()
                number = item.number?.toString().orEmpty()
                showId = item.showId
                seasonId = item.seasonId
                if (item.type == ProgramType.EPISODE || item.type == ProgramType.VIDEO) {
                    windows = try {
                        programs.releaseWindows(item)
                    } catch (e: SpacifyApiException) {
                        // 404: a server from before release windows.
                        if (e.status != 404) throw e
                        windowsSupported = false
                        if (item.publishedAt != null || item.unpublishedAt != null) listOf(ReleaseWindow(startsAt = item.publishedAt, endsAt = item.unpublishedAt)) else emptyList()
                    }
                }
            }
            if (type == ProgramType.EPISODE || type == ProgramType.VIDEO) shows = programs.myShows()
            if (type == ProgramType.SEASON && creating && newInShowId != null) {
                val next = (programs.seasons(newInShowId).mapNotNull { it.number }.maxOrNull() ?: 0) + 1
                number = next.toString()
            }
        } catch (e: Exception) {
            failed(e)
        }
    }
    // An episode's seasons follow its show.
    LaunchedEffect(showId, type) {
        if (type == ProgramType.EPISODE && showId != null) {
            seasons = try { programs.seasons(showId!!) } catch (e: Exception) { emptyList() }
        }
    }
    LaunchedEffect(attachShowId) {
        attachSeasons = attachShowId?.let { try { programs.seasons(it) } catch (e: Exception) { emptyList() } }.orEmpty()
        attachSeasonId = null
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            pickedImage = uri
            removeImage = false
        }
    }

    val windowInvalid = windows.any { it.invalid }
    val numberInvalid = number.isNotBlank() && number.trim().toIntOrNull()?.takeIf { it >= 0 } == null
    val hasWindow = type == ProgramType.EPISODE || type == ProgramType.VIDEO

    fun save() {
        busy = true
        error = null
        scope.launch {
            try {
                val values = JsonObject().apply {
                    if (type != ProgramType.SEASON || title.isNotBlank()) addProperty("title", title.trim())
                    else add("title", JsonNull.INSTANCE)
                    if (description.isNotBlank()) addProperty("description", description.trim()) else add("description", JsonNull.INSTANCE)
                    if (type == ProgramType.SEASON || type == ProgramType.EPISODE) {
                        val n = number.trim().toIntOrNull()
                        if (n != null) addProperty("number", n) else if (type == ProgramType.EPISODE) add("number", JsonNull.INSTANCE)
                    }
                    if (type == ProgramType.SEASON && creating) addProperty("show_id", newInShowId)
                    if (type == ProgramType.EPISODE) {
                        addProperty("show_id", showId)
                        if (seasonId != null) addProperty("season_id", seasonId) else add("season_id", JsonNull.INSTANCE)
                    }
                    if (hasWindow && !windowsSupported && windowsEdited) {
                        add("published_at", timestampJson(windows.firstOrNull()?.startsAt))
                        add("unpublished_at", timestampJson(windows.firstOrNull()?.endsAt))
                    }
                }
                val saved = if (creating) programs.create(type, values) else programs.update(type, id!!, values)
                if (hasWindow && windowsSupported && windowsEdited) programs.saveReleaseWindows(saved, windows)
                pickedImage?.let { programs.setCover(saved, it) }
                if (removeImage) programs.clearCover(saved)
                Toast.makeText(context, R.string.saved, Toast.LENGTH_SHORT).show()
                busy = false
                if (creating && type == ProgramType.SHOW) {
                    // On to the new show, to add seasons and episodes.
                    navController.popBackStack()
                    navController.navigate(manageShowRoute(saved.id))
                } else {
                    navController.popBackStack()
                }
            } catch (e: Exception) {
                failed(e)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val heading = when (type) {
            ProgramType.SHOW -> if (creating) R.string.new_show else R.string.edit_show
            ProgramType.SEASON -> if (creating) R.string.new_season else R.string.edit_season
            ProgramType.EPISODE -> R.string.edit_episode
            ProgramType.VIDEO -> R.string.edit_video
        }
        ManageTopBar(navController, stringResource(heading))
        if (!allowed) {
            ManageSignIn { allowed = true }
            return@Column
        }
        if (!mayEdit) {
            EditorsOnly()
            return@Column
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (!creating && loaded == null && error == null) {
                LabelText(text = "…")
                return@Column
            }
            // Image
            if (!creating) {
                Column {
                    FieldLabel(stringResource(R.string.image))
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(modifier = Modifier.width(160.dp).aspectRatio(16f / 9f)) {
                            when {
                                pickedImage != null -> Image(painter = rememberImagePainter(pickedImage), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                !removeImage && loaded?.imageUrl != null -> WebImage(loaded?.imageUrl, modifier = Modifier.fillMaxSize())
                                else -> LabelText(text = stringResource(R.string.no_image), color = getForegroundColor().copy(0.6f))
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BorderedButton(label = stringResource(R.string.change_image), onClick = { pickImage.launch("image/*") })
                            if (pickedImage != null || (!removeImage && loaded?.imageUrl != null)) {
                                BorderedButton(label = stringResource(R.string.remove_image), onClick = {
                                    pickedImage = null
                                    removeImage = loaded?.imageUrl != null
                                })
                            }
                        }
                    }
                }
            }

            TextField(
                value = title,
                onValueChange = { title = it.take(300) },
                label = { Text(stringResource(R.string.upload_video_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = description,
                onValueChange = { description = it.take(5000) },
                label = { Text(stringResource(R.string.description)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            if (type == ProgramType.SEASON || type == ProgramType.EPISODE) {
                TextField(
                    value = number,
                    onValueChange = { number = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text(stringResource(R.string.number)) },
                    singleLine = true,
                    isError = numberInvalid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (type == ProgramType.EPISODE) {
                ChoiceField(
                    label = stringResource(R.string.show),
                    selected = showId,
                    choices = shows.map { Choice(it.id, it.title) },
                    onPick = { picked ->
                        if (picked != null && picked != showId) {
                            showId = picked
                            seasonId = null
                        }
                    },
                    createLabel = stringResource(R.string.new_show_ellipsis),
                    onCreate = { prompt = ProgramType.SHOW }
                )
                ChoiceField(
                    label = stringResource(R.string.season),
                    selected = seasonId,
                    choices = listOf(Choice(null, stringResource(R.string.no_season))) + seasons.map { Choice(it.id, seasonTitle(context, it)) },
                    onPick = { seasonId = it },
                    createLabel = stringResource(R.string.new_season_ellipsis),
                    onCreate = { prompt = ProgramType.SEASON },
                    enabled = showId != null
                )
            }
            if (hasWindow) {
                ReleaseWindowsFields(
                    windows = windows,
                    single = !windowsSupported,
                    onChange = {
                        windows = it
                        windowsEdited = true
                    }
                )
            }

            error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 4) }
            ButtonBar {
                PrimaryButton(
                    label = stringResource(if (creating) R.string.create else R.string.save),
                    disabled = busy || (type != ProgramType.SEASON && title.isBlank()) || windowInvalid || numberInvalid ||
                        (type == ProgramType.EPISODE && showId == null),
                    onClick = { save() },
                    modifier = Modifier.weight(1f)
                )
                if (!creating) {
                    BorderedButton(
                        label = stringResource(R.string.delete),
                        disabled = busy,
                        onClick = { confirmDelete = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // A video goes into a show; an episode out of its show.
            val item = loaded
            if (item != null && type == ProgramType.VIDEO) {
                Spacer(Modifier.height(8.dp))
                LabelText(text = stringResource(R.string.put_in_show), fontWeight = FontWeight.Bold)
                LabelText(text = stringResource(R.string.put_in_show_hint), color = getForegroundColor().copy(0.7f), maxLines = 4)
                ChoiceField(
                    label = stringResource(R.string.show),
                    selected = attachShowId,
                    choices = listOf(Choice(null, stringResource(R.string.pick_show))) + shows.map { Choice(it.id, it.title) },
                    onPick = { attachShowId = it },
                    createLabel = stringResource(R.string.new_show_ellipsis),
                    onCreate = { prompt = ProgramType.SHOW }
                )
                ChoiceField(
                    label = stringResource(R.string.season),
                    selected = attachSeasonId,
                    choices = listOf(Choice(null, stringResource(R.string.no_season))) + attachSeasons.map { Choice(it.id, seasonTitle(context, it)) },
                    onPick = { attachSeasonId = it },
                    createLabel = stringResource(R.string.new_season_ellipsis),
                    onCreate = { prompt = ProgramType.SEASON },
                    enabled = attachShowId != null
                )
                BorderedButton(
                    label = stringResource(R.string.put_in_show_action),
                    disabled = busy || attachShowId == null,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val episodeId = programs.attachVideo(item.id, attachShowId!!, attachSeasonId)
                                busy = false
                                navController.popBackStack()
                                navController.navigate("edit_content/episode?id=$episodeId")
                            } catch (e: Exception) {
                                failed(e)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (item != null && type == ProgramType.EPISODE) {
                Spacer(Modifier.height(8.dp))
                BorderedButton(
                    label = stringResource(R.string.make_standalone_video),
                    disabled = busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val videoId = programs.detachEpisode(item.id)
                                busy = false
                                navController.popBackStack()
                                navController.navigate("edit_content/video?id=$videoId")
                            } catch (e: Exception) {
                                failed(e)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (confirmDelete) {
        val message = when (type) {
            ProgramType.SHOW -> R.string.confirm_delete_show
            ProgramType.SEASON -> R.string.confirm_delete_season
            else -> R.string.confirm_delete_item
        }
        GenericDialog(onDismissRequest = { confirmDelete = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabelText(text = stringResource(message, title.ifBlank { "…" }), maxLines = 6)
                ButtonBar {
                    BorderedButton(label = stringResource(R.string.cancel), onClick = { confirmDelete = false }, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        label = stringResource(R.string.delete),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            confirmDelete = false
                            busy = true
                            scope.launch {
                                try {
                                    programs.delete(type, id!!)
                                    busy = false
                                    navController.popBackStack()
                                    // A deleted show's page is gone too.
                                    if (type == ProgramType.SHOW) navController.popBackStack()
                                } catch (e: Exception) {
                                    failed(e)
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    prompt?.let { what ->
        // Creates a show or season on the fly and picks it.
        val forShow = if (type == ProgramType.VIDEO) attachShowId else showId
        TextPromptDialog(
            title = stringResource(if (what == ProgramType.SHOW) R.string.new_show else R.string.new_season),
            label = stringResource(R.string.upload_video_title),
            allowBlank = what == ProgramType.SEASON,
            onDismiss = { prompt = null },
            onDone = { text ->
                prompt = null
                scope.launch {
                    try {
                        if (what == ProgramType.SHOW) {
                            val created = programs.createShow(text)
                            shows = shows + created
                            if (type == ProgramType.VIDEO) attachShowId = created.id
                            else {
                                showId = created.id
                                seasonId = null
                            }
                        } else if (forShow != null) {
                            val created = programs.createSeason(forShow, text)
                            if (type == ProgramType.VIDEO) {
                                attachSeasons = attachSeasons + created
                                attachSeasonId = created.id
                            } else {
                                seasons = seasons + created
                                seasonId = created.id
                            }
                        }
                    } catch (e: Exception) {
                        failed(e)
                    }
                }
            }
        )
    }
}

/**
 * A playable's release windows: one card per window (an optional name, when it
 * opens and when it closes, each optional) with "Remove", and "Add release
 * window". [single]: an older server that keeps one window only.
 */
@Composable
fun ReleaseWindowsFields(windows: List<ReleaseWindow>, single: Boolean, onChange: (List<ReleaseWindow>) -> Unit) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(stringResource(R.string.release_windows))
        LabelText(
            text = stringResource(if (windows.isEmpty()) R.string.release_windows_none else R.string.release_windows_hint),
            color = getForegroundColor().copy(0.6f),
            fontSize = 12.sp,
            maxLines = 3
        )
        windows.forEachIndexed { index, window ->
            fun change(next: ReleaseWindow) = onChange(windows.toMutableList().also { it[index] = next })
            Column(
                modifier = Modifier.fillMaxWidth().border(1.dp, getForegroundColor().copy(0.15f), RoundedCornerShape(8.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LabelText(
                        text = window.title.ifBlank { context.getString(R.string.release_window_n, index + 1) } +
                            " · " + context.getString(windowStateLabel(window.state())),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onChange(windows.filterIndexed { i, _ -> i != index }) }) { Text(stringResource(R.string.remove)) }
                }
                if (!single) {
                    TextField(
                        value = window.title,
                        onValueChange = { change(window.copy(title = it.take(200))) },
                        label = { Text(stringResource(R.string.release_window_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                DateTimeField(
                    label = stringResource(R.string.release_window_opens),
                    value = window.startsAt,
                    emptyText = stringResource(R.string.release_window_from_start),
                    hint = stringResource(R.string.release_window_opens_hint),
                    onChange = { change(window.copy(startsAt = it)) }
                )
                DateTimeField(
                    label = stringResource(R.string.release_window_closes),
                    value = window.endsAt,
                    emptyText = stringResource(R.string.release_window_for_good),
                    hint = stringResource(R.string.release_window_closes_hint),
                    error = if (window.invalid) stringResource(R.string.release_window_invalid) else null,
                    onChange = { change(window.copy(endsAt = it)) }
                )
            }
        }
        if (!single || windows.isEmpty()) {
            BorderedButton(label = stringResource(R.string.add_release_window), onClick = { onChange(windows + ReleaseWindow()) })
        }
    }
}

private fun windowStateLabel(state: String): Int = when (state) {
    "upcoming" -> R.string.release_window_upcoming
    "closed" -> R.string.release_window_closed
    else -> R.string.release_window_open
}

/**
 * Publish and unpublish date fields with their hints and the check that
 * unpublish comes after publish: the first release window of an upload
 * (register_video turns them into one).
 */
@Composable
fun PublishWindowFields(publishedAt: Date?, unpublishedAt: Date?, onChange: (Date?, Date?) -> Unit) {
    val invalid = publishedAt != null && unpublishedAt != null && !unpublishedAt.after(publishedAt)
    DateTimeField(
        label = stringResource(R.string.publish_date),
        value = publishedAt,
        emptyText = stringResource(R.string.publish_right_away),
        hint = stringResource(R.string.publish_date_hint),
        onChange = { onChange(it, unpublishedAt) }
    )
    DateTimeField(
        label = stringResource(R.string.unpublish_date),
        value = unpublishedAt,
        emptyText = stringResource(R.string.unpublish_never),
        hint = stringResource(R.string.unpublish_date_hint),
        error = if (invalid) stringResource(R.string.unpublish_before_publish) else null,
        onChange = { onChange(publishedAt, it) }
    )
}

/** Asks for a line of text (a new show's or season's title). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextPromptDialog(title: String, label: String, allowBlank: Boolean, onDismiss: () -> Unit, onDone: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    GenericDialog(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LabelText(text = title, fontWeight = FontWeight.Bold)
            TextField(
                value = text,
                onValueChange = { text = it.take(300) },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            ButtonBar {
                BorderedButton(label = stringResource(R.string.cancel), onClick = onDismiss, modifier = Modifier.weight(1f))
                PrimaryButton(
                    label = stringResource(R.string.create),
                    disabled = !allowBlank && text.isBlank(),
                    onClick = { onDone(text.trim()) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
