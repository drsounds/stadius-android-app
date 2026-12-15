@file:OptIn(androidx.tv.material3.ExperimentalTvMaterial3Api::class)

package se.stadius.app.tv

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.StandardCardContainer
import androidx.tv.material3.Text
import androidx.tv.material3.darkColorScheme
import coil.compose.rememberImagePainter

/** Space Play's accent (the logo's cyan). */
val TvAccent = Color(0xFF00C8EB)

/**
 * The TV app's theme: always dark (TV guidelines: dark backgrounds read best from the couch and
 * don't glare in a dark room), with the logo's cyan for focus.
 */
@Composable
fun SpacePlayTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = TvAccent,
            onPrimary = Color.Black,
            border = TvAccent,
            surface = Color(0xFF141414),
            background = Color.Black,
        ),
        content = content,
    )
}

/**
 * Horizontal padding of the screens: TV overscan guidelines keep content 48 dp from the left and
 * right edges (and 27 dp from the top and bottom).
 */
val TvSafeHorizontal: Dp = 48.dp
val TvSafeVertical: Dp = 27.dp

/** A row of cards with a heading, like the home screen rows of the TV launcher. */
@Composable
fun <T> TvRow(
    title: String,
    items: List<T>,
    key: (T) -> String,
    modifier: Modifier = Modifier,
    card: @Composable (T) -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = TvSafeHorizontal, bottom = 12.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = TvSafeHorizontal, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(items, key = key) { card(it) }
        }
    }
}

/**
 * A 16:9 card with its title under it. Focus scales it up and draws the accent border around it
 * (Compose for TV's card focus states), so it's clear from across the room what OK will open.
 */
@Composable
fun TvTileCard(
    title: String,
    subtitle: String?,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 260.dp,
    progress: Float? = null,
    badge: String? = null,
) {
    StandardCardContainer(
        modifier = modifier.width(width),
        imageCard = { interactionSource ->
            Card(
                onClick = onClick,
                interactionSource = interactionSource,
                shape = CardDefaults.shape(RoundedCornerShape(10.dp)),
                scale = CardDefaults.scale(focusedScale = 1.08f),
                border = CardDefaults.border(
                    focusedBorder = Border(BorderStroke(3.dp, TvAccent), shape = RoundedCornerShape(10.dp)),
                ),
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            ) {
                TvArtwork(imageUrl, title, progress = progress, badge = badge)
            }
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        },
        subtitle = {
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    )
}

/** A cover (or its title on a dark gradient when there is none), with an optional progress bar and badge. */
@Composable
fun TvArtwork(imageUrl: String?, title: String, progress: Float? = null, badge: String? = null) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF1E2A33), Color(0xFF0B0F12))))
    ) {
        if (!imageUrl.isNullOrBlank()) {
            Image(
                painter = rememberImagePainter(imageUrl),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
            )
        }
        if (badge != null) {
            Text(
                text = badge.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color(0xFFE0182D), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
        if (progress != null) {
            TvProgressBar(progress, Modifier.align(Alignment.BottomStart).fillMaxWidth())
        }
    }
}

@Composable
fun TvProgressBar(progress: Float, modifier: Modifier = Modifier) {
    Box(modifier.height(4.dp).background(Color.White.copy(alpha = 0.25f))) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(4.dp).background(TvAccent))
    }
}

/** A centred line of text where a screen's content would be (loading, empty, failed). */
@Composable
fun TvMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(horizontal = TvSafeHorizontal, vertical = 48.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
