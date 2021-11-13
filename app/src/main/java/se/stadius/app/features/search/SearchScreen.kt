package se.stadius.app.features.search

import android.view.KeyEvent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import se.stadius.app.utils.navigateStadiusUri
import java.net.URLEncoder

@ExperimentalComposeUiApi
@Composable
fun SearchScreen(navController: NavController, searchViewModel: SearchViewModel = viewModel()) {
    var q by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(modifier= Modifier.fillMaxSize(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.size(50.dp))
        Box(
            modifier = Modifier.padding(13.dp)
        ) {
            TextField(
                value = q,
                onValueChange = { value ->
                    q = value
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    println("done")
                    if (q.startsWith("stadius:") || q.startsWith("rss:")) {
                        navigateStadiusUri(
                            navController,
                            q,
                            context
                        )
                    } else {
                        navigateStadiusUri(
                            navController,
                            "stadius:search:" + URLEncoder.encode(q, "utf-8"),
                            context
                        )
                    }
                })
            )
        }
        Row(
            Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                "Hey! Everything is not yet implemented, sorry, haha"
            )
        }
    }
}
