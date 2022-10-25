package se.stadius.app.features.login

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import se.stadius.app.R
import se.stadius.app.ui.component.InfoBanner
import se.stadius.app.ui.component.InfoType
import se.stadius.app.ui.component.LabelText
import se.stadius.app.ui.component.PrimaryButton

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
    onSubmit : (String, String, String, String, LoginMode) -> Unit
) {
    val emailAddress = remember { mutableStateOf ("") }
    val userName = remember { mutableStateOf("alecca") }
    val passWord = remember { mutableStateOf("") }
    val repeatPassWord = remember { mutableStateOf ("") }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (loginStatus == LoginStatus.ERROR) {
            InfoBanner(
                type = InfoType.ERROR,
                text = stringResource(R.string.invalid_username_or_password),
                modifier=Modifier.fillMaxWidth(1f)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(id = R.drawable.logo),
            tint = contentColorFor(backgroundColor = MaterialTheme.colors.surface),
            contentDescription = "Logotype",
            modifier = Modifier.size(180.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (loginMode == LoginMode.REGISTER || loginMode == LoginMode.RECOVER) {
                TextField(
                    value = emailAddress.value,
                    onValueChange = { value: String ->
                        emailAddress.value = value
                    },
                    placeholder = { LabelText(text = stringResource(R.string.email)) },
                    modifier = Modifier.fillMaxWidth(0.8f)
                )

            }
            if (loginMode == LoginMode.REGISTER || loginMode == LoginMode.LOGIN) {
                TextField(
                    value = userName.value,
                    onValueChange = { value: String ->
                        userName.value = value
                    },
                    placeholder = { LabelText(text = stringResource(R.string.username)) },
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
                TextField(
                    value = passWord.value,
                    onValueChange = { value: String ->
                        passWord.value = value
                    },
                    placeholder = { LabelText(text = stringResource(R.string.password)) },
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
                if (loginMode == LoginMode.REGISTER) {
                    TextField(
                        value = repeatPassWord.value,
                        onValueChange = { value: String ->
                            repeatPassWord.value = value
                        },
                        placeholder = { LabelText(text = stringResource(R.string.repeat_password)) },
                        modifier = Modifier.fillMaxWidth(0.8f)
                    )
                }
            }
            PrimaryButton(
                onClick = {
                    onSubmit(
                        emailAddress.value,
                        userName.value,
                        passWord.value,
                        repeatPassWord.value,
                        loginMode
                    )
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                if (loginMode == LoginMode.REGISTER) {
                    LabelText(text = stringResource(R.string.register))
                }
                if (loginMode == LoginMode.LOGIN) {
                    LabelText(text = stringResource(R.string.login))
                }
                if (loginMode == LoginMode.RECOVER) {
                    LabelText(text = stringResource(R.string.recover_password))
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}