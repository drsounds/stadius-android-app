package se.stadius.app.features.player

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import se.stadius.app.models.Enclosure
import se.stadius.app.models.Episode
import se.stadius.app.service.StadiusServices

/** Which player an episode's media goes to. */
object EpisodeMedia {
    /**
     * True for an enclosure that plays in the persistent audio player (audio/..., e.g. a Mux
     * audio-only stream), which starts in place instead of opening a player activity.
     */
    fun isAudio(enclosure: Enclosure?): Boolean = enclosure?.contentType?.startsWith("audio/") == true

    /**
     * Calls [play] with [episode] once its enclosure says what it is. Space Play's search results
     * and cards don't carry the media file yet (a "spacify:" placeholder enclosure), so audio
     * couldn't be told from video: the episode is fetched first. Anything else is passed through.
     */
    fun resolve(context: Context, episode: Episode, play: (Episode) -> Unit) {
        val enclosure = episode.enclosures.firstOrNull() ?: episode.enclosure
        if (enclosure == null || !enclosure.url.startsWith("spacify:")) {
            play(episode)
            return
        }
        MainScope().launch {
            val full = try {
                withContext(Dispatchers.IO) { StadiusServices.show(context).getEpisode(episode.id, false) }
            } catch (e: Exception) {
                Log.w("EpisodeMedia", "Couldn't load ${episode.id}", e)
                null
            }
            play(full?.takeIf { it.enclosures.isNotEmpty() } ?: episode)
        }
    }
}
