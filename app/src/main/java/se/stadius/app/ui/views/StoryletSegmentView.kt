package se.stadius.app.ui.views

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import se.stadius.app.models.StoryletSegment
import se.stadius.app.ui.component.YouTubeStoryletObjectView

@SuppressLint("UnrememberedMutableState")
@Composable
fun StoryletSegmentView(
    navController: NavController,
    storyletSegment: StoryletSegment,
    isCurrent: Boolean
) {
    val index by mutableStateOf<Int>(0)
    Box(modifier=Modifier.fillMaxSize(1f)) {
        var i = 0
        for ( obj in storyletSegment.objects) {
            if (i == index && isCurrent) {
                if (obj.type == "youtube") {
                    YouTubeStoryletObjectView(
                        navController,
                        storyletObject = obj,
                        isCurrent = i == index && isCurrent
                    )
                }
            }
            i += 1
        }
    }
}