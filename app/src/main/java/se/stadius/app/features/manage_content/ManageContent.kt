package se.stadius.app.features.manage_content

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import getAccentColor
import getForegroundColor
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.features.login.SpacifyOAuthActivity
import se.stadius.app.service.spacify.ProgramItem
import se.stadius.app.service.spacify.ProgramType
import se.stadius.app.service.spacify.SpacifyApi
import se.stadius.app.service.spacify.SpacifyAuth
import se.stadius.app.service.spacify.SpacifyPrograms
import se.stadius.app.service.spacify.SpacifySites
import se.stadius.app.service.spacify.SpacifyVerticals
import se.stadius.app.service.spacify.VerticalItem
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.ui.component.WebImage
import se.stadius.app.utils.formatDateTime

/** A page's top bar: back, then its title. */
@Composable
fun ManageTopBar(navController: NavController, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
        TextButton(onClick = { navController.popBackStack() }) { Text("←", color = getForegroundColor(), fontSize = 20.sp) }
        LabelText(text = title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
    }
}

/**
 * What a signed-out user (or one signed in before Space Play asked for
 * entities:write) sees instead of a management screen: sign in to Spacify.
 * [onSignedIn] runs once they may manage content.
 */
@Composable
fun ManageSignIn(onSignedIn: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var signingIn by remember { mutableStateOf(false) }
    val signIn = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            signingIn = false
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            SpacifyAuth.completeAuthorization(context, SpacifyApi(context).http, result.data?.data)
            signingIn = false
            if (SpacifyPrograms(context).canManage) onSignedIn()
        }
    }
    Column(modifier = Modifier.padding(16.dp)) {
        LabelText(
            text = stringResource(
                if (SpacifyAuth.isSignedIn(context)) R.string.manage_content_needs_permission else R.string.manage_content_sign_in
            ),
            maxLines = 4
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
    }
}

/**
 * Whether the user may add and change content here (see [SpacifySites]): the
 * answer kept on the device at once, then Spacify's own once [signedIn].
 */
@Composable
fun rememberMayEditContent(signedIn: Boolean): Boolean {
    val context = LocalContext.current
    var mayEdit by remember { mutableStateOf(SpacifySites.mayEditContent(context)) }
    LaunchedEffect(signedIn) {
        if (signedIn) mayEdit = SpacifySites.refresh(context)
    }
    return mayEdit
}

/** What a signed-in user who isn't an editor of this editorial site sees instead of a management screen. */
@Composable
fun EditorsOnly() {
    LabelText(text = stringResource(R.string.editors_only), maxLines = 5, modifier = Modifier.padding(16.dp))
}

/** A row of a vertical in "Manage content": a 9:16 still, its title and when it's published. */
@Composable
private fun VerticalRow(item: VerticalItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(42.dp).aspectRatio(9f / 16f)) {
            if (item.imageUrl != null) WebImage(item.imageUrl, modifier = Modifier.fillMaxSize())
        }
        Column(modifier = Modifier.weight(1f)) {
            LabelText(text = item.title.ifBlank { stringResource(R.string.untitled) }, fontWeight = FontWeight.Bold)
            item.publishedAt?.let { LabelText(text = formatDateTime(it), color = getForegroundColor().copy(0.7f), fontSize = 13.sp) }
        }
        LabelText(text = ">")
    }
}

/** A row of a show, season, episode or video in the management screens. */
@Composable
fun ProgramRow(item: ProgramItem, subtitle: String? = null, onClick: () -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(96.dp).aspectRatio(16f / 9f)) {
            if (item.imageUrl != null) WebImage(item.imageUrl, modifier = Modifier.fillMaxSize())
        }
        Column(modifier = Modifier.weight(1f)) {
            LabelText(text = item.title.ifBlank { stringResource(R.string.untitled) }, fontWeight = FontWeight.Bold)
            val status = when (item.availability) {
                "upcoming" -> item.publishedAt?.let { context.getString(R.string.availability_upcoming_at, formatDateTime(it)) }
                    ?: context.getString(R.string.availability_upcoming)
                "expired" -> context.getString(R.string.availability_expired)
                else -> null
            }
            if (status != null) LabelText(text = status, color = getAccentColor(), fontSize = 13.sp)
            if (subtitle != null) LabelText(text = subtitle, color = getForegroundColor().copy(0.7f), fontSize = 13.sp)
        }
        LabelText(text = ">")
    }
}

/**
 * Space Play's "Manage content" ("+" › Manage content): the signed-in user's
 * shows (each opening [ManageShowScreen]) and standalone videos (each opening
 * the editor), with "New show" and "Upload video".
 */
@Composable
fun ManageContentScreen(navController: NavController) {
    val context = LocalContext.current
    val programs = remember { SpacifyPrograms(context) }
    var allowed by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(allowed)
    var shows by remember { mutableStateOf<List<ProgramItem>?>(null) }
    var videos by remember { mutableStateOf<List<ProgramItem>?>(null) }
    var verticals by remember { mutableStateOf<List<VerticalItem>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    // Runs again whenever the screen comes back (from an editor), which reloads it.
    LaunchedEffect(allowed, mayEdit) {
        if (!allowed || !mayEdit) return@LaunchedEffect
        try {
            shows = programs.myShows()
            videos = programs.myVideos()
            verticals = try { SpacifyVerticals(context).myVerticals() } catch (e: Exception) { emptyList() }
            error = null
        } catch (e: Exception) {
            error = e.message ?: context.getString(R.string.manage_content_failed)
        }
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ManageTopBar(navController, stringResource(R.string.manage_content))
        if (!allowed) {
            ManageSignIn { allowed = true }
            return@Column
        }
        if (!mayEdit) {
            EditorsOnly()
            return@Column
        }
        Row(modifier = Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(
                label = stringResource(R.string.new_show),
                onClick = { navController.navigate(newContentRoute("show")) },
                modifier = Modifier.weight(1f)
            )
            BorderedButton(
                label = stringResource(R.string.upload_video),
                onClick = { navController.navigate("upload_video") },
                modifier = Modifier.weight(1f)
            )
        }
        error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 3, modifier = Modifier.padding(13.dp)) }

        LabelText(text = stringResource(R.string.my_shows), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(13.dp))
        when {
            shows == null -> LabelText(text = "…", modifier = Modifier.padding(13.dp))
            shows!!.isEmpty() -> LabelText(text = stringResource(R.string.no_shows_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
            else -> shows!!.forEach { show ->
                ProgramRow(show) { navController.navigate(manageShowRoute(show.id)) }
            }
        }

        LabelText(text = stringResource(R.string.my_videos), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(13.dp))
        when {
            videos == null -> LabelText(text = "…", modifier = Modifier.padding(13.dp))
            videos!!.isEmpty() -> LabelText(text = stringResource(R.string.no_videos_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
            else -> videos!!.forEach { video ->
                ProgramRow(video) { navController.navigate(editContentRoute(video.uri)) }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 13.dp)) {
            LabelText(
                text = stringResource(R.string.my_verticals),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f).padding(13.dp)
            )
            BorderedButton(label = stringResource(R.string.new_vertical), onClick = { navController.navigate(editVerticalRoute()) })
        }
        when {
            verticals == null -> LabelText(text = "…", modifier = Modifier.padding(13.dp))
            verticals!!.isEmpty() -> LabelText(text = stringResource(R.string.no_verticals_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
            else -> verticals!!.forEach { vertical ->
                VerticalRow(vertical) { navController.navigate(editVerticalRoute(vertical.id)) }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/**
 * One of the user's shows: edit it, its seasons (add, edit, delete) and its
 * episodes (edit, upload a new one into it).
 */
@Composable
fun ManageShowScreen(navController: NavController, showId: String) {
    val context = LocalContext.current
    val programs = remember { SpacifyPrograms(context) }
    var allowed by remember { mutableStateOf(programs.canManage) }
    val mayEdit = rememberMayEditContent(allowed)
    var show by remember { mutableStateOf<ProgramItem?>(null) }
    var seasons by remember { mutableStateOf<List<ProgramItem>>(emptyList()) }
    var episodes by remember { mutableStateOf<List<ProgramItem>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(allowed, showId) {
        if (!allowed) return@LaunchedEffect
        try {
            show = programs.get(ProgramType.SHOW, showId)
            seasons = programs.seasons(showId)
            episodes = programs.episodes(showId)
            error = null
        } catch (e: Exception) {
            error = e.message ?: context.getString(R.string.manage_content_failed)
        }
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ManageTopBar(navController, show?.title ?: stringResource(R.string.manage_show))
        if (!allowed) {
            ManageSignIn { allowed = true }
            return@Column
        }
        if (!mayEdit) {
            EditorsOnly()
            return@Column
        }
        error?.let { LabelText(text = it, color = getAccentColor(), maxLines = 3, modifier = Modifier.padding(13.dp)) }
        show?.let { current ->
            ProgramRow(current, subtitle = stringResource(R.string.edit_show)) {
                navController.navigate(editContentRoute(current.uri))
            }
        }
        Row(modifier = Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(
                label = stringResource(R.string.upload_episode),
                onClick = { navController.navigate("upload_video?show=$showId") },
                modifier = Modifier.weight(1f)
            )
            BorderedButton(
                label = stringResource(R.string.new_season),
                onClick = { navController.navigate(newContentRoute("season", showId)) },
                modifier = Modifier.weight(1f)
            )
        }

        LabelText(text = stringResource(R.string.seasons), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(13.dp))
        if (seasons.isEmpty()) {
            LabelText(text = stringResource(R.string.no_seasons_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
        }
        seasons.forEach { season ->
            ProgramRow(season.copy(title = seasonTitle(context, season))) { navController.navigate(editContentRoute(season.uri)) }
        }

        LabelText(text = stringResource(R.string.episodes), fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(13.dp))
        val list = episodes
        when {
            list == null -> LabelText(text = "…", modifier = Modifier.padding(13.dp))
            list.isEmpty() -> LabelText(text = stringResource(R.string.no_episodes_yet), modifier = Modifier.padding(13.dp), maxLines = 3)
            else -> {
                val seasonById = seasons.associateBy { it.id }
                // Loose episodes first, then season by season, each by number.
                val ordered = list.sortedWith(compareBy<ProgramItem>(
                    { it.seasonId?.let { id -> seasonById[id]?.number ?: Int.MAX_VALUE } ?: -1 },
                    { it.number ?: Int.MAX_VALUE }
                ))
                ordered.forEach { episode ->
                    val season = episode.seasonId?.let { seasonById[it] }
                    val subtitle = listOfNotNull(
                        season?.let { seasonTitle(context, it) },
                        episode.number?.let { context.getString(R.string.episode_number, it) }
                    ).joinToString(" · ").ifBlank { null }
                    ProgramRow(episode, subtitle) { navController.navigate(editContentRoute(episode.uri)) }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** A season's title, else "Season <number>". */
fun seasonTitle(context: android.content.Context, season: ProgramItem): String =
    season.title.takeIf { it.isNotBlank() } ?: context.getString(R.string.spacify_season, season.number ?: 0)
