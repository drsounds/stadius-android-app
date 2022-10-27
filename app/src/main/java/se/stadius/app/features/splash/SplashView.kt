package se.stadius.app.features.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.ui.component.*

@Composable
fun SplashView(
    navController: NavController
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.fillMaxSize()
    ) {

        Spacer(modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(id = R.drawable.logo),
            tint = getForegroundColor(),
            contentDescription = "Logotype",
            modifier = Modifier.size(180.dp)
        )
        FilledButton(
            label = stringResource(id = R.string.login),
            onClick = {
                navController.navigate("login")
            },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
        }
        /*FilledButton(
            label = stringResource(id = R.string.create_account),
            onClick = {
                navController.navigate("register")
            },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
        }*/
        Spacer(modifier = Modifier.weight(1f))
    }
}