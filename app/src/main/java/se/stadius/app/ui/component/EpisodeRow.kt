package se.stadius.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

@Composable
fun EpisodeRow(navController: NavController, id: String?, name: String?, description: String?, imageUrl: String?, published: Date?, url : String?, showUrl: String?) {
    Column(
        modifier=Modifier.clickable {
            navController.navigate(
                "show/" +
                        Base64.getEncoder().encodeToString(showUrl!!.toByteArray()) +
                        "/episode/" + Base64.getEncoder().encodeToString(id!!.toByteArray())
            )
        }
    ){
        Divider(color = Color(1f, 1f, 1f, 0.2f), thickness = 1.dp)
        Row(
            modifier = Modifier.padding(13.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                if (name != null) {
                    Text(name, fontWeight = FontWeight.Bold)
                }
                if (published != null) {
                    DateDisplay(published)
                }
                if (description != null) {

                    Text(description, color= Color.LightGray)
                }
            }
        }
    }
}