package se.stadius.app.ui.component

import androidx.compose.material.Text
import androidx.compose.runtime.Composable

@Composable
fun GenericHeader(name: String?) {
    if (name != null) {
        Text(name)
    }
}
