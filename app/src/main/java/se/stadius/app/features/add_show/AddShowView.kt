package se.stadius.app.features.add_show

import androidx.compose.foundation.layout.Column
import androidx.compose.material.Button
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.apollographql.apollo3.api.json.BufferedSinkJsonWriter.Companion.string
import se.stadius.app.models.Show
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.R

@Composable
fun AddShowView(
    navController: NavController,
    onGoToShowClicked: () -> Unit,
    status: Int = 0,
    onAddShowClicked: (String) -> Unit
) {
    var showUrl by remember {
        mutableStateOf("")
    }
    Column {
        Text(stringResource(R.string.enter_rss_url))
        TextField(
            value = showUrl,
            onValueChange = {
                value ->
                showUrl = value
            }
        )
        if (status == 201) {
            PrimaryButton(onClick = {
                onGoToShowClicked()
            }) {
                Text(stringResource(R.string.goto_show))
            }
        } else {
            PrimaryButton(onClick = {
                onAddShowClicked(showUrl)
            }) {
                if (status == 100) {
                    CircularProgressIndicator()
                    Text(stringResource(id = R.string.adding_show))
                } else {
                    Text(stringResource(id = R.string.add_show))
                }
            }
        }
    }
}