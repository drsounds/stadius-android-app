package se.stadius.app.features.account
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext

import androidx.navigation.NavController
import se.skyloft.app.features.account.AccountView
import se.stadius.app.features.login.LoginViewModel
import se.stadius.app.googleAuthViewModel
import se.stadius.app.launchGoogleSignIn
import se.stadius.app.loginViewModel

@Composable
fun AccountScreen(navController: NavController) {
    val user by loginViewModel!!.user.observeAsState()
    val googleAccount by googleAuthViewModel!!.account.observeAsState()
    val googleAuthStatus by googleAuthViewModel!!.status.observeAsState(GoogleAuthStatus.READY)
    val context = LocalContext.current
    AccountView(
        navController = navController,
        user = user,
        onLogoutClicked = {
            loginViewModel!!.logout(context)
        },
        googleAccount = googleAccount,
        googleAuthStatus = googleAuthStatus,
        onGoogleSignInClicked = {
            launchGoogleSignIn?.invoke()
        },
        onGoogleSignOutClicked = {
            googleAuthViewModel!!.signOut(context)
        }
    )
}