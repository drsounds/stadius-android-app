package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import getForegroundColor

/** One fact about a programme: an upper-case label over its value. */
data class DetailItem(
    val label: String,
    val value: String,
    val valueColor: Color? = null,
    val onClick: (() -> Unit)? = null
)

/**
 * A programme's facts (production year, published, available until, …) in two
 * columns. Pass only the facts that have a value: nothing is shown for a
 * missing one.
 */
@Composable
fun DetailsGrid(items: List<DetailItem>, modifier: Modifier = Modifier) {
    if (items.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        for (row in items.chunked(2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (item in row) {
                    DetailCell(item, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DetailCell(item: DetailItem, modifier: Modifier) {
    Column(
        modifier = if (item.onClick != null) modifier.clickable(onClick = item.onClick) else modifier
    ) {
        Text(
            text = item.label.uppercase(),
            color = getForegroundColor(),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Text(
            text = item.value,
            color = item.valueColor ?: getForegroundColor().copy(alpha = 0.8f),
            fontSize = 16.sp,
            lineHeight = 22.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
