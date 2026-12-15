package se.stadius.app.tv

import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import se.stadius.app.models.CanvasObject
import se.stadius.app.models.Episode
import se.stadius.app.models.SearchResult
import se.stadius.app.models.Show
import se.stadius.app.models.WatchHistoryEntry
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.User
import se.stadius.app.service.spacify.SpacifyAuth

/**
 * The TV app reads everything through the same services as the phone app: [StadiusServices]
 * (SpacifyStadiusService for shows, episodes, videos, the home hub and search, the local library
 * for the watch history) and the live channels' LiveChannelsViewModel. Nothing here talks to
 * Spacify directly.
 */

/** 0 not loaded, 100 loading, 200 loaded, 500 failed (as in the phone app's view models). */
object TvStatus {
    const val IDLE = 0
    const val LOADING = 100
    const val LOADED = 200
    const val FAILED = 500
}

/** A card on the home rows: a show or an episode/video from the home hub. */
data class TvTile(
    val uri: String,
    val title: String,
    val subtitle: String?,
    val imageUrl: String?,
    /** 0-1, how far the user got (continue watching), else null. */
    val progress: Float? = null,
) {
    val type: String get() = uri.split(':').getOrElse(1) { "" }
    val id: String get() = uri.split(':').drop(2).joinToString(":")
    val isShow: Boolean get() = type == "show"
}

class TvHomeViewModel : ViewModel() {
    val status = MutableLiveData(TvStatus.IDLE)
    val shows = MutableLiveData<List<TvTile>>(emptyList())
    val videos = MutableLiveData<List<TvTile>>(emptyList())

    fun load(context: Context, force: Boolean = false) {
        if (status.value == TvStatus.LOADING || (status.value == TvStatus.LOADED && !force)) return
        status.value = TvStatus.LOADING
        viewModelScope.launch {
            try {
                val hub = StadiusServices.browse(context).getHub("")
                val tiles = hub?.objects.orEmpty().mapNotNull { it.toTile() }
                shows.value = tiles.filter { it.isShow }
                videos.value = tiles.filter { !it.isShow }
                status.value = TvStatus.LOADED
            } catch (e: Exception) {
                status.value = TvStatus.FAILED
            }
        }
    }

    /** What the user started but didn't finish, newest first (the phone app's watch history). */
    fun continueWatching(context: Context): Flow<List<TvTile>> =
        StadiusServices.library(context).observeWatchHistory().map { entries ->
            entries.filter { it.canContinue() }.map {
                TvTile(uri = it.uri, title = it.name, subtitle = null, imageUrl = it.imageUrl, progress = it.progress)
            }
        }

    private fun WatchHistoryEntry.canContinue(): Boolean =
        isVideo && !isFinished && position > 0 && uri.startsWith("stadius:episode:")

    private fun CanvasObject.toTile(): TvTile? {
        val uri = uri.takeIf { it.startsWith("stadius:show:") || it.startsWith("stadius:episode:") } ?: return null
        return TvTile(uri = uri, title = name, subtitle = description.takeIf { it.isNotBlank() }, imageUrl = imageUrl.takeIf { it.isNotBlank() })
    }
}

class TvShowViewModel : ViewModel() {
    val status = MutableLiveData(TvStatus.IDLE)
    val show = MutableLiveData<Show?>(null)
    private var loadedId: String? = null

    fun load(context: Context, id: String) {
        if (loadedId == id && status.value != TvStatus.FAILED) return
        loadedId = id
        status.value = TvStatus.LOADING
        viewModelScope.launch {
            val result = try {
                StadiusServices.show(context).getShow(id, false)
            } catch (e: Exception) {
                null
            }
            show.value = result
            status.value = if (result != null) TvStatus.LOADED else TvStatus.FAILED
        }
    }
}

class TvSearchViewModel : ViewModel() {
    val status = MutableLiveData(TvStatus.IDLE)
    val result = MutableLiveData<SearchResult?>(null)
    private var job: Job? = null

    fun search(context: Context, q: String) {
        job?.cancel()
        if (q.isBlank()) {
            result.value = null
            status.value = TvStatus.IDLE
            return
        }
        status.value = TvStatus.LOADING
        job = viewModelScope.launch {
            try {
                result.value = StadiusServices.browse(context).search(q, null)
                status.value = TvStatus.LOADED
            } catch (e: Exception) {
                status.value = TvStatus.FAILED
            }
        }
    }
}

/**
 * The Spacify account on the TV. Signing in is the same OAuth (authorization code with PKCE) as on
 * the phone, which needs a browser on the TV; without one (most Google TV devices) the TV app is
 * used signed out, with every public program and channel.
 */
class TvAccountViewModel : ViewModel() {
    val user = MutableLiveData<User?>(null)
    val busy = MutableLiveData(false)
    val failed = MutableLiveData(false)

    fun refresh(context: Context) {
        if (!SpacifyAuth.isSignedIn(context)) {
            user.value = null
            return
        }
        viewModelScope.launch {
            user.value = try {
                StadiusServices.account(context).getCurrentUser()
            } catch (e: Exception) {
                null
            }
        }
    }

    fun signInIntent(context: Context): Intent? = StadiusServices.account(context).signInIntent()

    fun completeSignIn(context: Context, data: Intent?) {
        busy.value = true
        failed.value = false
        viewModelScope.launch {
            val signedIn = try {
                StadiusServices.account(context).completeSignIn(data)
            } catch (e: Exception) {
                null
            }
            user.value = signedIn
            failed.value = signedIn == null
            busy.value = false
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            try {
                StadiusServices.account(context).logout()
            } catch (e: Exception) {
                // Signed out locally either way.
            }
            user.value = null
        }
    }
}

/** An episode can be played on the TV now (not upcoming or expired, and it has a file). */
val Episode.playableOnTv: Boolean
    get() = !isUpcoming && !isExpired && enclosure != null
