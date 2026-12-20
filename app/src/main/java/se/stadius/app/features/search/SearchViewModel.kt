package se.stadius.app.features.search

import android.content.Context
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
    /**
     * What the latest search that found anything found, and for what: the search view shows it
     * while its field is empty. Its query is remembered across restarts (see [restoreLatest]).
     */
    var latestNodes : MutableLiveData<List<Node>> = MutableLiveData(listOf())
    var latestQuery : MutableLiveData<String> = MutableLiveData("")
    var timerTask : TimerTask? = null

    /** Fills [latestNodes] again after a restart, by searching for the remembered query. */
    fun restoreLatest(context: Context) {
        if (latestNodes.value.orEmpty().isNotEmpty()) return
        val query = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LATEST_QUERY, null)
        if (query.isNullOrBlank()) return
        viewModelScope.launch {
            val result = try { StadiusServices.searchAll(context, query, null) } catch (e: Exception) { null } ?: return@launch
            val (objects, _) = nodesOf(result)
            GlobalScope.launch(Dispatchers.Main) {
                // A search made meanwhile wins.
                if (latestNodes.value.orEmpty().isEmpty() && objects.isNotEmpty()) {
                    latestQuery.value = query
                    latestNodes.value = objects
                }
            }
        }
    }

    private fun rememberLatest(context: Context, query: String, objects: List<Node>) {
        if (objects.isEmpty()) return
        latestQuery.value = query
        latestNodes.value = objects
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LATEST_QUERY, query).apply()
    }

    companion object {
        private const val PREFS = "search"
        private const val KEY_LATEST_QUERY = "latest_query"
    }
    /** The top content categories the search view shows while its field is empty. */
    fun loadCategories(context: Context) {
        viewModelScope.launch {
            val categoriesResult = StadiusServices.browse(context).getCategories()
            GlobalScope.launch(Dispatchers.Main) {
                if (categoriesResult != null) {
                    categories.value = categoriesResult
                } else if (categories.value == null) {
                    // Couldn't load them: the search view shows the latest results instead.
                    categories.value = listOf()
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
                        val (objects, objectTypes) = nodesOf(result)
                        rememberLatest(context, q, objects)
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

    /** The results: episodes, shows, playlists, categories and (at most ten) books, and the types among them ("all" first). */
    private fun nodesOf(result: SearchResult): Pair<List<Node>, List<String>> {
        val objects = mutableListOf<Node>()
        val objectTypes = mutableListOf("all")
        val groups: List<Pair<String, List<Node>>> = listOf(
            "episode" to result.episodes,
            "show" to result.shows,
            "playlist" to result.playlists,
            "category" to result.categories,
            "book" to result.books.take(10)
        )
        for ((type, nodes) in groups) {
            if (nodes.isEmpty()) continue
            objectTypes.add(type)
            objects.addAll(nodes)
        }
        return objects to objectTypes
    }
}
