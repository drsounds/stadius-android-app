package se.stadius.app.features.show

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.AppState
import se.stadius.app.service.StadiusServices
import se.stadius.app.deeplink.DeepLink
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.deeplink.ServiceProviders
import se.stadius.app.deeplink.SpacifyServiceProvider
import se.stadius.app.models.Show
import se.stadius.app.models.Season
import se.stadius.app.repositories.ShowRepository


class ShowDetailsViewModel : ViewModel() {
    var show : MutableLiveData<Show?> = MutableLiveData(null)
    var isFollowing : MutableLiveData<Boolean> = MutableLiveData(false)
    var url by mutableStateOf("")
    var status : MutableLiveData<Int?> = MutableLiveData(100)
    var season: MutableLiveData<Season?> = MutableLiveData(null)
    var color : MutableLiveData<Color> = MutableLiveData(Color.Black)
    var selectedSeasonId : MutableLiveData<String> = MutableLiveData(null)
    var id by mutableStateOf("")
    // The ServiceProvider (see se.stadius.app.deeplink) the show was loaded
    // from, or null for one loaded from an RSS feed.
    var provider : String? = null
    // Season to select once the show has loaded, instead of its first one
    // (set when opening a season deep link).
    private var initialSeasonId : String? = null
    var isLoading : MutableLiveData<Boolean> = MutableLiveData(false)

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun toggleFollow(context: Context) {
        viewModelScope.launch {

            val stadiusService = StadiusServices.library(context)
            if (show.value!!.slug != null) {
                val follower = stadiusService.toggleFollowNode("skyloft:show:${show.value!!.slug}")
                GlobalScope.launch(Dispatchers.Main) {
                    isFollowing.value = follower != null
                    if (follower != null) {
                       Toast.makeText(context, "Thanks for following", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Sorry to see you go, but thanks for your time", Toast.LENGTH_LONG).show()
                    }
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
        share.putExtra(Intent.EXTRA_SUBJECT, show.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            show.value!!.url?.takeIf { SpacifyServiceProvider.isPlayUrl(it) }
                ?: provider?.let { DeepLink(it, DeepLinks.TYPE_SHOW, show.value!!.slug).shareUrl }
                ?: "https://open.skyloft.nu/show/" + show.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"));
    }

    @DelicateCoroutinesApi
    fun loadPodcastByFeedUrl(url: String, context: Context) {
        if (this.url == url) return;
        this.url = url
        this.provider = null
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            val showService = ShowRepository()
            val podcast =  showService.loadPodcast(url, context)
            GlobalScope.launch(Dispatchers.Main) {
                show.value = podcast

                if (show.value != null) {
                    isFollowing.value = show.value!!.isSaved
                    selectedSeasonId.value = ""
                    if (season.value != null) {
                        loadSeasonById(season.value!!.id, context)
                    }
                    status.value = 200
                    isLoading.value = false
                } else {
                    status.value = 500
                    isLoading.value = false
                }
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun loadSeasonById(id: String, context: Context) {
        season.value = null
        viewModelScope.launch(Dispatchers.Main) {
            val stadiusService = StadiusServices.show(context, provider)
            viewModelScope.launch {
                val seasonResult = stadiusService.getSeasonById(id)
                GlobalScope.launch(Dispatchers.Main) {
                    if (seasonResult != null) {
                        season.value = seasonResult
                        selectedSeasonId.value = seasonResult.slug
                        if (selectedSeasonId.value == null) {
                            throw NullPointerException("Selected season ID is NULL")
                        }
                        status.value = 200
                    } else {
                        Toast.makeText(context, "Oops! We have some trouble loading the season", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
    /** Opens the show a season belongs to, with that season selected (season deep links). */
    @DelicateCoroutinesApi
    fun loadShowBySeasonId(seasonId: String, context: Context, provider: String = ServiceProviders.default.id) {
        status.value = 100
        viewModelScope.launch {
            val seasonResult = StadiusServices.show(context, provider).getSeasonById(seasonId)
            GlobalScope.launch(Dispatchers.Main) {
                val showId = seasonResult?.show?.slug
                if (showId != null) {
                    loadShowById(showId, false, context, provider, seasonId)
                } else {
                    status.value = 500
                    Toast.makeText(context, "Oops! We have some trouble loading the season", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    @DelicateCoroutinesApi
    fun loadShowById(
        id: String,
        refresh : Boolean,
        context: Context,
        provider: String = ServiceProviders.default.id,
        seasonId: String? = null
    ) {
        if (this.id == id && this.provider == provider) {
            if (show.value != null) status.value = 200
            if (seasonId != null && seasonId != selectedSeasonId.value) {
                loadSeasonById(seasonId, context)
            }
            return
        }
        this.id = id
        this.provider = provider
        this.initialSeasonId = seasonId
        isLoading.value = true
        viewModelScope.launch {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
            }
            val stadiusService = StadiusServices.show(context, provider)
            viewModelScope.launch {
                val showResult = stadiusService.getShow(id, refresh)

                GlobalScope.launch(Dispatchers.Main) {
                    if (showResult != null) {
                        show.value = showResult
                        isFollowing.value = show.value!!.isSaved
                        status.value = 200

                        isLoading.value = false
                        if (show.value != null) {
                            isFollowing.value = show.value!!.isFollowing
                            selectedSeasonId.value = ""
                            if (show.value!!.seasons.isNotEmpty()) {
                                val seasonSlug = initialSeasonId ?: show.value!!.seasons[0].slug
                                initialSeasonId = null
                                selectedSeasonId.value = seasonSlug
                                if (seasonSlug != null) {
                                    loadSeasonById(seasonSlug, context)
                                }
                            }
                        } else {
                            status.value = 500
                        }
                    } else {
                        status.value = 500
                    }
                }
            }
        }
    }
}