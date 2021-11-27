package se.stadius.app.features.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.VerticalPager
import com.google.accompanist.pager.rememberPagerState
import se.stadius.app.models.Discover
import se.stadius.app.models.Episode

@ExperimentalPagerApi
@Composable
fun DiscoverView(
    navController: NavController,
    discover : Discover,
    onPlayEpisode : (Episode) -> Unit
) {
    val pagerState = rememberPagerState()
    VerticalPager(
        discover.episodes.count(),
        state=pagerState
    ) {
        index ->
        val obj = discover.episodes[index]
        onPlayEpisode(obj)
        Row(
            modifier=Modifier.paint(painter=rememberImagePainter(obj.imageUrl!!))
        ){
            Column(verticalArrangement = Arrangement.Bottom) {
                Row {
                    Text(obj.name!!)
                    Text(obj.published.toString(), color= Color(1f, 1f, 1f, 0.5f))
                }
                Text(obj.season!!.show.name!!)
            }
            Column {

            }
        }

    }
}