package se.stadius.app.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import getForegroundColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextInput(
    modifier: Modifier = Modifier,
    value: String,
    placeholder: @Composable () -> Unit = {},
    onValueChange: (String) -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    /*Row(
        modifier = modifier
            .border(BorderStroke(1.dp, getForegroundColor()Variant))
            .clip(RoundedCornerShape(28.dp))
            .border(BorderStroke(1.dp, getForegroundColor()Variant))
            .background(MaterialTheme.colorScheme.surface)
            .padding(13.dp)
    ) {*/
        TextField(
            value = value,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedTextColor = getForegroundColor(),
                unfocusedTextColor = getForegroundColor()
            ),
            onValueChange = onValueChange,
            placeholder = placeholder,
            visualTransformation = visualTransformation,
            /*modifier = Modifier
                .weight(1f)
                .background(Color.Transparent)*/
        )
//    }
}