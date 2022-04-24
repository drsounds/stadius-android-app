package se.stadius.app.ui.component

import android.content.Context
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import se.stadius.app.R
import se.stadius.app.createStadiusService

class FavoriteButtonViewModel : ViewModel() {
    var isFavorite : MutableLiveData<Boolean> = MutableLiveData(null)



    @OptIn(DelicateCoroutinesApi::class)
    fun toggleFavoriteNode(uri : String, context: Context) {
        val stadiusService = createStadiusService(context)
        viewModelScope.launch {
            val favoriteer = stadiusService.toggleFavoriteNode(uri)
            if (favoriteer != null) {
                GlobalScope.launch(Dispatchers.Main) {
                    isFavorite.value = favoriteer.deleted != null
                }
            }
        }
    }
}

@Composable
fun FavoriteButton(
    uri: String,
    defaultIsFavorite: Boolean,
    model: FavoriteButtonViewModel = viewModel()
) {
    val isFavorite = model.isFavorite.observeAsState(initial = defaultIsFavorite)
    val context = LocalContext.current
    LaunchedEffect(defaultIsFavorite) {
        model.isFavorite.value = defaultIsFavorite
    }
    Button(
        onClick={
            model.toggleFavoriteNode(uri, context)
        }
    ) {
        if (isFavorite.value) {
            Text(
                stringResource(id = R.string.saved)
            )
        } else {
            Text(
                stringResource(id = R.string.save)
            )
        }
    }
}