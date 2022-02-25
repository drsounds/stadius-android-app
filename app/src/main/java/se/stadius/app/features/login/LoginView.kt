package se.stadius.app.features.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import se.stadius.app.R
import se.stadius.app.ui.component.InfoBanner
import se.stadius.app.ui.component.InfoType

enum class LoginMode {
    LOGIN, REGISTER, RECOVER
}

enum class LoginStatus {
    READY,
    PROCESSING,
    ERROR,
    SUCCESS
}
@Composable
fun LoginView(
    loginStatus: LoginStatus,
    loginMode: LoginMode,
    email: String,
    username: String,
    password: String,
    repeatPassword: String,
    onSubmit : (String, String, String, String, LoginMode) -> Unit
) {
    val emailAddress = remember { mutableStateOf (email) }
    val userName = remember { mutableStateOf(username) }
    val passWord = remember { mutableStateOf(password) }
    val repeatPassWord = remember { mutableStateOf (repeatPassword) }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        if (loginStatus == LoginStatus.ERROR) {
            InfoBanner(
                type = InfoType.ERROR,
                text = stringResource(R.string.invalid_username_or_password),
                modifier=Modifier.fillMaxWidth(1f)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier=Modifier.fillMaxWidth(1f)) {
            if (loginMode == LoginMode.REGISTER || loginMode == LoginMode.RECOVER) {
                TextField(
                    value = emailAddress.value,
                    onValueChange = { value: String ->
                        emailAddress.value = value
                    },
                    placeholder = { Text(stringResource(R.string.email)) },
                    modifier = Modifier.fillMaxWidth(1f)
                )

            }
            if (loginMode == LoginMode.REGISTER || loginMode == LoginMode.LOGIN) {
                TextField(
                    value = userName.value,
                    onValueChange = { value: String ->
                        userName.value = value
                    },
                    placeholder = { Text(stringResource(R.string.username)) },
                    modifier = Modifier.fillMaxWidth(1f)
                )
                TextField(
                    value = passWord.value,
                    onValueChange = { value: String ->
                        passWord.value = value
                    },
                    placeholder = { Text(stringResource(R.string.password)) },
                    modifier = Modifier.fillMaxWidth(1f)
                )
                if (loginMode == LoginMode.REGISTER) {
                    TextField(
                        value = repeatPassWord.value,
                        onValueChange = { value: String ->
                            repeatPassWord.value = value
                        },
                        placeholder = { Text(stringResource(R.string.repeat_password)) },
                        modifier = Modifier.fillMaxWidth(1f)
                    )
                }
            }
            Button(
                onClick = {
                    onSubmit(
                        emailAddress.value,
                        userName.value,
                        passWord.value,
                        repeatPassWord.value,
                        loginMode
                    )
                },
                modifier = Modifier.fillMaxWidth(1f)
            ) {
                if (loginMode == LoginMode.REGISTER) {
                    Text(stringResource(R.string.register))
                }
                if (loginMode == LoginMode.LOGIN) {
                    Text(stringResource(R.string.login))
                }
                if (loginMode == LoginMode.RECOVER) {
                    Text(stringResource(R.string.recover_password))
                }
            }
        }
    }
}


@Composable
@Preview
fun LoginViewPreview() {
    LoginView(
        loginStatus = LoginStatus.ERROR,
        loginMode = LoginMode.LOGIN,
        email = "",
        username = "",
        password = "",
        repeatPassword = "",
        onSubmit = {
            email, username, password, repeatPassword, mode ->
        }
    )
}