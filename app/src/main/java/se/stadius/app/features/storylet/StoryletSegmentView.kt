package se.stadius.app.features.storylet

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.ConsumableCreativeSegment
import se.stadius.app.models.Segment
import se.stadius.app.models.StoryletSegment
@ExperimentalCoilApi
@ExperimentalAnimationApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun StoryletSegmentView(
    navController: NavController,
    segment: ConsumableCreativeSegment,
    isCurrent: Boolean,
    onSegmentFinished: () -> Unit
) {
    var index = remember { mutableStateOf(0) }
    Box(modifier=Modifier.fillMaxSize(1f)) {
        var i = 0
        for ( obj in segment.objects) {
            if (i == index.value && isCurrent) {
                if (obj.type == "youtube") {
                    YouTubeStoryletObjectView(
                        navController = navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                        onObjectFinished = {
                            if (index.value < segment.objects.count() - 1) {
                                index.value += 1
                            } else {
                                onSegmentFinished()
                            }

                        }
                    )
                } else if ( obj.type == "canvas") {
                    CanvasStoryletObjectView(
                        navController = navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                        onObjectFinished = {
                            if (index.value < segment.objects.count() - 1) {
                                index.value += 1
                            } else {
                                onSegmentFinished()
                            }

                        }
                    )
                } else if (obj.type == "html5") {
                    HTML5StoryletObjectView(
                        navController = navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                        onObjectFinished = {
                            if (index.value < segment.objects.count() - 1) {
                                index.value += 1
                            } else {
                                onSegmentFinished()
                            }

                        }
                    )
                } else if (obj.type == "you") {
                    YouStoryletObjectView(
                        navController = navController,
                        segmentObject = obj,
                        isCurrent = i == index.value && isCurrent,
                    )
                }
            }
            i += 1
        }
    }
}