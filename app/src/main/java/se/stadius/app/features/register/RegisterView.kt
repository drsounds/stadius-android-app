package se.stadius.app.features.register

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import getForegroundColor
import se.stadius.app.R

import se.stadius.app.ui.component.*


@Composable
fun RegisterView(
    navController: NavController,
    isRegistering: Boolean,
    isError: Boolean,
    onSubmit : (String, String, String, String, String) -> Unit
) {
    val invitationCode = remember { mutableStateOf ("") }
    val emailAddress = remember { mutableStateOf ("") }
    val userName = remember { mutableStateOf("") }
    val passWord = remember { mutableStateOf("") }
    val repeatPassWord = remember { mutableStateOf ("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (isError) {
            InfoBanner(
                type = InfoType.ERROR,
                text = stringResource(R.string.invalid_username_or_password),
                modifier=Modifier.fillMaxWidth(1f)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(id = R.drawable.logo),
            tint = getForegroundColor(),
            contentDescription = "Logotype",
            modifier = Modifier.size(180.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            TextInput(
                value = invitationCode.value,
                onValueChange = { value: String ->
                    invitationCode.value = value
                },
                placeholder = { LabelText(text = stringResource(R.string.invitation_code)) },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextInput(
                value = userName.value,
                onValueChange = { value: String ->
                    userName.value = value
                },
                placeholder = { LabelText(text = stringResource(R.string.username)) },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextInput(
                value = emailAddress.value,
                onValueChange = { value: String ->
                    emailAddress.value = value
                },
                placeholder = { LabelText(text = stringResource(R.string.username)) },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextInput(
                value = passWord.value,
                onValueChange = { value: String ->
                    passWord.value = value
                },
                visualTransformation = PasswordVisualTransformation(),
                placeholder = { LabelText(text = stringResource(R.string.password)) },
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            TextInput(
                value = repeatPassWord.value,
                onValueChange = { value: String ->
                    repeatPassWord.value = value
                },
                placeholder = { LabelText(text = stringResource(R.string.repeat_password)) },
                modifier = Modifier.fillMaxWidth(0.8f)
            )

            if (isRegistering) {
                CircularProgressIndicator()
            } else {
                FilledButton(
                    label = stringResource(id = R.string.register),
                    onClick = {
                        onSubmit(
                            invitationCode.value,
                            emailAddress.value,
                            userName.value,
                            passWord.value,
                            repeatPassWord.value
                        )
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                }
            }
            LabelText(
                modifier = Modifier.clickable {
                    navController.popBackStack()
                },
                text = stringResource(R.string.back_to_splash)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}