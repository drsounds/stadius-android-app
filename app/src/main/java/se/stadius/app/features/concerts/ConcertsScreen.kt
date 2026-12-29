package se.stadius.app.features.concerts

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import getForegroundColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.ui.component.LabelText

/** Venflow's start view: the public concerts. */
const val CONCERTS_ROUTE = "concerts"

/** One concert: [concertRoute]. */
const val CONCERT_ROUTE = "concert/{key}"

fun concertRoute(key: String) = "concert/$key"

private val LIVE_COLOR = Color(0xFFD7263D)

/** Loads the public concerts, or one of them. A failed refresh keeps what's already shown. */
class ConcertsViewModel : ViewModel() {
    /** 0 not loaded, 100 loading, 200 loaded, 500 failed. */
    val status = MutableLiveData(0)
    val concerts = MutableLiveData<List<Concert>>(emptyList())

    /** Every public concert that hasn't ended, or only [key]'s when given. */
    fun load(context: Context, key: String? = null) {
        if (status.value == 100) return
        status.value = 100
        viewModelScope.launch {
            try {
                val api = SpacifyApi(context.applicationContext)
                val json = if (key == null) api.publicConcerts() else listOfNotNull(api.publicConcert(key))
                concerts.value = json.mapNotNull { Concert.parse(it) }
                status.value = 200
            } catch (e: Exception) {
                status.value = 500
            }
        }
    }
}

/** The wall clock, moving on every 15 seconds; [reload] runs every five minutes. */
@Composable
private fun rememberNowMs(reload: () -> Unit): Long {
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        var ticks = 0
        while (true) {
            delay(15_000)
            nowMs = System.currentTimeMillis()
            ticks += 1
            if (ticks % 20 == 0) reload()
        }
    }
    return nowMs
}

/** The concerts that are on now or coming up, first to start on top. Tapping one opens [ConcertScreen]. */
@Composable
fun ConcertsScreen(navController: NavController, model: ConcertsViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val loaded by model.concerts.observeAsState(emptyList())
    LaunchedEffect(Unit) { model.load(context) }
    val nowMs = rememberNowMs { model.load(context) }
    val concerts = loaded.filter { it.status(nowMs) != ConcertStatus.ENDED }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            LabelText(
                text = stringResource(R.string.concerts),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        when {
            concerts.isNotEmpty() -> items(concerts, key = { it.id }) { concert ->
                ConcertCard(concert, nowMs) { navController.navigate(concertRoute(concert.id)) }
            }
            status == 500 -> item { Failed { model.load(context) } }
            status == 200 -> item { Message(stringResource(R.string.concerts_empty)) }
            else -> items(3) { Placeholder() }
        }
    }
}

/** One concert: its picture, when it is and for how long, who performs and what it is about. */
@Composable
fun ConcertScreen(navController: NavController, key: String, model: ConcertsViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val concert = model.concerts.observeAsState(emptyList()).value.firstOrNull()
    LaunchedEffect(key) { model.load(context, key) }
    val nowMs = rememberNowMs { model.load(context, key) }

    LazyColumn(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        item {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    painterResource(R.drawable.outline_arrow_back_24),
                    tint = getForegroundColor(),
                    contentDescription = stringResource(R.string.concerts_back)
                )
            }
        }
        when {
            concert != null -> item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Picture(concert)
                    Details(concert, nowMs, titleSize = 28)
                    concert.description?.let {
                        LabelText(text = it, maxLines = Int.MAX_VALUE, modifier = Modifier.padding(vertical = 16.dp))
                    }
                }
            }
            status == 500 -> item { Failed { model.load(context, key) } }
            status == 200 -> item { Message(stringResource(R.string.concert_not_found)) }
            else -> item { Placeholder() }
        }
    }
}

@Composable
private fun ConcertCard(concert: Concert, nowMs: Long, onOpen: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Picture(concert)
        Details(concert, nowMs, titleSize = 20)
    }
}

/** The concert's cover, 16:9; nothing without one. */
@Composable
private fun Picture(concert: Concert) {
    if (concert.imageUrl == null) return
    Image(
        painter = rememberImagePainter(concert.imageUrl),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp))
    )
}

@Composable
private fun Details(concert: Concert, nowMs: Long, titleSize: Int) {
    val context = LocalContext.current
    val muted = getForegroundColor().copy(alpha = 0.7f)
    when (concert.status(nowMs)) {
        ConcertStatus.LIVE -> Box(
            modifier = Modifier.padding(top = 8.dp).background(LIVE_COLOR, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            LabelText(text = stringResource(R.string.concert_live), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        ConcertStatus.ENDED -> LabelText(text = stringResource(R.string.concert_ended), color = muted, modifier = Modifier.padding(top = 8.dp))
        ConcertStatus.UPCOMING -> Unit
    }
    LabelText(
        text = concert.title,
        fontSize = titleSize.sp,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 3,
        modifier = Modifier.padding(top = 8.dp)
    )
    if (concert.performers.isNotEmpty()) {
        LabelText(text = concert.performers, maxLines = 2, modifier = Modifier.padding(top = 2.dp))
    }
    val starts = DateUtils.formatDateTime(
        context,
        concert.startsAtMs,
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_WEEKDAY
    )
    LabelText(
        text = "$starts · ${durationText(concert.durationSeconds)}",
        color = muted,
        maxLines = 2,
        modifier = Modifier.padding(top = 2.dp)
    )
}

/** "1 h 30 min", "45 min" or "2 h". */
@Composable
private fun durationText(seconds: Long): String {
    val hours = (seconds / 3600).toInt()
    val minutes = (seconds % 3600 / 60).toInt()
    return when {
        hours == 0 -> stringResource(R.string.concert_minutes, minutes)
        minutes == 0 -> stringResource(R.string.concert_hours, hours)
        else -> stringResource(R.string.concert_hours, hours) + " " + stringResource(R.string.concert_minutes, minutes)
    }
}

@Composable
private fun Message(text: String) {
    LabelText(text = text, maxLines = 4, modifier = Modifier.padding(16.dp))
}

@Composable
private fun Failed(onRetry: () -> Unit) {
    Column {
        Message(stringResource(R.string.concerts_failed))
        TextButton(onClick = onRetry, modifier = Modifier.padding(horizontal = 4.dp)) {
            LabelText(text = stringResource(R.string.concerts_retry), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Placeholder() {
    val shade = getForegroundColor().copy(alpha = 0.08f)
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column {
            Box(modifier = Modifier.fillMaxWidth(0.7f).height(24.dp).background(shade))
            Box(modifier = Modifier.padding(top = 8.dp).fillMaxWidth(0.5f).height(16.dp).background(shade))
        }
    }
}
