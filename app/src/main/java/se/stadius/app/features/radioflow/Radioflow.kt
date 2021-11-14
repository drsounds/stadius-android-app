package se.stadius.app.features.radioflow

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import se.stadius.app.db
import se.stadius.app.playerViewModel
import se.stadius.app.repositories.ShowRepository

class Radioflow : ViewModel(), BroadcastReceiver {
    var dispatcher = Dispatchers.IO
    fun mashCast(context: Context) {

        viewModelScope.launch(dispatcher) {
            val shows = db!!.favoriteDao().loadAllSavedObjectsByType("show")
            for (show in shows) {
                val url = show.contentUrl
                    val loadedShow = ShowRepository().loadPodcast(url, context)
                    val episodes = loadedShow.episodes
                    if (episodes.count() > 0) {
                        val latestEpisode = episodes[0]
                        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                        val latestEpisodeGuid = sharedPref.getString("${show.uri}:last", null)
                        if (latestEpisodeGuid == latestEpisodeGuid) {
                            if (latestEpisode.enclosures.count() > 0) {
                                val enclosure = latestEpisode.enclosures.first()
                                playerViewModel.playTrack(enclosure, context, overlay=true)
                            }
                        }
                    }
            }
        }
    }
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent != null) {
            val action = intent.getAction();

            if (action == "com.spotify.music.metadatachanged") {

                val trackId = intent.getStringExtra ("id");
                val artistName = intent.getStringExtra ("artist");
                val albumName = intent.getStringExtra ("album");
                val trackName = intent.getStringExtra ("track");
                val trackLengthInSec = intent.getIntExtra ("length", 0);


            }
        }
    }
}