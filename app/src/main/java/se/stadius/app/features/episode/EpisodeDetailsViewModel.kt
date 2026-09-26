package se.stadius.app.features.episode

import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.*
import se.stadius.app.AppState
import se.stadius.app.service.StadiusServices
import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.deeplink.ServiceProviders
import se.stadius.app.models.Episode
import se.stadius.app.models.Season
import se.stadius.app.models.Show
import se.stadius.app.service.registerShowFeedWithAnyService
import se.stadius.app.service.rss.RSSFeedStadiusService

class EpisodeDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var show: MutableLiveData<Show?> = MutableLiveData(null)
    var position: MutableLiveData<Long> = MutableLiveData(0)
    var episode: MutableLiveData<Episode?> = MutableLiveData(null)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(false)
    var season: MutableLiveData<Season?> = MutableLiveData(null)
    var showUrl by mutableStateOf("")
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var episodeId by mutableStateOf<String>("")
    var color: MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)
    var selectedSeasonId: MutableLiveData<String?> = MutableLiveData("")
    // The ServiceProvider (see se.stadius.app.deeplink) the episode was loaded
    // from, or null for one loaded from an RSS feed.
    var provider : String? = null

    @DelicateCoroutinesApi
    fun toggleFavorite(context : Context) {
        viewModelScope.launch {
            StadiusServices.library(context).toggleFavoriteNode(episode.value!!.uri)
            GlobalScope.launch(Dispatchers.Main) {
                isFavorite.value = !isFavorite.value!!
                if (isFavorite.value!!) {
                    Toast.makeText(context, "Thanks for saving!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
            }
        }
    }

    fun startShare(context: Context) {
        val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

        // Add data to the intent, the receiving app will decide
        // what to do with it.

        // Add data to the intent, the receiving app will decide
        // what to do with it.
        share.putExtra(Intent.EXTRA_SUBJECT, episode.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            provider?.let { DeepLink(it, DeepLinks.TYPE_EPISODE, episode.value!!.slug).url }
                ?: "https://open.skyloft.nu/episode/" + episode.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"))
    }

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun loadPodcastEpisodeByFeedUrl(showUrl: String, id: String, context: Context) {
        if (this.showUrl == showUrl && this.episodeId == id) return
        this.showUrl = showUrl
        this.episodeId = id
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            val result = StadiusServices.registerShowFeedWithAnyService(context, showUrl)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = result?.first
                provider = result?.second
                if (show.value != null) {
                    // The route this is called from (see MainActivity) hands
                    // in the episode's raw guid, but a registered
                    // ShowStadiusService's own episode ids embed it rather
                    // than being it (see RSSFeedStadiusService) - match by suffix.
                    val guidSuffix = ":${RSSFeedStadiusService.encodeSegment(id)}"
                    for (_season in show.value!!.seasons) {
                        for (_episode in _season.episodes) {
                            if (_episode.id.endsWith(guidSuffix)) {
                                episode.value = _episode
                                season.value = _season
                                selectedSeasonId.value = season.value!!.slug

                                val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                                position.value = sharedPref.getLong(episode.value!!.uri + ":position", 0)
                                loadSeasonById(season.value!!.id, context)

                                status.value = 200

                            }
                        }
                    }
                }
            }
        }
    }

    @Suppress("OPT_IN_IS_NOT_ENABLED")
    @OptIn(DelicateCoroutinesApi::class)
    fun loadSeasonById(id: String, context: Context) {
        season.value = null
        viewModelScope.launch(dispatcher) {
            val stadiusService = StadiusServices.show(context, provider)
            viewModelScope.launch {
                val seasonResult = stadiusService.getSeasonById(id)
                GlobalScope.launch(Dispatchers.Main) {
                    if (seasonResult != null) {
                        season.value = seasonResult
                        selectedSeasonId.value = seasonResult.slug
                        status.value = 200
                    }
                }
            }
        }
    }

    @DelicateCoroutinesApi
    fun loadEpisodeById(id: String, context: Context, provider: String = ServiceProviders.default.id) {
        Log.v("id", id)
        if (this.showUrl == showUrl && this.episodeId == id && this.provider == provider) return
        this.showUrl = showUrl
        this.episodeId = id
        this.provider = provider
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
                isLoading.value = false
            }
            val stadiusService = StadiusServices.show(context, provider)
            viewModelScope.launch {
                val episodeResult = stadiusService.getEpisode(id, false)
                if (episodeResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        episode.value = episodeResult
                        isFavorite.value = episode.value!!.isSaved
                        show.value = episode.value!!.show
                        isFavorite.value = episode.value!!.isFavorite
                        if (show.value == null) {
                            throw Exception("Show is invalid")
                        }
                        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                        position.value = sharedPref.getLong(episode.value!!.uri + ":position", 0)
                        season.value = episode.value!!.season
                        if (season.value != null) {
                            loadSeasonById(season.value!!.slug, context)
                        }
                        status.value = 200
                    }
                } else {
                    status.value = 500
                    Toast.makeText(context, "Couldn't load episode", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}