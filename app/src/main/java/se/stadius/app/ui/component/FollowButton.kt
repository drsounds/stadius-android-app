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

class FollowButtonViewModel : ViewModel() {
    var isFollowing : MutableLiveData<Boolean> = MutableLiveData(false)

    @OptIn(DelicateCoroutinesApi::class)
    fun toggleFollowNode(uri : String, context: Context) {
        val stadiusService = createStadiusService(context)
        viewModelScope.launch {
            val follower = stadiusService.toggleFollowNode(uri)
            if (follower != null) {
                GlobalScope.launch(Dispatchers.Main) {
                    isFollowing.value = follower.deleted != null
                }
            }
        }
    }
}

@Composable
fun FollowButton(
    uri: String,
    defaultIsFollowing: Boolean,
    model: FollowButtonViewModel = viewModel()
) {
    val isFollowing = model.isFollowing.observeAsState(initial = defaultIsFollowing)
    val context = LocalContext.current
    LaunchedEffect(defaultIsFollowing) {
        model.isFollowing.value = defaultIsFollowing
    }
    Button(
        onClick={
            model.toggleFollowNode(uri, context)
        }
    ) {
        if (isFollowing.value) {
            Text(
               stringResource(id = R.string.following)
            )
        } else {
            Text(
                stringResource(id = R.string.follow)
            )
        }
    }
}