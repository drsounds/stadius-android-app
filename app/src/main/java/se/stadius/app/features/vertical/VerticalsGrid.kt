package se.stadius.app.features.vertical

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberImagePainter
import getForegroundColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import se.stadius.app.R
import se.stadius.app.models.Vertical
import se.stadius.app.service.StadiusServices
import se.stadius.app.ui.component.LabelText

/** Tiles per row in a show's or episode's grid of verticals. */
private const val COLUMNS = 3

/**
 * A show's or episode's verticals ([type] "show" or "episode", by [id]) as a grid of 9:16 tiles,
 * newest first; each opens the swipeable feed (VerticalFeedActivity) at its vertical. It loads them
 * itself from the default show service and shows nothing until there are some (services without
 * verticals have none).
 */
@Composable
fun VerticalsSection(type: String, id: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var verticals by remember(type, id) { mutableStateOf<List<Vertical>>(emptyList()) }
    LaunchedEffect(type, id) {
        verticals = withContext(Dispatchers.IO) {
            try {
                StadiusServices.show(context).getVerticals(type, id)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
    if (verticals.isEmpty()) return
    VerticalsGrid(
        verticals = verticals,
        modifier = modifier,
        onOpen = { vertical -> context.startActivity(VerticalFeedActivity.intent(context, vertical.slug, type, id)) }
    )
}

@Composable
fun VerticalsGrid(verticals: List<Vertical>, modifier: Modifier = Modifier, onOpen: (Vertical) -> Unit) {
    Column(modifier = modifier.padding(horizontal = 13.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabelText(
            text = stringResource(R.string.verticals),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        // Not a lazy grid: it sits in the page's own scrolling column.
        for (row in verticals.chunked(COLUMNS)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                for (vertical in row) {
                    VerticalTile(vertical, Modifier.weight(1f)) { onOpen(vertical) }
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun VerticalTile(vertical: Vertical, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(8.dp))
            .background(getForegroundColor().copy(alpha = 0.08f))
            .clickable(onClick = onClick)
    ) {
        if (vertical.imageUrl != null) {
            Image(
                painter = rememberImagePainter(vertical.imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // A scrim under the title.
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.7f)))
        )
        Icon(
            imageVector = if (vertical.isInteractive) Icons.Filled.Star else Icons.Filled.PlayArrow,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .size(22.dp)
                .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                .padding(3.dp)
        )
        Text(
            text = vertical.title,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
        )
    }
}
