package se.stadius.app.features.add_show

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.R
import se.stadius.app.ui.component.LabelText

@OptIn(ExperimentalMaterial3Api::class)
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
        LabelText(text = stringResource(R.string.enter_rss_url))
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
                LabelText(text = stringResource(R.string.goto_show))
            }
        } else {
            PrimaryButton(onClick = {
                onAddShowClicked(showUrl)
            }) {
                if (status == 100) {
                    CircularProgressIndicator()
                    LabelText(
                        modifier = Modifier,
                        text = stringResource(id = R.string.adding_show)
                    )
                } else {
                    LabelText(
                        modifier = Modifier,
                        text = stringResource(id = R.string.add_show)
                    )
                }
            }
        }
    }
}