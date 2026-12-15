package se.stadius.app.features.manage_content

import GenericDialog
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import getAccentColor
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.ui.component.ButtonRow
import se.stadius.app.ui.component.LabelText
import se.stadius.app.utils.formatDateTime
import java.util.Calendar
import java.util.Date

/** The route of the editor of a Spacify entity, from its spacify:<type>:<id> URI. */
fun editContentRoute(uri: String): String {
    val parts = uri.split(':')
    val type = parts.getOrNull(1) ?: "video"
    val id = parts.getOrNull(2).orEmpty()
    return "edit_content/$type?id=$id"
}

/** The route that creates a [type] (show or season; a season of [showId]). */
fun newContentRoute(type: String, showId: String? = null): String =
    "edit_content/$type" + (showId?.let { "?show=$it" } ?: "")

/** The route of the screen managing one of the user's shows. */
fun manageShowRoute(showId: String): String = "manage_show/$showId"

const val MANAGE_CONTENT_ROUTE = "manage_content"

/** A small heading over a group of fields. */
@Composable
fun FieldLabel(text: String) {
    LabelText(text = text, fontWeight = FontWeight.Bold, color = getForegroundColor().copy(0.8f), fontSize = 13.sp)
}

/**
 * A date and time field, optional: shows [value] (or [emptyText]), picks a
 * new one with the system's date and time pickers, and "Clear" removes it.
 */
@Composable
fun DateTimeField(
    label: String,
    value: Date?,
    emptyText: String,
    onChange: (Date?) -> Unit,
    hint: String? = null,
    error: String? = null,
) {
    val context = LocalContext.current
    fun pick() {
        val calendar = Calendar.getInstance().apply { time = value ?: Date() }
        DatePickerDialog(context, { _, year, month, day ->
            TimePickerDialog(context, { _, hour, minute ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, day, hour, minute, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                onChange(picked.time)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), AndroidDateFormat.is24HourFormat(context)).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        FieldLabel(label)
        Row(verticalAlignment = Alignment.CenterVertically) {
            LabelText(
                text = value?.let { formatDateTime(it) } ?: emptyText,
                modifier = Modifier.weight(1f).clickable { pick() }.padding(vertical = 8.dp)
            )
            TextButton(onClick = { pick() }) { Text(stringResource(R.string.change)) }
            if (value != null) {
                TextButton(onClick = { onChange(null) }) { Text(stringResource(R.string.clear)) }
            }
        }
        if (error != null) {
            LabelText(text = error, color = getAccentColor(), maxLines = 3)
        } else if (hint != null) {
            LabelText(text = hint, color = getForegroundColor().copy(0.6f), fontSize = 12.sp, maxLines = 3)
        }
    }
}

/** One choice of a [ChoiceField]: its value (null: none) and label. */
data class Choice(val value: String?, val label: String)

/**
 * A field that picks one of [choices] in a dialog. [onCreate] adds a
 * "Create new…" entry (e.g. a new show on the fly).
 */
@Composable
fun ChoiceField(
    label: String,
    selected: String?,
    choices: List<Choice>,
    onPick: (String?) -> Unit,
    createLabel: String? = null,
    onCreate: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    var open by remember { mutableStateOf(false) }
    val current = choices.firstOrNull { it.value == selected }?.label ?: choices.firstOrNull { it.value == null }?.label ?: ""
    Column(modifier = Modifier.fillMaxWidth()) {
        FieldLabel(label)
        Row(
            modifier = Modifier.fillMaxWidth().clickable(enabled = enabled) { open = true }.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LabelText(
                text = current,
                modifier = Modifier.weight(1f),
                color = if (enabled) getForegroundColor() else getForegroundColor().copy(0.5f)
            )
            LabelText(text = "▾", color = getForegroundColor().copy(if (enabled) 1f else 0.5f))
        }
    }
    if (open) {
        GenericDialog(onDismissRequest = { open = false }) {
            Column(modifier = Modifier.padding(16.dp).heightIn(max = 480.dp).verticalScroll(rememberScrollState())) {
                LabelText(text = label, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                for (choice in choices) {
                    ButtonRow(label = (if (choice.value == selected) "✓ " else "") + choice.label, onClick = {
                        open = false
                        onPick(choice.value)
                    })
                }
                if (onCreate != null && createLabel != null) {
                    ButtonRow(label = createLabel, onClick = {
                        open = false
                        onCreate()
                    })
                }
            }
        }
    }
}

/** A row of [content] spaced like the editors' buttons. */
@Composable
fun ButtonBar(content: @Composable RowScope.() -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) { content() }
}
