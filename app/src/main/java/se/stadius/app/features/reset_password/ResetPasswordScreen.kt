package se.stadius.app.features.reset_password

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController


@Composable
fun ResetPasswordScreen(
    navController: NavController,
    model: ResetPasswordViewModel = viewModel()
) {
    val isResetting by model.isResetting.observeAsState()
    val isError by model.isError.observeAsState()
    ResetPasswordView(
        navController = navController,
        onSubmit = {
            email ->
            model.resetPassword(email)
        },
        isResetting = isResetting!!,
        isError = isError!!
    )
}

