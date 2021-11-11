package se.stadius.app.ui.screen

import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import se.stadius.app.utils.navigateStadiusUri

@ExperimentalComposeUiApi
@Composable
fun SearchScreen(navController: NavController, searchViewModel: SearchViewModel) {
    val (focusRequester) = FocusRequester.createRefs()
    var q by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(modifier= Modifier.fillMaxSize(1f)) {
        TextField(
            value = q,
            onValueChange = {
                value ->
                q = value
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { focusRequester.requestFocus() }
            ),
            modifier = Modifier.onKeyEvent {
                if (it.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ENTER){
                    focusRequester.requestFocus()
                    if (q.startsWith("stadius:") || q.startsWith("rss:")) {
                        navigateStadiusUri(
                            navController,
                            q,
                            context
                        )
                    }
                    true
                }
                false
            }
        )
        Text("Hey! Everything is not yet implemented, sorry, haha", modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

class SearchViewModel : ViewModel() {
    fun search(q : String) {

    }
    fun load() {

    }
}