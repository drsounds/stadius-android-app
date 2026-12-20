package se.stadius.app.features.manage_content

import GenericDialog
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getAccentColor
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.service.spacify.ProgramItem
import se.stadius.app.service.spacify.SpacifyPrograms
import se.stadius.app.service.spacify.SpacifyVerticals
import se.stadius.app.service.spacify.VerticalItem
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton
import java.util.Date

/** The vertical editor: a new vertical, or [id]'s. */
fun editVerticalRoute(id: String? = null): String = "edit_vertical" + (id?.let { "?id=$it" } ?: "")

/**
 * Creates or edits a vertical, like the web's vertical sheet: its title and
 * description, what it shows (the file of one of the user's uploaded videos,
 * and/or an https page), the show and episode it is attached to, and when it
 * is published (a later time keeps it scheduled). On an editorial site only
 * its editors get here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditVerticalScreen(navController: NavController, id: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val programs = remember { SpacifyPrograms(context) }
    val verticals = remember { SpacifyVerticals(context) }
    val creating = id.isNullOrBlank()
    var signedIn by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(signedIn)

    var loaded by remember { mutableStateOf<VerticalItem?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var mediaId by remember { mutableStateOf<String?>(null) }
    var interactiveUrl by remember { mutableStateOf("") }
    var showId by remember { mutableStateOf<String?>(null) }
    var episodeId by remember { mutableStateOf<String?>(null) }
    var publishedAt by remember { mutableStateOf<Date?>(Date()) }
    var videos by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var shows by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var episodes by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    fun failed(e: Exception) {
        error = e.message ?: context.getString(R.string.manage_content_failed)
        busy = false
    }

    LaunchedEffect(signedIn, mayEdit, id) {
        if (!signedIn || !mayEdit) return@LaunchedEffect
        try {
            shows = programs.myShows()
            videos = programs.myVideos().filter { it.mediaId != null }
            if (!creating) {
                val item = verticals.get(id!!) ?: throw IllegalStateException(context.getString(R.string.manage_content_not_found))
                loaded = item
                title = item.title
                description = item.description.orEmpty()
                mediaId = item.mediaId
                interactiveUrl = item.interactiveUrl.orEmpty()
                showId = item.showId
                episodeId = item.episodeId
                publishedAt = item.publishedAt ?: Date()
            }
        } catch (e: Exception) {
            failed(e)
        }
    }
    LaunchedEffect(showId) {
        episodes = showId?.let { try { programs.episodes(it) } catch (e: Exception) { emptyList() } }.orEmpty()
        if (episodes.none { it.id == episodeId }) episodeId = null
    }

    val urlInvalid = interactiveUrl.isNotBlank() && !Regex("^https://\\S+$", RegexOption.IGNORE_CASE).matches(interactiveUrl.trim())
    val empty = mediaId == null && interactiveUrl.isBlank()

    fun save() {
        busy = true
        error = null
        scope.launch {
            try {
                verticals.save(
                    if (creating) null else id,
                    VerticalItem(
                        id = id.orEmpty(),
                        title = title,
                        description = description,
                        mediaId = mediaId,
                        interactiveUrl = interactiveUrl,
                        showId = showId,
                        episodeId = episodeId,
                        publishedAt = publishedAt,
                    )
                )
                Toast.makeText(context, R.string.saved, Toast.LENGTH_SHORT).show()
                busy = false
                navController.popBackStack()
            } catch (e: Exception) {
                failed(e)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ManageTopBar(navController, stringResource(if (creating) R.string.new_vertical else R.string.edit_vertical))
        if (!signedIn) {
            ManageSignIn { signedIn = true }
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
            TextField(
                value = title,
                onValueChange = { title = it.take(200) },
                label = { Text(stringResource(R.string.upload_video_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = description,
                onValueChange = { description = it.take(5000) },
                label = { Text(stringResource(R.string.description)) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            ChoiceField(
                label = stringResource(R.string.vertical_file),
                selected = mediaId,
                choices = listOf(Choice(null, stringResource(R.string.vertical_no_file))) +
                    (if (mediaId != null && videos.none { it.mediaId == mediaId }) listOf(Choice(mediaId, stringResource(R.string.vertical_current_file))) else emptyList()) +
                    videos.map { Choice(it.mediaId, it.title.ifBlank { stringResource(R.string.untitled) }) },
                onPick = { mediaId = it }
            )
            TextField(
                value = interactiveUrl,
                onValueChange = { interactiveUrl = it.take(2000) },
                label = { Text(stringResource(R.string.vertical_interactive_url)) },
                supportingText = { Text(stringResource(R.string.vertical_interactive_url_hint)) },
                placeholder = { Text("https://") },
                singleLine = true,
                isError = urlInvalid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
            ChoiceField(
                label = stringResource(R.string.show),
                selected = showId,
                choices = listOf(Choice(null, stringResource(R.string.vertical_no_show))) + shows.map { Choice(it.id, it.title) },
                onPick = { showId = it }
            )
            ChoiceField(
                label = stringResource(R.string.vertical_episode),
                selected = episodeId,
                choices = listOf(Choice(null, stringResource(R.string.vertical_no_episode))) + episodes.map { Choice(it.id, it.title) },
                onPick = { episodeId = it },
                enabled = showId != null
            )
            DateTimeField(
                label = stringResource(R.string.vertical_published_at),
                value = publishedAt,
                emptyText = stringResource(R.string.vertical_published_now),
                hint = stringResource(R.string.vertical_published_hint),
                onChange = { publishedAt = it }
            )
            if (empty) LabelText(text = stringResource(R.string.vertical_needs_content), maxLines = 3)
            error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 4) }
            ButtonBar {
                PrimaryButton(
                    label = stringResource(if (creating) R.string.create else R.string.save),
                    disabled = busy || title.isBlank() || urlInvalid || empty,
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
        }
    }

    if (confirmDelete) {
        GenericDialog(onDismissRequest = { confirmDelete = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabelText(text = stringResource(R.string.confirm_delete_item, title.ifBlank { "…" }), maxLines = 6)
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
                                    verticals.delete(id!!)
                                    busy = false
                                    navController.popBackStack()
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
}
