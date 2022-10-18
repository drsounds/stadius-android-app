package se.skyloft.app.features.account
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavController
import se.stadius.app.features.login.LoginViewModel

@Composable
fun AccountScreen(navController: NavController, loginViewModel: LoginViewModel = viewModel()) {
    val session by loginViewModel.session.observeAsState()
    val context = LocalContext.current
    AccountView(
        navController = navController,
        user = session!!.user,
        onLogoutClicked = {
            loginViewModel.logout(context)
        }
    )
}