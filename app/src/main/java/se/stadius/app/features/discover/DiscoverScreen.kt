package se.stadius.app.features.discover

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import getForegroundColor
import se.stadius.app.ui.component.LabelText

/**
 * The Discover tab: a stub for browsing other users' public/followed
 * playlists once that's built. For now it's a placeholder so the tab has
 * somewhere to land.
 */
@Composable
fun DiscoverScreen(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        LabelText(text = "Discover", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        LabelText(
            text = "Community playlists and recommendations are coming here soon.",
            color = getForegroundColor().copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
