package se.stadius.app.features.login

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import se.stadius.app.StadiusAppViewModel
import se.stadius.app.loginViewModel

@Composable
fun LoginScreen(navController: NavController, loginMode: LoginMode) {
    val loginStatus by loginViewModel.loginStatus.observeAsState()
    val isLoggingIn by loginViewModel.isLoggingIn.observeAsState()
    val context = LocalContext.current
    LoginView(
        navController = navController,
        loginStatus = loginStatus!!,
        loginMode = loginMode,
        isLoggingIn = isLoggingIn!!,
        onSubmit = {
            email,
            username,
            password,
            repeatPassword,
            loginMode ->
            if (loginMode == LoginMode.LOGIN) {
                loginViewModel.login(
                    username,
                    password,
                    context,
                )
            }
            if (loginMode == LoginMode.REGISTER) {
                if (password == repeatPassword) {
                    loginViewModel.register(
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
