package se.stadius.app.features.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import getForegroundColor
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.LabelText

/**
 * The Home tab: a stub landing page. It surfaces the user's own playlists
 * (loaded from [se.stadius.app.service.StadiusServices.playlist], the
 * Firestore-backed default) so there's something real to look at until a
 * proper feed is built here.
 */
@Composable
fun HomeScreen(navController: NavController, model: HomeViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val playlists by model.playlists.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        model.load(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        LabelText(text = "Home", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        LabelText(
            text = "Your feed will live here soon. For now, here are your playlists.",
            color = getForegroundColor().copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        if (status == 200 && playlists.isEmpty()) {
            LabelText(text = "You don't have any playlists yet - tap + below to create one.")
        }
        for (playlist in playlists) {
            GenericRow(
                navController = navController,
                node = playlist,
                type = "playlist",
                onClick = { false }
            )
        }
    }
}
