package se.stadius.app.features.account
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavController
import se.skyloft.app.features.account.AccountView
import se.stadius.app.features.login.LoginViewModel

@Composable
fun AccountScreen(navController: NavController, loginViewModel: LoginViewModel = viewModel()) {
    val user by loginViewModel.user.observeAsState()
    val context = LocalContext.current
    AccountView(
        navController = navController,
        user = user,
        onLogoutClicked = {
            loginViewModel.logout(context)
        }
    )
}