package se.stadius.app.features.shows

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import se.stadius.app.models.Show

class ShowsViewModel : ViewModel() {
    var shows : MutableLiveData<MutableList<Show>> = MutableLiveData(mutableListOf())
    fun loadShowsInCategory(categoryId: String) {

    }

}