@file:OptIn(androidx.tv.material3.ExperimentalTvMaterial3Api::class)

package se.stadius.app.tv

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Tab
import androidx.tv.material3.TabRow
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import se.stadius.app.R
import se.stadius.app.features.live.LiveAiring
import se.stadius.app.features.live.LiveChannel
import se.stadius.app.features.live.LiveChannelsViewModel
import se.stadius.app.features.live.VirtualSchedule
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.spacify.SpacifyAuth
import java.text.DateFormat
import java.util.Date

private enum class TvTab(val label: Int) {
    HOME(R.string.tv_tab_home),
    CHANNELS(R.string.tv_tab_channels),
    SEARCH(R.string.tv_tab_search),
    ACCOUNT(R.string.tv_tab_account),
}

/**
 * Space Play on Android TV and Google TV: top navigation tabs (Home, Channels, Search, Account),
 * rows of 16:9 cards moved through with the D-pad, a show page, and the TV players
 * ([TvPlayerActivity], [TvLiveActivity]). Back steps out of a show page, then out of the app.
 */
@Composable
fun SpacePlayTvApp() {
    SpacePlayTvTheme {
        val channelsModel: LiveChannelsViewModel = viewModel()
        var tab by rememberSaveable { mutableStateOf(TvTab.HOME) }
        var openShowId by rememberSaveable { mutableStateOf<String?>(null) }
        val tabFocus = remember { FocusRequester() }

        Box(Modifier.fillMaxSize().background(Color.Black)) {
            val showId = openShowId
            if (showId != null) {
                BackHandler { openShowId = null }
                TvShowScreen(showId)
            } else {
                Column(Modifier.fillMaxSize()) {
                    TabRow(
                        selectedTabIndex = tab.ordinal,
                        modifier = Modifier
                            .padding(start = TvSafeHorizontal, top = TvSafeVertical, bottom = 12.dp)
                            .focusRequester(tabFocus),
                    ) {
                        TvTab.values().forEach { item ->
                            Tab(
                                selected = tab == item,
                                onFocus = { tab = item },
                                onClick = { tab = item },
                            ) {
                                Text(
                                    text = stringResource(item.label),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                    Box(Modifier.fillMaxSize()) {
                        when (tab) {
                            TvTab.HOME -> TvHomeScreen(channelsModel, onOpenShow = { openShowId = it })
                            TvTab.CHANNELS -> TvChannelsScreen(channelsModel)
                            TvTab.SEARCH -> TvSearchScreen(onOpenShow = { openShowId = it })
                            TvTab.ACCOUNT -> TvAccountScreen()
                        }
                    }
                }
                LaunchedEffect(Unit) {
                    try {
                        tabFocus.requestFocus()
                    } catch (e: IllegalStateException) {
                        // Not laid out yet; the system gives the first focusable focus instead.
                    }
                }
            }
        }
    }
}

/** The wall clock, ticking every 15 seconds, for now/next and the live progress bars. */
@Composable
private fun rememberNowMs(): Double {
    var now by remember { mutableStateOf(System.currentTimeMillis().toDouble()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            now = System.currentTimeMillis().toDouble()
        }
    }
    return now
}

private val clock: DateFormat get() = DateFormat.getTimeInstance(DateFormat.SHORT)

private fun openTile(context: Context, tile: TvTile, onOpenShow: (String) -> Unit) {
    if (tile.isShow) onOpenShow(tile.id) else TvPlayerActivity.open(context, tile.id)
}

private fun playEpisode(context: Context, episode: Episode) {
    if (episode.playableOnTv) {
        TvPlayerActivity.open(context, episode.id)
    } else {
        Toast.makeText(context, R.string.tv_not_playable, Toast.LENGTH_SHORT).show()
    }
}

private fun watchChannel(context: Context, channels: List<LiveChannel>, channel: LiveChannel) {
    TvLiveActivity.open(context, channels, channels.indexOf(channel).coerceAtLeast(0))
}

// ---- Home ---------------------------------------------------------------------------------

@Composable
private fun TvHomeScreen(channelsModel: LiveChannelsViewModel, onOpenShow: (String) -> Unit, model: TvHomeViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(TvStatus.IDLE)
    val shows by model.shows.observeAsState(emptyList())
    val videos by model.videos.observeAsState(emptyList())
    val continueFlow = remember { model.continueWatching(context) }
    val continueWatching by continueFlow.collectAsState(initial = emptyList())
    val channels by channelsModel.channels.observeAsState(emptyList())
    val nowMs = rememberNowMs()
    LaunchedEffect(Unit) {
        model.load(context)
        if (channelsModel.status.value != 200) channelsModel.load(context)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = TvSafeVertical),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (continueWatching.isNotEmpty()) {
            item(key = "continue") {
                TvRow(stringResource(R.string.tv_row_continue), continueWatching, key = { it.uri }) { tile ->
                    TvTileCard(tile.title, null, tile.imageUrl, progress = tile.progress, onClick = { openTile(context, tile, onOpenShow) })
                }
            }
        }
        if (channels.isNotEmpty()) {
            item(key = "channels") {
                TvRow(stringResource(R.string.tv_row_channels), channels, key = { it.id }) { channel ->
                    val (airing, next) = VirtualSchedule.nowAndNext(channel, nowMs)
                    TvTileCard(
                        title = channel.name,
                        // Between broadcasts: what's up next.
                        subtitle = airing?.title
                            ?: next?.let { "${stringResource(R.string.live_up_next)}: ${it.title}" }
                            ?: stringResource(R.string.tv_off_air),
                        imageUrl = airing?.item?.imageUrl ?: channel.imageUrl,
                        progress = airing?.progress(nowMs),
                        badge = if (airing != null) stringResource(R.string.live) else null,
                        onClick = { watchChannel(context, channels, channel) },
                    )
                }
            }
        }
        if (shows.isNotEmpty()) {
            item(key = "shows") {
                TvRow(stringResource(R.string.tv_row_shows), shows, key = { it.uri }) { tile ->
                    TvTileCard(tile.title, tile.subtitle, tile.imageUrl, onClick = { openTile(context, tile, onOpenShow) })
                }
            }
        }
        if (videos.isNotEmpty()) {
            item(key = "videos") {
                TvRow(stringResource(R.string.tv_row_videos), videos, key = { it.uri }) { tile ->
                    TvTileCard(tile.title, tile.subtitle, tile.imageUrl, onClick = { openTile(context, tile, onOpenShow) })
                }
            }
        }
        if (shows.isEmpty() && videos.isEmpty() && continueWatching.isEmpty() && channels.isEmpty()) {
            item(key = "message") {
                TvMessage(
                    stringResource(
                        when (status) {
                            TvStatus.FAILED -> R.string.tv_failed
                            TvStatus.LOADED -> R.string.spacify_hub_empty
                            else -> R.string.tv_loading
                        }
                    )
                )
            }
        }
    }
}

// ---- Channels -----------------------------------------------------------------------------

/**
 * Every public live channel as a row: what's on now as a 16:9 picture with how far in it is,
 * then now and the next two programmes (worked out on the device by [VirtualSchedule], like the
 * phone app's Channels tab). OK tunes in.
 */
@Composable
private fun TvChannelsScreen(model: LiveChannelsViewModel) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val channels by model.channels.observeAsState(emptyList())
    val nowMs = rememberNowMs()
    LaunchedEffect(Unit) { if (model.status.value != 200) model.load(context) }

    if (channels.isEmpty()) {
        TvMessage(
            stringResource(
                when (status) {
                    500 -> R.string.live_channels_failed
                    200 -> R.string.live_channels_empty
                    else -> R.string.tv_loading
                }
            )
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(start = TvSafeHorizontal, end = TvSafeHorizontal, top = 8.dp, bottom = TvSafeVertical),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(channels, key = { _, it -> it.id }) { _, channel ->
            val schedule = remember(channel, nowMs) {
                VirtualSchedule.timeline(channel, nowMs, nowMs + 12 * 3_600_000.0).filter { it.endMs > nowMs }.take(3)
            }
            TvChannelRow(channel, schedule, nowMs) { watchChannel(context, channels, channel) }
        }
    }
}

@Composable
private fun TvChannelRow(channel: LiveChannel, schedule: List<LiveAiring>, nowMs: Double, onClick: () -> Unit) {
    val now = schedule.firstOrNull()?.takeIf { it.startMs <= nowMs }
    val later = schedule.filter { it !== now }.take(2)
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(3.dp, TvAccent), shape = RoundedCornerShape(12.dp)),
        ),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color(0xFF141414),
            focusedContainerColor = Color(0xFF1F2A30),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(320.dp).aspectRatio(16f / 9f)) {
                TvArtwork(
                    imageUrl = now?.item?.imageUrl ?: channel.imageUrl,
                    title = channel.name,
                    progress = now?.progress(nowMs),
                    badge = if (now != null) stringResource(R.string.live) else null,
                )
            }
            Spacer(Modifier.width(24.dp))
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = listOfNotNull(channel.number?.toString(), channel.name).joinToString("  "),
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (now != null) stringResource(R.string.tv_now, now.title) else stringResource(R.string.tv_off_air),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                later.forEach { airing ->
                    Text(
                        text = stringResource(R.string.tv_at, clock.format(Date(airing.startMs.toLong())), airing.title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

// ---- Show ---------------------------------------------------------------------------------

/** A show: its cover, name and description with Play, then a row of episodes per season. */
@Composable
private fun TvShowScreen(showId: String, model: TvShowViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(TvStatus.IDLE)
    val show by model.show.observeAsState(null)
    val playFocus = remember { FocusRequester() }
    LaunchedEffect(showId) { model.load(context, showId) }

    val current = show?.takeIf { it.id == showId || status == TvStatus.LOADED }
    if (current == null) {
        TvMessage(stringResource(if (status == TvStatus.FAILED) R.string.tv_failed else R.string.tv_loading), Modifier.padding(top = TvSafeVertical))
        return
    }
    val seasons = current.seasons.filter { it.episodes.isNotEmpty() }
    val first = current.episodes.firstOrNull { it.playableOnTv }

    LazyColumn(
        contentPadding = PaddingValues(top = TvSafeVertical, bottom = TvSafeVertical),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "header") { TvShowHeader(current, first, playFocus) }
        seasons.forEach { season ->
            item(key = "season:${season.id}") {
                TvRow(seasonTitle(current, season, seasons.size), season.episodes, key = { it.id }) { episode ->
                    TvTileCard(
                        title = episode.name,
                        subtitle = episodeSubtitle(episode),
                        imageUrl = episode.imageUrl.takeIf { it.isNotBlank() } ?: current.imageUrl,
                        onClick = { playEpisode(context, episode) },
                    )
                }
            }
        }
        if (seasons.isEmpty()) item(key = "empty") { TvMessage(stringResource(R.string.tv_empty)) }
    }
    LaunchedEffect(current.id, first != null) {
        if (first != null) {
            try {
                playFocus.requestFocus()
            } catch (e: IllegalStateException) {
                // The button isn't laid out yet.
            }
        }
    }
}

@Composable
private fun TvShowHeader(show: Show, first: Episode?, playFocus: FocusRequester) {
    val context = LocalContext.current
    Row(Modifier.padding(horizontal = TvSafeHorizontal), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(420.dp).aspectRatio(16f / 9f)) {
            TvArtwork(show.imageUrl.takeIf { it.isNotBlank() }, show.name)
        }
        Spacer(Modifier.width(32.dp))
        Column(Modifier.widthIn(max = 640.dp)) {
            Text(show.name, style = MaterialTheme.typography.displaySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (show.description.isNotBlank()) {
                Text(
                    text = show.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            if (first != null) {
                Button(
                    onClick = { playEpisode(context, first) },
                    modifier = Modifier.padding(top = 20.dp).focusRequester(playFocus),
                ) {
                    Text(stringResource(R.string.tv_play))
                }
            }
        }
    }
}

@Composable
private fun seasonTitle(show: Show, season: Season, count: Int): String =
    if (count == 1 || season.id == show.id) show.name.takeIf { count == 1 } ?: season.name else season.name

@Composable
private fun episodeSubtitle(episode: Episode): String? = when {
    episode.isUpcoming -> stringResource(R.string.tv_upcoming)
    episode.isExpired -> stringResource(R.string.tv_expired)
    episode.number > 0 -> stringResource(R.string.tv_episode_number, episode.number)
    else -> null
}

// ---- Search -------------------------------------------------------------------------------

@Composable
private fun TvSearchScreen(onOpenShow: (String) -> Unit, model: TvSearchViewModel = viewModel()) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val status by model.status.observeAsState(TvStatus.IDLE)
    val result by model.result.observeAsState(null)
    // Searching while typing would run on every letter of the on-screen keyboard: wait for a pause.
    LaunchedEffect(query) {
        delay(600)
        model.search(context, query)
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = TvSafeVertical),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(key = "field") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.tv_search_hint)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { model.search(context, query) }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = TvAccent,
                    unfocusedBorderColor = Color(0xFF555555),
                    cursorColor = TvAccent,
                    focusedPlaceholderColor = Color(0xFF999999),
                    unfocusedPlaceholderColor = Color(0xFF999999),
                ),
                modifier = Modifier.padding(horizontal = TvSafeHorizontal).widthIn(min = 480.dp, max = 720.dp),
            )
        }
        val shows = result?.shows.orEmpty()
        val episodes = result?.episodes.orEmpty()
        if (shows.isNotEmpty()) {
            item(key = "shows") {
                TvRow(stringResource(R.string.tv_row_shows), shows, key = { it.id }) { show ->
                    TvTileCard(show.name, null, show.imageUrl.takeIf { it.isNotBlank() }, onClick = { onOpenShow(show.id) })
                }
            }
        }
        if (episodes.isNotEmpty()) {
            item(key = "episodes") {
                TvRow(stringResource(R.string.tv_row_videos), episodes, key = { it.id }) { episode ->
                    TvTileCard(
                        title = episode.name,
                        subtitle = episodeSubtitle(episode),
                        imageUrl = episode.imageUrl.takeIf { it.isNotBlank() },
                        onClick = { playEpisode(context, episode) },
                    )
                }
            }
        }
        if (query.isNotBlank() && shows.isEmpty() && episodes.isEmpty()) {
            item(key = "message") {
                TvMessage(
                    when (status) {
                        TvStatus.LOADED -> stringResource(R.string.tv_search_none, query)
                        TvStatus.FAILED -> stringResource(R.string.tv_failed)
                        else -> stringResource(R.string.tv_loading)
                    }
                )
            }
        }
    }
}

// ---- Account ------------------------------------------------------------------------------

/** Whether the TV has an app that opens web pages, which Spacify's OAuth sign-in needs. */
private fun hasBrowser(context: Context): Boolean =
    context.packageManager.resolveActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse("https://${se.stadius.app.BuildConfig.SPACIFY_SITE_DOMAIN}/")),
        PackageManager.MATCH_DEFAULT_ONLY,
    ) != null

@Composable
private fun TvAccountScreen(model: TvAccountViewModel = viewModel()) {
    val context = LocalContext.current
    val user by model.user.observeAsState(null)
    val busy by model.busy.observeAsState(false)
    val failed by model.failed.observeAsState(false)
    val signIn = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) model.completeSignIn(context, result.data)
    }
    LaunchedEffect(Unit) { model.refresh(context) }

    Column(Modifier.padding(horizontal = TvSafeHorizontal, vertical = 16.dp).widthIn(max = 720.dp)) {
        when {
            user != null || SpacifyAuth.isSignedIn(context) -> {
                Text(stringResource(R.string.tv_signed_in), style = MaterialTheme.typography.headlineSmall)
                Text(
                    stringResource(R.string.spacify_signed_in_note),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Button(onClick = { model.signOut(context) }, modifier = Modifier.padding(top = 24.dp)) {
                    Text(stringResource(R.string.tv_sign_out))
                }
            }
            !SpacifyAuth.isConfigured -> AccountNote(R.string.tv_sign_in_unavailable)
            !hasBrowser(context) -> AccountNote(R.string.tv_sign_in_no_browser)
            else -> {
                AccountNote(R.string.tv_signed_out_note)
                Button(
                    enabled = !busy,
                    onClick = { model.signInIntent(context)?.let { signIn.launch(it) } },
                    modifier = Modifier.padding(top = 24.dp),
                ) {
                    Text(stringResource(R.string.tv_sign_in))
                }
                if (failed) AccountNote(R.string.tv_sign_in_failed)
            }
        }
    }
}

@Composable
private fun AccountNote(text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp),
    )
}
