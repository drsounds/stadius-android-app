package se.stadius.app.features.live

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import getAccentColor
import getForegroundColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.features.manage_channels.channelBroadcastsRoute
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.service.spacify.SpacifyChannels
import se.stadius.app.service.spacify.SpacifySites
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PlaybackProgressBar
import java.text.DateFormat
import java.util.Date

/** The full schedule of one channel: [channelScheduleRoute]. */
const val CHANNEL_SCHEDULE_ROUTE = "channel_schedule/{key}"

fun channelScheduleRoute(key: String) = "channel_schedule/$key"

/** Programmes listed under each channel on the Channels tab: the one on now and the next two. */
private const val UPCOMING_IN_BLOCK = 2

/** Loads the public live channels (public_play_channels() in Spacify), or one of them. */
class LiveChannelsViewModel : ViewModel() {
    /** 0 not loaded, 100 loading, 200 loaded, 500 failed. */
    val status = MutableLiveData(0)
    val channels = MutableLiveData<List<LiveChannel>>(emptyList())

    /** Every public channel, or only [key]'s when given. */
    fun load(context: Context, key: String? = null) {
        if (status.value == 100) return
        status.value = 100
        viewModelScope.launch {
            try {
                val api = SpacifyApi(context.applicationContext)
                val json = if (key == null) api.publicPlayChannels() else listOfNotNull(api.publicPlayChannel(key))
                channels.value = json.mapNotNull { VirtualSchedule.parseChannel(it) }
                    .sortedWith(compareBy<LiveChannel>({ it.number ?: Int.MAX_VALUE }, { it.name.lowercase() }))
                status.value = 200
            } catch (e: Exception) {
                status.value = 500
            }
        }
    }
}

/** The wall clock, ticking every [everyMs]; [onTick] runs on every tick (reloading now and then). */
@Composable
private fun rememberNow(everyMs: Long = 15_000, onTick: (Int) -> Unit = {}): Double {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis().toDouble()) }
    LaunchedEffect(Unit) {
        var ticks = 0
        while (true) {
            delay(everyMs)
            nowMs = System.currentTimeMillis().toDouble()
            ticks += 1
            onTick(ticks)
        }
    }
    return nowMs
}

/**
 * Space Play's "Channels" tab: every public virtual live channel as a block, like a broadcaster's
 * channel guide. Its name and "Show full schedule" on top, the programme on now as a 16:9 picture
 * with how far in it is, then the schedule from now on, all worked out on the device
 * ([VirtualSchedule]) and moving on by itself. Tapping a channel opens it in [VirtualLiveActivity].
 */
@Composable
fun ChannelsScreen(navController: NavController, model: LiveChannelsViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val channels by model.channels.observeAsState(emptyList())
    LaunchedEffect(Unit) { model.load(context) }
    // What's on moves on every 15 seconds; the schedules themselves reload every ten minutes.
    val nowMs = rememberNow { ticks -> if (ticks % 40 == 0) model.load(context) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        when {
            status == 500 && channels.isEmpty() -> item { Message(stringResource(R.string.live_channels_failed)) }
            status == 200 && channels.isEmpty() -> item { Message(stringResource(R.string.live_channels_empty)) }
            channels.isEmpty() -> items(2) { ChannelBlockPlaceholder() }
        }
        items(channels, key = { it.id }) { channel ->
            ChannelBlock(
                channel = channel,
                nowMs = nowMs,
                onOpen = { VirtualLiveActivity.open(context, channel.key, channel.name) },
                onSchedule = { navController.navigate(channelScheduleRoute(channel.key)) }
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    LabelText(text = text, maxLines = 3, modifier = Modifier.padding(16.dp))
}

@Composable
private fun ChannelBlock(channel: LiveChannel, nowMs: Double, onOpen: () -> Unit, onSchedule: () -> Unit) {
    val schedule = remember(channel, nowMs) {
        VirtualSchedule.timeline(channel, nowMs, nowMs + 12 * 3_600_000.0)
    }
    val airing = schedule.firstOrNull { it.startMs <= nowMs && nowMs < it.endMs }
    val upcoming = schedule.filter { it.startMs > nowMs }.take(UPCOMING_IN_BLOCK)
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        ChannelHeader(channel, onSchedule)
        NowPlayingPicture(channel, airing, upcoming.firstOrNull(), nowMs, onOpen)
        ScheduleRow(airing, current = true, onBreak = upcoming.isNotEmpty(), onClick = onOpen)
        upcoming.forEach { ScheduleRow(it, current = false, onClick = onOpen) }
    }
}

/** The channel's logo (its image) or name, and "Show full schedule" on the right. */
@Composable
private fun ChannelHeader(channel: LiveChannel, onSchedule: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (channel.imageUrl != null) {
                Image(
                    painter = rememberImagePainter(channel.imageUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            if (channel.number != null) {
                LabelText(
                    text = channel.number.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = getForegroundColor().copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            LabelText(text = channel.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
        LabelText(
            text = stringResource(R.string.channels_full_schedule).uppercase(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable(onClick = onSchedule).padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

/**
 * The programme on now, edge to edge at 16:9, with how far in it is underneath. Between broadcasts,
 * the channel's break screen: its logo on its background (header image or colour) and what's next.
 */
@Composable
private fun NowPlayingPicture(channel: LiveChannel, airing: LiveAiring?, next: LiveAiring?, nowMs: Double, onClick: () -> Unit) {
    val art = airing?.item?.imageUrl
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)) {
            if (airing == null && next != null) {
                BreakPicture(channel, next)
            } else if (art != null) {
                Image(
                    painter = rememberImagePainter(art),
                    contentDescription = airing.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // No picture: the channel's name, dimmed, like an ident.
                LabelText(
                    text = channel.name,
                    color = Color.White.copy(alpha = 0.25f),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        PlaybackProgressBar(
            progress = airing?.progress(nowMs) ?: 0f,
            color = getAccentColor(),
            trackColor = getForegroundColor().copy(alpha = 0.15f),
            height = 4.dp
        )
    }
}

/** The channel between broadcasts: its logo on its background, "Up next", the time and title. */
@Composable
private fun BreakPicture(channel: LiveChannel, next: LiveAiring) {
    val clock = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
    val break_ = channel.interstitial
    val color = remember(break_.color) {
        break_.color?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }
    } ?: Color(0xFF1F1F2E)
    Box(modifier = Modifier.fillMaxSize().background(color)) {
        if (break_.backgroundUrl != null) {
            Image(
                painter = rememberImagePainter(break_.backgroundUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
        }
        Column(modifier = Modifier.align(Alignment.CenterStart).padding(20.dp)) {
            if (break_.logoUrl != null) {
                Image(
                    painter = rememberImagePainter(break_.logoUrl),
                    contentDescription = channel.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(40.dp).width(120.dp)
                )
            } else {
                LabelText(text = channel.name, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            LabelText(
                text = stringResource(R.string.live_up_next).uppercase(),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            LabelText(
                text = "${clock.format(Date(next.startMs.toLong()))}  ${next.title}",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
        }
    }
}

/** One programme: its start time and title; the one on now is bold on a raised background. */
@Composable
private fun ScheduleRow(airing: LiveAiring?, current: Boolean, onBreak: Boolean = false, onClick: () -> Unit) {
    val clock = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
    val raised = getForegroundColor().copy(alpha = if (current) 0.06f else 0.03f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(raised)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LabelText(
            text = airing?.let { clock.format(Date(it.startMs.toLong())) }.orEmpty(),
            color = getForegroundColor().copy(alpha = 0.6f),
            fontSize = 17.sp,
            modifier = Modifier.width(72.dp)
        )
        LabelText(
            text = airing?.title ?: stringResource(if (onBreak) R.string.live_break else R.string.live_off_air),
            fontSize = 17.sp,
            fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
    }
    if (!current) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(getForegroundColor().copy(alpha = 0.08f)))
    }
}

@Composable
private fun ChannelBlockPlaceholder() {
    val shade = getForegroundColor().copy(alpha = 0.08f)
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Box(modifier = Modifier.padding(16.dp).width(120.dp).height(24.dp).background(shade))
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(shade))
        repeat(3) {
            Box(modifier = Modifier.padding(16.dp).fillMaxWidth(0.6f).height(18.dp).background(shade))
        }
    }
}

/**
 * A channel's full schedule ("Show full schedule"): everything from the programme on now until
 * the end of tomorrow, the one on now bold with how far in it is. Tapping a programme on now opens
 * the channel; later ones only show what's coming.
 */
@Composable
fun ChannelScheduleScreen(navController: NavController, key: String, model: LiveChannelsViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val channel = model.channels.observeAsState(emptyList()).value.firstOrNull()
    LaunchedEffect(key) { model.load(context, key) }
    val nowMs = rememberNow { ticks -> if (ticks % 40 == 0) model.load(context, key) }
    val schedule = remember(channel, nowMs) {
        if (channel == null) emptyList() else {
            val end = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_YEAR, 2)
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
            }.timeInMillis.toDouble()
            VirtualSchedule.timeline(channel, nowMs, end)
        }
    }
    val day = remember { DateFormat.getDateInstance(DateFormat.FULL) }
    // An editor (or the channel's owner) edits its schedule from here.
    var editable by remember { mutableStateOf(false) }
    LaunchedEffect(channel?.id) {
        val id = channel?.id ?: return@LaunchedEffect
        val channels = SpacifyChannels(context)
        editable = channels.canEdit && SpacifySites.refresh(context) && try {
            channels.channel(id) != null
        } catch (e: Exception) {
            false
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp, end = 16.dp)) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        painterResource(R.drawable.outline_arrow_back_24),
                        tint = getForegroundColor(),
                        contentDescription = stringResource(R.string.channels_back)
                    )
                }
                LabelText(
                    text = channel?.name ?: stringResource(R.string.channels),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                if (editable && channel != null) {
                    TextButton(onClick = { navController.navigate(channelBroadcastsRoute(channel.id)) }) {
                        Text(stringResource(R.string.edit_schedule), color = getForegroundColor())
                    }
                }
            }
        }
        when {
            status == 500 && channel == null -> item { Message(stringResource(R.string.live_channels_failed)) }
            status == 200 && channel == null -> item { Message(stringResource(R.string.channels_not_found)) }
            channel == null -> items(6) { Box(modifier = Modifier.padding(16.dp).fillMaxWidth(0.6f).height(18.dp).background(getForegroundColor().copy(alpha = 0.08f))) }
            schedule.isEmpty() -> item { ScheduleRow(null, current = true) { VirtualLiveActivity.open(context, channel.key, channel.name) } }
        }
        var lastDay: String? = null
        schedule.forEach { airing ->
            val thisDay = day.format(Date(airing.startMs.toLong()))
            if (thisDay != lastDay && lastDay != null) {
                item(key = "day-$thisDay") {
                    LabelText(
                        text = thisDay.replaceFirstChar { it.uppercase() },
                        fontWeight = FontWeight.Bold,
                        color = getForegroundColor().copy(alpha = 0.7f),
                        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
                    )
                }
            }
            lastDay = thisDay
            val current = airing.startMs <= nowMs && nowMs < airing.endMs
            item(key = airing.key) {
                if (current && channel != null) {
                    PlaybackProgressBar(
                        progress = airing.progress(nowMs),
                        color = getAccentColor(),
                        trackColor = getForegroundColor().copy(alpha = 0.15f),
                        height = 3.dp
                    )
                }
                ScheduleRow(airing, current = current) {
                    if (current && channel != null) VirtualLiveActivity.open(context, channel.key, channel.name)
                }
            }
        }
    }
}
