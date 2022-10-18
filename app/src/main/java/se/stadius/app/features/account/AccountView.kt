package se.skyloft.app.features.account

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType.Companion.Text
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import se.stadius.app.R
import se.stadius.app.features.login.LoginViewModel
import se.stadius.app.ui.component.PrimaryButton
import se.stadius.app.service.User
import se.stadius.app.ui.component.PrimaryButton

@Composable
fun AccountView(
    navController: NavController,
    user: User?,
    onLogoutClicked: () -> Unit,
    loginViewModel : LoginViewModel = viewModel()
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize(1f).padding(13.dp)
    ) {
        Spacer(modifier=Modifier.weight(1f))

        if (user != null) {
            Text(stringResource(R.string.you_are_logged_in_as, user.username))
            Button(
                onClick = {
                    onLogoutClicked()
                },
                modifier = Modifier.fillMaxWidth(1f)
            ) {
                Text(
                    stringResource(R.string.logout).uppercase(),
                    color = Color.Black
                )
            }
        } else {
            Button(
                onClick = {

                    loginViewModel.logout(context)
                    //navController.navigate("login")
                },
                modifier = Modifier.fillMaxWidth(1f)
            ) {
                Text(
                    stringResource(R.string.login).uppercase(),
                    color = Color.Black
                )
            }
        }
        Spacer(modifier=Modifier.weight(0.3f))
    }
}