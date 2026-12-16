package se.stadius.app.features.player

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlin.text.Regex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show

enum class PlaybackState {
    PLAYING,
    PAUSED,
    BUFFERING,
    UNSTARTED
}

class VideoPlayerViewModel : ViewModel() {
    var enclosure: MutableLiveData<Enclosure?> = MutableLiveData(null)
    var position: MutableLiveData<Float> = MutableLiveData(0.0f)
    var duration: MutableLiveData<Float> = MutableLiveData(0.0f)
    var playbackState: MutableLiveData<PlaybackState> = MutableLiveData(PlaybackState.BUFFERING)
    var status: MutableLiveData<Int> = MutableLiveData(100)

    /**
     * The play queue: the playable episodes of the season (or show) the first
     * episode belongs to, in the order the show lists them. Built once, from
     * the first enclosure that has a show, so skipping keeps the same list.
     */
    val queue: MutableLiveData<List<Episode>> = MutableLiveData(emptyList())
    /** Where in [queue] the playing episode is, -1 when it isn't in it. */
    val queueIndex: MutableLiveData<Int> = MutableLiveData(-1)
    /** The show's other seasons, for "Discover more". */
    val otherSeasons: MutableLiveData<List<Season>> = MutableLiveData(emptyList())
    val show: MutableLiveData<Show?> = MutableLiveData(null)

    /** Puts the episode behind [enclosure] in the queue (building the queue the first time). */
    fun updateQueue(enclosure: Enclosure) {
        val episode = enclosure.consumable as? Episode ?: return
        if (queue.value.isNullOrEmpty()) {
            val (list, season) = PlayQueue.build(episode)
            queue.value = list
            val showValue = episode.show
            show.value = showValue
            otherSeasons.value = showValue?.seasons
                ?.filter { it !== season && it.id != season?.id && PlayQueue.playable(it.episodes).isNotEmpty() }
                .orEmpty()
        }
        queueIndex.value = PlayQueue.indexOf(queue.value.orEmpty(), episode)
    }

    val previousInQueue: Episode?
        get() {
            val index = queueIndex.value ?: -1
            return if (index > 0) queue.value?.getOrNull(index - 1) else null
        }

    val nextInQueue: Episode?
        get() {
            val index = queueIndex.value ?: -1
            val list = queue.value.orEmpty()
            return if (index >= 0) list.getOrNull(index + 1) else null
        }
    @OptIn(DelicateCoroutinesApi::class)
    fun loadEnclosureById(id: String, context: Context) {
        status.value = 100
        val stadiusService = StadiusServices.show(context)
        viewModelScope.launch {
            val data = stadiusService.getEnclosure(id)
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 200
                enclosure.value = data
            }
        }
    }
    @OptIn(DelicateCoroutinesApi::class)
    fun loadEnclosureByUri(uri: Uri, context: Context) {
        val strUri = uri.toString()
        Log.v("uri", strUri)
        val parts = strUri.split(":")
        if (parts.count() > 2) {
            val contentId = parts[2]

            loadEnclosureById(contentId, context)
        } else {
            throw Error("Invalid content uri")
        }
    }
}

/** Builds the video player's play queue from what the show service already loaded. */
object PlayQueue {
    /** Episodes that can be played: they have an enclosure (upcoming and expired ones don't). */
    fun playable(episodes: List<Episode>): List<Episode> =
        episodes.filter { (it.enclosure ?: it.enclosures.firstOrNull()) != null }

    fun sameEpisode(a: Episode, b: Episode): Boolean =
        (a.id.isNotBlank() && a.id == b.id) || (a.slug.isNotBlank() && a.slug == b.slug)

    fun indexOf(queue: List<Episode>, episode: Episode): Int =
        queue.indexOfFirst { sameEpisode(it, episode) }

    /**
     * The queue for [episode] and the season it came from: the season that
     * lists the episode, else the show's episodes, else just the episode.
     */
    fun build(episode: Episode): Pair<List<Episode>, Season?> {
        val show = episode.show
        val seasons = listOfNotNull(episode.season) + show?.seasons.orEmpty()
        seasons.firstOrNull { season -> season.episodes.any { sameEpisode(it, episode) } }?.let { season ->
            return playable(season.episodes) to season
        }
        show?.episodes?.takeIf { list -> list.any { sameEpisode(it, episode) } }?.let {
            return playable(it) to null
        }
        return listOf(episode) to null
    }
}
