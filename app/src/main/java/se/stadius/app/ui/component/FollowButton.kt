package se.stadius.app.ui.component

import android.content.Context
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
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

@Composable
fun FollowButton(
    modifier : Modifier = Modifier,
    isFollowing: Boolean,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        if (isFollowing) {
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