package se.stadius.app.features.register

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController


@Composable
fun RegisterScreen(
    navController: NavController,
    model: RegisterViewModel = viewModel()
) {
    val isRegistering by model.isRegistering.observeAsState()
    val isError by model.isError.observeAsState()

    RegisterView(
        navController = navController,
        isRegistering = isRegistering!!,
        onSubmit = {
            invitationCode, email, username, password, repeatPassword ->
            model.register(
                invitationCode,
                email,
                username,
                password
            )
         },
        isError = isError!!
    )
}

