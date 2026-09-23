package se.stadius.app.features.book

import android.content.Context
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
import se.stadius.app.models.Book

class BookDetailsViewModel : ViewModel() {
    var dispatcher = Dispatchers.IO
    var position: MutableLiveData<Long> = MutableLiveData(0)
    var book: MutableLiveData<Book?> = MutableLiveData(null)
    var isLoading: MutableLiveData<Boolean> = MutableLiveData(true)
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(false)
    var showUrl by mutableStateOf("")
    var status: MutableLiveData<Int> = MutableLiveData(100)
    var bookId by mutableStateOf<String>("")
    var color: MutableLiveData<Color> = MutableLiveData<Color>(Color.Gray)
    var selectedSeasonId: MutableLiveData<String?> = MutableLiveData("")

    @DelicateCoroutinesApi
    fun saveBook(context : Context) {
        viewModelScope.launch {
            StadiusServices.library(context).toggleFavoriteNode(book.value!!.uri!!)
            GlobalScope.launch(Dispatchers.Main) {
                isFavorite.value = !isFavorite.value!!
                if (isFavorite.value!!) {
                    Toast.makeText(context, "You like that", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Sorry you no longer like this", Toast.LENGTH_LONG)
                        .show()

                }
            }
        }
    }

    fun colorize(c: Color) {
        color.value = c
        AppState.backgroundColor.value = c.copy(alpha = 0.5f)
    }

    @DelicateCoroutinesApi
    fun loadBookById(id: String, refresh : Boolean = false, context: Context) {
        Log.v("id", id)
        if (this.showUrl == showUrl && this.bookId == id) return;
        this.showUrl = showUrl
        this.bookId = id
        viewModelScope.launch(dispatcher) {
            GlobalScope.launch(Dispatchers.Main) {
                status.value = 100
                isLoading.value = false
            }
            val stadiusService = StadiusServices.show(context)
            viewModelScope.launch {
                val bookResult = stadiusService.getBook(id)
                if (bookResult != null) {
                    GlobalScope.launch(Dispatchers.Main) {
                        book.value = bookResult
                        isFavorite.value = book.value!!.isSaved
                        val sharedPref = PreferenceManager.getDefaultSharedPreferences(context)
                        position.value = sharedPref.getLong(book.value!!.uri + ":position", 0)
                    }
                } else {
                    Toast.makeText(context, "Couldn't load book", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}