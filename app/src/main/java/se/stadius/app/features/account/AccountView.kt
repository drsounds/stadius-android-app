package se.skyloft.app.features.account

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.R
import se.stadius.app.features.account.GoogleAuthStatus
import se.stadius.app.features.config.ConfigActivity
import se.stadius.app.features.login.LoginViewModel
import se.stadius.app.service.User
import se.stadius.app.service.google.GoogleAccountInfo
import se.stadius.app.ui.component.InfoBanner
import se.stadius.app.ui.component.InfoType
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.BorderedButton
import se.stadius.app.ui.component.FilledButton
import se.stadius.app.ui.component.WebImage

@OptIn(ExperimentalCoilApi::class)
@Composable
fun AccountView(
    navController: NavController,
    user: User?,
    onLogoutClicked: () -> Unit,
    googleAccount: GoogleAccountInfo?,
    googleAuthStatus: GoogleAuthStatus,
    onGoogleSignInClicked: () -> Unit,
    onGoogleSignOutClicked: () -> Unit,
    loginViewModel : LoginViewModel = viewModel()
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize(1f)
            .padding(0.dp)
    ) {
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

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(1f)
        ) {
            if (googleAuthStatus == GoogleAuthStatus.ERROR) {
                InfoBanner(
                    type = InfoType.ERROR,
                    text = stringResource(R.string.google_sign_in_error),
                    modifier = Modifier.fillMaxWidth(1f)
                )
            }
            if (googleAccount != null) {
                if (googleAccount.photoUrl != null) {
                    WebImage(
                        url = googleAccount.photoUrl,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                    )
                }
                LabelText(
                    text = stringResource(
                        R.string.signed_in_with_google_as,
                        googleAccount.displayName ?: googleAccount.email ?: ""
                    )
                )
                LabelText(text = stringResource(R.string.google_personalization_note))
                BorderedButton(
                    onClick = onGoogleSignOutClicked,
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    LabelText(text = stringResource(R.string.sign_out_of_google).uppercase())
                }
            } else if (googleAuthStatus == GoogleAuthStatus.PROCESSING) {
                CircularProgressIndicator()
            } else {
                FilledButton(
                    label = stringResource(R.string.sign_in_with_google),
                    onClick = onGoogleSignInClicked,
                    modifier = Modifier.fillMaxWidth(0.8f)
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