package se.stadius.app.features.node

import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import se.stadius.app.models.Node

open class NodeDetailsViewModel<T : Node> : ViewModel() {
    var node : MutableLiveData<T> = MutableLiveData(null)
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(false)
    var color :MutableLiveData<Color> = MutableLiveData(null)
    var status : MutableLiveData<Int> = MutableLiveData(0)
    open val type : String
        get() {
            return "type"
        }
    fun startShare(context: Context) {
        val share = Intent(Intent.ACTION_SEND)
        share.type = "text/plain"
        share.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT)

        // Add data to the intent, the receiving app will decide
        // what to do with it.

        // Add data to the intent, the receiving app will decide
        // what to do with it.
        share.putExtra(Intent.EXTRA_SUBJECT, node.value!!.name)
        share.putExtra(
            Intent.EXTRA_TEXT,
            "https://open.skyloft.nu/" + type + "/" + node.value!!.slug
        )
        context.startActivity(Intent.createChooser(share, "Share link!"));
    }

    @DelicateCoroutinesApi
    fun toggleFavorite(context : Context) {
        viewModelScope.launch {
            StadiusServices.library(context).toggleFavoriteNode(node.value!!.uri!!)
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
}