package se.stadius.app.features.live

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberImagePainter
import getForegroundColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PlaybackProgressBar
import java.text.DateFormat
import java.util.Date

/** Loads the public live channels (public_play_channels() in Spacify). */
class LiveChannelsViewModel : ViewModel() {
    /** 0 not loaded, 100 loading, 200 loaded, 500 failed. */
    val status = MutableLiveData(0)
    val channels = MutableLiveData<List<LiveChannel>>(emptyList())

    fun load(context: Context) {
        if (status.value == 100) return
        status.value = 100
        viewModelScope.launch {
            try {
                channels.value = SpacifyApi(context.applicationContext).publicPlayChannels()
                    .mapNotNull { VirtualSchedule.parseChannel(it) }
                status.value = 200
            } catch (e: Exception) {
                status.value = 500
            }
        }
    }
}

/**
 * The channel selector (Space Play's "Live" tab): every public virtual live channel with what it
 * airs right now, how far in it is and what's next, worked out from the schedule on the device
 * ([VirtualSchedule]) and moving on by itself. Tapping one opens it in [VirtualLiveActivity].
 */
@Composable
fun LiveChannelsScreen(model: LiveChannelsViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val channels by model.channels.observeAsState(emptyList())
    var nowMs by remember { mutableStateOf(System.currentTimeMillis().toDouble()) }

    LaunchedEffect(Unit) {
        model.load(context)
    }
    // What's on moves on by itself; the schedule itself reloads every ten minutes.
    LaunchedEffect(Unit) {
        var ticks = 0
        while (true) {
            delay(15_000)
            nowMs = System.currentTimeMillis().toDouble()
            ticks += 1
            if (ticks % 40 == 0) model.load(context)
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            LabelText(
                text = stringResource(R.string.live_channels),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 16.dp)
            )
            LabelText(
                text = stringResource(R.string.live_channels_intro),
                color = getForegroundColor().copy(alpha = 0.7f),
                maxLines = 2,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )
        }
        when {
            status == 500 && channels.isEmpty() -> item {
                LabelText(text = stringResource(R.string.live_channels_failed), maxLines = 3)
            }
            status == 200 && channels.isEmpty() -> item {
                LabelText(text = stringResource(R.string.live_channels_empty), maxLines = 3)
            }
            channels.isEmpty() -> items(3) { ChannelRowPlaceholder() }
        }
        items(channels, key = { it.id }) { channel ->
            ChannelRow(channel, nowMs) { VirtualLiveActivity.open(context, channel.key, channel.name) }
        }
    }
}

@Composable
private fun ChannelRow(channel: LiveChannel, nowMs: Double, onClick: () -> Unit) {
    val (airing, next) = remember(channel, nowMs) { VirtualSchedule.nowAndNext(channel, nowMs) }
    val clock = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
    val art = airing?.item?.imageUrl ?: channel.imageUrl
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(144.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.DarkGray)
        ) {
            if (art != null) {
                Image(
                    painter = rememberImagePainter(art),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LabelText(
                    text = channel.name.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            if (airing != null) {
                LabelText(
                    text = stringResource(R.string.live),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFE5332A))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
                PlaybackProgressBar(
                    progress = airing.progress(nowMs),
                    color = Color(0xFFE5332A),
                    trackColor = Color.Black.copy(alpha = 0.4f),
                    height = 3.dp,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            LabelText(
                text = channel.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = getForegroundColor().copy(alpha = 0.7f)
            )
            LabelText(
                text = airing?.title ?: stringResource(R.string.live_off_air),
                fontWeight = FontWeight.Bold,
                maxLines = 2
            )
            val show = airing?.item?.showTitle?.takeIf { it != airing.title }
            if (show != null) {
                LabelText(text = show, fontSize = 12.sp, color = getForegroundColor().copy(alpha = 0.7f))
            }
            if (next != null) {
                LabelText(
                    text = stringResource(R.string.live_next, clock.format(Date(next.startMs.toLong())), next.title),
                    fontSize = 12.sp,
                    color = getForegroundColor().copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun ChannelRowPlaceholder() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(144.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(6.dp))
                .background(getForegroundColor().copy(alpha = 0.08f))
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.fillMaxWidth(0.4f).aspectRatio(8f).background(getForegroundColor().copy(alpha = 0.08f)))
            Box(modifier = Modifier.fillMaxWidth(0.8f).aspectRatio(10f).background(getForegroundColor().copy(alpha = 0.08f)))
        }
    }
}
