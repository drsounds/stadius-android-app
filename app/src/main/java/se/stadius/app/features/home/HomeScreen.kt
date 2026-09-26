package se.stadius.app.features.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import getAccentColor
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.LabelText

/**
 * The Home tab: a stub landing page. It surfaces the user's own playlists
 * and hubs (loaded from [se.stadius.app.service.StadiusServices.playlist]
 * and [se.stadius.app.service.StadiusServices.hub], both Firestore-backed
 * defaults) so there's something real to look at until a proper feed is
 * built here.
 */
@Composable
fun HomeScreen(navController: NavController, model: HomeViewModel = viewModel()) {
    val context = LocalContext.current
    val status by model.status.observeAsState(0)
    val playlists by model.playlists.observeAsState(emptyList())
    val hubs by model.hubs.observeAsState(emptyList())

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
            text = "Your feed will live here soon. For now, here are your playlists and hubs.",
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

        Row(
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LabelText(
                text = stringResource(id = R.string.my_hubs),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            LabelText(
                text = stringResource(id = R.string.new_hub),
                color = getAccentColor(),
                modifier = Modifier.clickable { navController.navigate("create_hub") }
            )
        }
        if (status == 200 && hubs.isEmpty()) {
            LabelText(text = stringResource(id = R.string.no_hubs_yet))
        }
        for (hub in hubs) {
            GenericRow(
                navController = navController,
                node = hub,
                type = "hub",
                onClick = { false }
            )
        }
    }
}
