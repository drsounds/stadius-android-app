package se.stadius.app.features.add_show

import GenericDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController

@Composable
fun AddShowScreen(
    navController: NavController,
    onDismissRequest: () -> Unit,
    model: AddShowViewModel
) {
    val show by model.show.observeAsState()
    val status by model.status.observeAsState()
    val context = LocalContext.current
    GenericDialog(onDismissRequest = onDismissRequest) {
        AddShowView(
            navController = navController,
            onGoToShowClicked = {
                if (show != null) {
                    navController.navigate("show/" + show!!.id)
                    onDismissRequest()
                }
            },
            status = status!!,
            onAddShowClicked = {
                url ->
                model.addShow(url, context)
            }
        )
    }
}