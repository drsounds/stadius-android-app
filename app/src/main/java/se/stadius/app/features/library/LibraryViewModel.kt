package se.stadius.app.features.library

import android.content.Context
import androidx.lifecycle.ViewModel
import okhttp3.Callback
import se.stadius.app.models.Favorite
import se.stadius.app.models.Results
import se.stadius.app.service.StadiusClient

class LibraryViewModel : ViewModel() {

    fun loadLibrary(context : Context) {
        StadiusClient(context).getFavorites("", object : Callback<Results<Favorite>> {

        })
    }
}