package se.stadius.app.features.manage_channels

import GenericDialog
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import getAccentColor
import getForegroundColor
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.features.manage_content.ButtonBar
import se.stadius.app.features.manage_content.Choice
import se.stadius.app.features.manage_content.ChoiceField
import se.stadius.app.features.manage_content.DateTimeField
import se.stadius.app.features.manage_content.EditorsOnly
import se.stadius.app.features.manage_content.FieldLabel
import se.stadius.app.features.manage_content.ManageSignIn
import se.stadius.app.features.manage_content.ManageTopBar
import se.stadius.app.features.manage_content.rememberMayEditContent
import se.stadius.app.service.spacify.BroadcastItem
import se.stadius.app.service.spacify.ChannelItem
import se.stadius.app.service.spacify.ProgramItem
import se.stadius.app.service.spacify.SpacifyChannels
import se.stadius.app.service.spacify.SpacifyPrograms
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.utils.formatDateTime
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

const val MANAGE_CHANNELS_ROUTE = "manage_channels"

/** The channel editor: a new channel, or [id]'s. */
fun editChannelRoute(id: String? = null): String = "edit_channel" + (id?.let { "?id=$it" } ?: "")

/** The schedule editor of channel [id]: its broadcasts. */
fun channelBroadcastsRoute(id: String): String = "channel_broadcasts/$id"

/**
 * Space Play's "Manage channels" ("+" › Manage channels): the Play channels
 * the user manages (on an editorial site, every editor's channels there), each
 * opening its editor or its schedule, and "New channel". Only a site's editors
 * get here on an editorial site.
 */
@Composable
fun ManageChannelsScreen(navController: NavController) {
    val context = LocalContext.current
    val programs = remember { SpacifyPrograms(context) }
    val channelsApi = remember { SpacifyChannels(context) }
    var signedIn by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(signedIn)
    var channels by remember { mutableStateOf<List<ChannelItem>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    // Runs again whenever the screen comes back (from an editor), which reloads it.
    LaunchedEffect(signedIn, mayEdit) {
        if (!signedIn || !mayEdit) return@LaunchedEffect
        try {
            channels = channelsApi.myChannels()
            error = null
        } catch (e: Exception) {
            error = e.message ?: context.getString(R.string.manage_content_failed)
        }
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ManageTopBar(navController, stringResource(R.string.manage_channels))
        if (!signedIn) {
            ManageSignIn { signedIn = true }
            return@Column
        }
        if (!mayEdit) {
            EditorsOnly()
            return@Column
        }
        Row(modifier = Modifier.padding(13.dp)) {
            PrimaryButton(
                label = stringResource(R.string.new_channel),
                onClick = { navController.navigate(editChannelRoute()) },
                modifier = Modifier.weight(1f)
            )
        }
        error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 3, modifier = Modifier.padding(13.dp)) }
        val list = channels
        when {
            list == null -> LabelText(text = "…", modifier = Modifier.padding(13.dp))
            list.isEmpty() -> LabelText(text = stringResource(R.string.no_channels_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
            else -> list.forEach { channel ->
                ChannelRow(
                    channel = channel,
                    onEdit = { navController.navigate(editChannelRoute(channel.id)) },
                    onSchedule = { navController.navigate(channelBroadcastsRoute(channel.id)) }
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChannelRow(channel: ChannelItem, onEdit: () -> Unit, onSchedule: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LabelText(
            text = channel.number?.toString() ?: "–",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = getForegroundColor().copy(0.7f)
        )
        Column(modifier = Modifier.weight(1f)) {
            LabelText(text = channel.name.ifBlank { stringResource(R.string.untitled) }, fontWeight = FontWeight.Bold)
            if (channel.autoSchedule) {
                LabelText(text = stringResource(R.string.channel_auto_schedule_on), color = getForegroundColor().copy(0.7f), fontSize = 13.sp)
            }
        }
        BorderedButton(label = stringResource(R.string.channel_schedule), onClick = onSchedule)
    }
}

/**
 * Creates or edits a Play channel, like the web's channel sheet: its name,
 * number, description, the shows it curates, its automatic schedule (on/off,
 * the gap between broadcasts, how many hours ahead) and its break screen
 * (colour and scrolling text). Saving with the automatic schedule on writes
 * the schedule again from now.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditChannelScreen(navController: NavController, id: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val programs = remember { SpacifyPrograms(context) }
    val channelsApi = remember { SpacifyChannels(context) }
    val creating = id.isNullOrBlank()
    var signedIn by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(signedIn)

    var loaded by remember { mutableStateOf<ChannelItem?>(null) }
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var autoSchedule by remember { mutableStateOf(false) }
    var gap by remember { mutableStateOf("60") }
    var hours by remember { mutableStateOf("48") }
    var breakColor by remember { mutableStateOf("") }
    var breakText by remember { mutableStateOf("") }
    var showIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var shows by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var pickShows by remember { mutableStateOf(false) }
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
            if (!creating) {
                val channel = channelsApi.channel(id!!) ?: throw IllegalStateException(context.getString(R.string.manage_content_not_found))
                loaded = channel
                name = channel.name
                number = channel.number?.toString().orEmpty()
                description = channel.description.orEmpty()
                autoSchedule = channel.autoSchedule
                gap = channel.gapSeconds.toString()
                hours = channel.scheduleHours.toString()
                breakColor = channel.interstitialColor.orEmpty()
                breakText = channel.interstitialText.orEmpty()
                showIds = channelsApi.channelShows(channel.id)
            }
        } catch (e: Exception) {
            failed(e)
        }
    }

    val numberInvalid = number.isNotBlank() && number.trim().toIntOrNull()?.takeIf { it in 1..9999 } == null
    val colorInvalid = breakColor.isNotBlank() && !Regex("^#[0-9A-Fa-f]{6}$").matches(breakColor.trim())

    fun save() {
        busy = true
        error = null
        scope.launch {
            try {
                val saved = channelsApi.saveChannel(
                    if (creating) null else id,
                    ChannelItem(
                        id = id.orEmpty(),
                        slug = loaded?.slug,
                        name = name,
                        number = number.trim().toIntOrNull(),
                        description = description,
                        autoSchedule = autoSchedule,
                        gapSeconds = gap.trim().toIntOrNull() ?: 60,
                        scheduleHours = hours.trim().toIntOrNull() ?: 48,
                        interstitialColor = breakColor.trim().ifBlank { null },
                        interstitialText = breakText,
                    )
                )
                channelsApi.saveChannelShows(saved.id, showIds)
                // Its shows or settings may have changed: the automatic schedule is written again from now.
                if (saved.autoSchedule) channelsApi.schedule(saved.id, replan = true)
                Toast.makeText(context, R.string.saved, Toast.LENGTH_SHORT).show()
                busy = false
                navController.popBackStack()
                if (creating) navController.navigate(channelBroadcastsRoute(saved.id))
            } catch (e: Exception) {
                failed(e)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ManageTopBar(navController, stringResource(if (creating) R.string.new_channel else R.string.edit_channel))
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
                value = name,
                onValueChange = { name = it.take(200) },
                label = { Text(stringResource(R.string.channel_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = number,
                onValueChange = { number = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text(stringResource(R.string.channel_number)) },
                supportingText = { Text(stringResource(R.string.channel_number_hint)) },
                singleLine = true,
                isError = numberInvalid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = description,
                onValueChange = { description = it.take(5000) },
                label = { Text(stringResource(R.string.description)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            // Shows
            Column {
                FieldLabel(stringResource(R.string.channel_shows))
                val byId = shows.associateBy { it.id }
                LabelText(
                    text = showIds.mapNotNull { byId[it]?.title }.joinToString(", ").ifBlank { stringResource(R.string.channel_shows_none) },
                    modifier = Modifier.fillMaxWidth().clickable { pickShows = true }.padding(vertical = 8.dp),
                    maxLines = 4
                )
                BorderedButton(label = stringResource(R.string.channel_pick_shows), onClick = { pickShows = true })
            }

            // Automatic schedule
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { autoSchedule = !autoSchedule }) {
                Checkbox(checked = autoSchedule, onCheckedChange = { autoSchedule = it })
                Column(modifier = Modifier.weight(1f)) {
                    LabelText(text = stringResource(R.string.channel_auto_schedule), fontWeight = FontWeight.Bold)
                    LabelText(text = stringResource(R.string.channel_auto_schedule_hint), color = getForegroundColor().copy(0.7f), fontSize = 13.sp, maxLines = 4)
                }
            }
            if (autoSchedule) {
                TextField(
                    value = gap,
                    onValueChange = { gap = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text(stringResource(R.string.channel_schedule_gap)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                TextField(
                    value = hours,
                    onValueChange = { hours = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text(stringResource(R.string.channel_schedule_hours)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Break screen
            TextField(
                value = breakColor,
                onValueChange = { breakColor = it.take(7) },
                label = { Text(stringResource(R.string.channel_break_color)) },
                placeholder = { Text("#1f1f2e") },
                singleLine = true,
                isError = colorInvalid,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = breakText,
                onValueChange = { breakText = it.take(2000) },
                label = { Text(stringResource(R.string.channel_break_text)) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 4) }
            ButtonBar {
                PrimaryButton(
                    label = stringResource(if (creating) R.string.create else R.string.save),
                    disabled = busy || name.isBlank() || numberInvalid || colorInvalid,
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
            if (!creating) {
                BorderedButton(
                    label = stringResource(R.string.channel_schedule),
                    onClick = { navController.navigate(channelBroadcastsRoute(id!!)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (pickShows) {
        GenericDialog(onDismissRequest = { pickShows = false }) {
            Column(modifier = Modifier.padding(16.dp).heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                LabelText(text = stringResource(R.string.channel_shows), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (shows.isEmpty()) LabelText(text = stringResource(R.string.no_shows_yet), maxLines = 3)
                shows.forEach { show ->
                    val picked = show.id in showIds
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable {
                            showIds = if (picked) showIds - show.id else showIds + show.id
                        }
                    ) {
                        Checkbox(checked = picked, onCheckedChange = { on -> showIds = if (on) showIds + show.id else showIds - show.id })
                        LabelText(text = show.title.ifBlank { stringResource(R.string.untitled) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                PrimaryButton(label = stringResource(R.string.done), onClick = { pickShows = false }, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    if (confirmDelete) {
        GenericDialog(onDismissRequest = { confirmDelete = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LabelText(text = stringResource(R.string.confirm_delete_channel, name.ifBlank { "…" }), maxLines = 6)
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
                                    channelsApi.deleteChannel(id!!)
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

/**
 * A channel's schedule, editable like the web's Broadcasts page: its
 * broadcasts from today on, day by day, each opening the broadcast editor;
 * "Add broadcast" puts something on at a set time. Hand-made broadcasts push
 * aside automatic ones they overlap, and the automatic schedule (when on) is
 * topped up after every change; "Fill schedule" does it on demand.
 */
@Composable
fun ChannelBroadcastsScreen(navController: NavController, channelId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val programs = remember { SpacifyPrograms(context) }
    val channelsApi = remember { SpacifyChannels(context) }
    var signedIn by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(signedIn)

    var channel by remember { mutableStateOf<ChannelItem?>(null) }
    var broadcasts by remember { mutableStateOf<List<BroadcastItem>?>(null) }
    var choices by remember { mutableStateOf<List<Choice>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<BroadcastItem?>(null) }
    var reload by remember { mutableStateOf(0) }

    LaunchedEffect(signedIn, mayEdit, channelId, reload) {
        if (!signedIn || !mayEdit) return@LaunchedEffect
        try {
            val current = channel ?: channelsApi.channel(channelId) ?: throw IllegalStateException(context.getString(R.string.manage_content_not_found))
            channel = current
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.time
            broadcasts = channelsApi.broadcasts(channelId, today)
            if (choices.isEmpty()) {
                // What can air: the channel's shows' episodes, then the user's (or site's) videos.
                val episodes = channelsApi.channelShows(channelId).flatMap { showId ->
                    try { programs.episodes(showId) } catch (e: Exception) { emptyList() }
                }
                val videos = try { programs.myVideos() } catch (e: Exception) { emptyList() }
                choices = (episodes + videos).map { Choice(it.uri, it.title.ifBlank { context.getString(R.string.untitled) }) }
            }
            error = null
        } catch (e: Exception) {
            error = e.message ?: context.getString(R.string.manage_content_failed)
        }
    }

    fun afterChange() {
        scope.launch {
            try {
                if (channel?.autoSchedule == true) channelsApi.schedule(channelId)
            } catch (e: Exception) {
                // The schedule is topped up by the server every 15 minutes anyway.
            }
            reload += 1
        }
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ManageTopBar(navController, channel?.name ?: stringResource(R.string.channel_schedule))
        if (!signedIn) {
            ManageSignIn { signedIn = true }
            return@Column
        }
        if (!mayEdit) {
            EditorsOnly()
            return@Column
        }
        Row(modifier = Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(
                label = stringResource(R.string.add_broadcast),
                disabled = channel == null,
                onClick = {
                    editing = BroadcastItem(id = null, channelId = channelId, nodeUri = choices.firstOrNull()?.value.orEmpty(), startsAt = nextQuarterHour())
                },
                modifier = Modifier.weight(1f)
            )
            if (channel?.autoSchedule == true) {
                BorderedButton(
                    label = stringResource(R.string.fill_schedule),
                    disabled = busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val written = channelsApi.schedule(channelId)
                                Toast.makeText(context, context.getString(R.string.schedule_filled, written), Toast.LENGTH_SHORT).show()
                                reload += 1
                            } catch (e: Exception) {
                                error = e.message ?: context.getString(R.string.manage_content_failed)
                            }
                            busy = false
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 3, modifier = Modifier.padding(13.dp)) }
        val list = broadcasts
        val titles = choices.associate { it.value to it.label }
        when {
            list == null -> LabelText(text = "…", modifier = Modifier.padding(13.dp))
            list.isEmpty() -> LabelText(text = stringResource(R.string.no_broadcasts_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
            else -> {
                val dayFormat = DateFormat.getDateInstance(DateFormat.FULL)
                val timeFormat = DateFormat.getTimeInstance(DateFormat.SHORT)
                var lastDay: String? = null
                list.forEach { b ->
                    val day = dayFormat.format(b.startsAt)
                    if (day != lastDay) {
                        lastDay = day
                        LabelText(
                            text = day.replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(start = 13.dp, end = 13.dp, top = 16.dp, bottom = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { editing = b }.padding(horizontal = 13.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LabelText(text = timeFormat.format(b.startsAt), fontWeight = FontWeight.Bold)
                        Column(modifier = Modifier.weight(1f)) {
                            LabelText(text = titles[b.nodeUri] ?: b.title ?: b.nodeUri, maxLines = 2)
                            val meta = listOfNotNull(
                                b.durationSeconds?.let { context.getString(R.string.broadcast_minutes, (it + 59) / 60) },
                                if (b.autoScheduled) context.getString(R.string.broadcast_auto) else null
                            ).joinToString(" · ")
                            if (meta.isNotBlank()) LabelText(text = meta, color = getForegroundColor().copy(0.7f), fontSize = 13.sp)
                        }
                        LabelText(text = ">")
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    editing?.let { current ->
        BroadcastDialog(
            broadcast = current,
            choices = choices,
            onDismiss = { editing = null },
            onSave = { updated ->
                editing = null
                scope.launch {
                    try {
                        channelsApi.saveBroadcast(updated)
                        Toast.makeText(context, R.string.saved, Toast.LENGTH_SHORT).show()
                        afterChange()
                    } catch (e: Exception) {
                        error = e.message ?: context.getString(R.string.manage_content_failed)
                    }
                }
            },
            onDelete = current.id?.let { broadcastId ->
                {
                    editing = null
                    scope.launch {
                        try {
                            channelsApi.deleteBroadcast(broadcastId)
                            afterChange()
                        } catch (e: Exception) {
                            error = e.message ?: context.getString(R.string.manage_content_failed)
                        }
                    }
                }
            }
        )
    }
}

/** The next quarter of an hour from now: where a new broadcast starts. */
private fun nextQuarterHour(): Date = Calendar.getInstance().apply {
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
    val minute = get(Calendar.MINUTE)
    add(Calendar.MINUTE, 15 - minute % 15)
}.time

/** Adds or edits one broadcast: what airs, when, for how long and from where in it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BroadcastDialog(
    broadcast: BroadcastItem,
    choices: List<Choice>,
    onDismiss: () -> Unit,
    onSave: (BroadcastItem) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var nodeUri by remember { mutableStateOf(broadcast.nodeUri.ifBlank { null }) }
    var startsAt by remember { mutableStateOf<Date?>(broadcast.startsAt) }
    var minutes by remember { mutableStateOf(broadcast.durationSeconds?.let { ((it + 59) / 60).toString() }.orEmpty()) }
    var position by remember { mutableStateOf(broadcast.startingPosition.takeIf { it > 0 }?.toString().orEmpty()) }
    var confirmDelete by remember { mutableStateOf(false) }
    // A broadcast of something not in the list (another show's episode, a recording) keeps it.
    val allChoices = if (nodeUri != null && choices.none { it.value == nodeUri }) listOf(Choice(nodeUri, broadcast.title ?: nodeUri!!)) + choices else choices

    GenericDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.padding(16.dp).heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LabelText(text = stringResource(if (broadcast.id == null) R.string.add_broadcast else R.string.edit_broadcast), fontWeight = FontWeight.Bold)
            if (broadcast.autoScheduled) {
                LabelText(text = stringResource(R.string.broadcast_auto_hint), color = getForegroundColor().copy(0.7f), fontSize = 13.sp, maxLines = 4)
            }
            ChoiceField(
                label = stringResource(R.string.broadcast_what),
                selected = nodeUri,
                choices = listOf(Choice(null, stringResource(R.string.broadcast_pick))) + allChoices,
                onPick = { nodeUri = it }
            )
            DateTimeField(
                label = stringResource(R.string.broadcast_starts_at),
                value = startsAt,
                emptyText = stringResource(R.string.broadcast_pick_time),
                onChange = { startsAt = it }
            )
            TextField(
                value = minutes,
                onValueChange = { minutes = it.filter { c -> c.isDigit() }.take(5) },
                label = { Text(stringResource(R.string.broadcast_duration)) },
                supportingText = { Text(stringResource(R.string.broadcast_duration_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = position,
                onValueChange = { position = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text(stringResource(R.string.broadcast_starting_position)) },
                supportingText = { Text(stringResource(R.string.broadcast_starting_position_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            ButtonBar {
                PrimaryButton(
                    label = stringResource(R.string.save),
                    disabled = nodeUri == null || startsAt == null,
                    onClick = {
                        onSave(
                            broadcast.copy(
                                nodeUri = nodeUri!!,
                                startsAt = startsAt!!,
                                durationSeconds = minutes.trim().toIntOrNull()?.takeIf { it > 0 }?.let { it * 60 },
                                startingPosition = position.trim().toIntOrNull() ?: 0,
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                if (onDelete != null) {
                    BorderedButton(label = stringResource(R.string.delete), onClick = { confirmDelete = true }, modifier = Modifier.weight(1f))
                }
            }
            if (confirmDelete && onDelete != null) {
                LabelText(text = stringResource(R.string.confirm_delete_broadcast, startsAt?.let { formatDateTime(it) } ?: ""), maxLines = 4)
                ButtonBar {
                    BorderedButton(label = stringResource(R.string.cancel), onClick = { confirmDelete = false }, modifier = Modifier.weight(1f))
                    PrimaryButton(label = stringResource(R.string.delete), onClick = onDelete, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
