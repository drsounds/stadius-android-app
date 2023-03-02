package se.skyloft.app.features.account

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import se.stadius.app.R
import se.stadius.app.features.config.ConfigActivity
import se.stadius.app.features.login.LoginViewModel
import se.stadius.app.service.User
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.BorderedButton

@Composable
fun AccountView(
    navController: NavController,
    user: User?,
    onLogoutClicked: () -> Unit,
    loginViewModel : LoginViewModel = viewModel()
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize(1f)
            .padding(0.dp)
    ) {
        Box(
            modifier = Modifier.height(30.dp)
        )
        Row {
            Spacer(
                modifier = Modifier.weight(1f)
            )    
            IconButton(onClick = {
                val i = Intent(context, ConfigActivity::class.java)
                context.startActivity(i)
            }) {
                Icon(
                    painter= painterResource(id = R.drawable.settings),
                    contentDescription = "",
                    tint = contentColorFor(backgroundColor = MaterialTheme.colorScheme.onPrimary)
                )
            }
        }
        Spacer(modifier=Modifier.weight(1f))

        if (user != null) {
            LabelText(text = stringResource(R.string.you_are_logged_in_as, user.username))
            BorderedButton(
                onClick = {
                    onLogoutClicked()
                },
                modifier = Modifier.fillMaxWidth(1f)
            ) {
                LabelText(
                    text = stringResource(R.string.logout).uppercase()
                )
            }
        } else {
            BorderedButton(
                onClick = {

                    loginViewModel.logout(context)
                    //navController.navigate("login")
                },
                modifier = Modifier.fillMaxWidth(1f)
            ) {
                LabelText(
                    text = stringResource(R.string.logout).uppercase(),
                    color = Color.Black
                )
            }
        }
        Spacer(modifier=Modifier.weight(0.3f))
    }
}