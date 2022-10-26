package se.stadius.app.features.login

import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import se.stadius.app.loginViewModel

@Composable
fun LoginScreen(navController: NavController) {
    val loginStatus by loginViewModel!!.loginStatus.observeAsState()
    val isLoggingIn by loginViewModel!!.isLoggingIn.observeAsState()

    LoginView(
        navController = navController,
        loginStatus = loginStatus!!,
        isLoggingIn = isLoggingIn!!,
        onSubmit = {
            username,
            password ->
            loginViewModel!!.login(
                username,
                password
            )

        }
    )
}
