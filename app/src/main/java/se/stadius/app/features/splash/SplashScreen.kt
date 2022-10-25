package se.stadius.app.features.splash

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import se.stadius.app.features.login.SplashView


@Composable
fun SplashScreen(
    navController: NavController
) {
    SplashView(navController = navController)
}