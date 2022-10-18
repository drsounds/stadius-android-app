package se.stadius.app.features.login

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import se.stadius.app.StadiusAppViewModel

@Composable
fun LoginScreen(navController: NavController, loginMode: LoginMode, stadiusAppViewModel: StadiusAppViewModel = viewModel(), model: LoginViewModel = viewModel()) {
    val loginStatus by model.loginStatus.observeAsState()
    val context = LocalContext.current
    LoginView(
        loginStatus = loginStatus!!,
        loginMode = loginMode,
        onSubmit = {
            email,
            username,
            password,
            repeatPassword,
            loginMode ->
            if (loginMode == LoginMode.LOGIN) {
                model.login(
                    username,
                    password,
                    context,
                )
            }
            if (loginMode == LoginMode.REGISTER) {
                if (password == repeatPassword) {
                    model.register(
                        email,
                        username,
                        password,
                        context,
                    )
                }
            }

        }
    )
}
