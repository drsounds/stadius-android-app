package se.stadius.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.*

@Composable
fun EpisodeRow(name: String?, description: String?, imageUrl: String?, published: Date?) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
       Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
           if (name != null) {
               Text(name, fontWeight = FontWeight.Bold)
           }
           if (description != null) {
               Text(description)
           }
       }
    }
}