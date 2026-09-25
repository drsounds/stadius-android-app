package se.stadius.app.features.search

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.service.StadiusServices
import se.stadius.app.service.searchAll
import se.stadius.app.deeplink.DeepLinks
import se.stadius.app.features.node.NodeDetailsViewModel
import se.stadius.app.models.Category
import se.stadius.app.models.Node
import se.stadius.app.models.SearchResult
import java.util.*
import kotlin.concurrent.schedule

class SearchViewModel : NodeDetailsViewModel<SearchResult>() {
    var q : MutableLiveData<String> = MutableLiveData("")
    var nodes : MutableLiveData<List<Node>> = MutableLiveData(listOf())
    var types : MutableLiveData<List<String>> = MutableLiveData(listOf())
    var categories: MutableLiveData<List<Category>> = MutableLiveData(null)
    var nodeType : MutableLiveData<String> = MutableLiveData(null)
    var timerTask : TimerTask? = null
    fun loadCategories(context: Context) {
        viewModelScope.launch {
            val categoriesResult = StadiusServices.browse(context).getCategories()
            GlobalScope.launch(Dispatchers.Main) {
                if (categoriesResult != null) {
                    categories.value = categoriesResult
                } else {
                    Toast.makeText(context, "Failed to load categories", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @DelicateCoroutinesApi
    fun loadSearch(q : String, typ: String? = null, context: Context) {

        this.nodeType.value = typ
        this.q.value = q
        if (q.length < 2 || DeepLinks.isDeepLink(q)) {
            // A deep link is opened rather than searched for (see SearchView).
            timerTask?.cancel()
            this.status.value = 0
            return
        }
        this.status.value = 100
        if (timerTask != null) {
            timerTask!!.cancel()
        }
        timerTask = Timer("search", false).schedule(1000) {

            viewModelScope.launch {
                val result = StadiusServices.searchAll(context, q, typ)
                GlobalScope.launch(Dispatchers.Main) {
                    if (result != null) {
                        val objects = mutableListOf<Node>()
                        val objectTypes = mutableListOf<String>()

                        if (!objectTypes.contains("all")) {
                            objectTypes.add("all")
                        }
                        /*var segments = result.segments
                        if (segments.count() > 10) {
                        //    segments = segments.subList(0, 10)
                        }
                        for (segment in segments) {
                            if (!objectTypes.contains("segment")) {
                                objectTypes.add("segment")
                            }
                            objects.add(
                                segment
                            )
                        }*/
                        var episodes = result.episodes
                        if (episodes.count() > 10) {
                     //       episodes = episodes.subList(0, 10)
                        }
                        for (episode in episodes) {
                            if (!objectTypes.contains("episode")) {
                                objectTypes.add("episode")
                            }
                            objects.add(
                                episode
                            )
                        }
                        var shows = result.shows
                        if (shows.count() > 10) {
                       //     shows = shows.subList(0, 10)
                        }
                        for (show in shows) {
                            if (!objectTypes.contains("show")) {
                                objectTypes.add("show")
                            }
                            objects.add(
                                show
                            )
                        }
                        var playlists = result.playlists
                        if (playlists.count() > 10) {

                         //   playlists = playlists.subList(0, 10)
                        }
                        for (playlist in playlists) {
                            if (!objectTypes.contains("playlist")) {
                                objectTypes.add("playlist")
                            }
                            objects.add(
                                playlist
                            )
                        }
                        var categories = result.categories
                        if (categories.count() > 10) {

                         //   categories = categories.subList(0, 10)
                        }
                        for (category in categories) {
                            if (!objectTypes.contains("category")) {
                                objectTypes.add("category")
                            }
                            objects.add(
                                category
                            )
                        }
                        var books = result.books
                        if (books.count() > 10) {
                            books = books.subList(0, 10)
                        }
                        for (book in books) {
                            if (!objectTypes.contains("book")) {
                                objectTypes.add("book")
                            }
                            objects.add(
                                book
                            )
                        }
                        /*var tracks = result.tracks
                        if (tracks.count() > 10) {
                            tracks = tracks.subList(0, 10)
                        }
                        for (track in tracks) {
                            if (!objectTypes.contains("track")) {
                                objectTypes.add("track")
                            }
                            objects.add(
                                track
                            )
                        }
                        var releases = result.releases
                        if (releases.count() > 10) {
                            releases = releases.subList(0, 10)
                        }
                        for (release in releases) {
                            if (!objectTypes.contains("release")) {
                                objectTypes.add("release")
                            }
                            objects.add(
                                release
                            )
                        }*/
                        node.value = result
                        nodes.value = objects
                        types.value = objectTypes
                        status.value = 200
                    } else {
                        status.value = 500
                    }
                }
            }
        }
    }
    fun setType(type: String?) {
        this.nodeType.value = type
    }
}