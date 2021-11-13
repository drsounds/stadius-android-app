package se.stadius.app.ui.views

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import se.stadius.app.features.storylet.YouTubeStoryletObjectView
import se.stadius.app.models.StoryletSegment
import se.stadius.app.ui.component.HTML5StoryletObjectView
import se.stadius.app.ui.component.canvas.CanvasStoryletObjectView

@ExperimentalAnimationApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun StoryletSegmentView(
    navController: NavController,
    storyletSegment: StoryletSegment,
    isCurrent: Boolean,
    onSegmentFinished: () -> Unit
) {
    var index = remember { mutableStateOf(0) }
    Box(modifier=Modifier.fillMaxSize(1f)) {
        var i = 0
        for ( obj in storyletSegment.objects) {
            if (i == index.value && isCurrent) {
                if (obj.type == "youtube") {
                    YouTubeStoryletObjectView(
                        navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                        onObjectFinished = {
                            if (index.value < storyletSegment.objects.count() - 1) {
                                index.value += 1
                            } else {
                                onSegmentFinished()
                            }

                        }
                    )
                } else if ( obj.type == "canvas") {
                    CanvasStoryletObjectView(
                        navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                        onObjectFinished = {
                            if (index.value < storyletSegment.objects.count() - 1) {
                                index.value += 1
                            } else {
                                onSegmentFinished()
                            }

                        }
                    )
                } else if (obj.type == "html5") {
                    HTML5StoryletObjectView(
                        navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                        onObjectFinished = {
                            if (index.value < storyletSegment.objects.count() - 1) {
                                index.value += 1
                            } else {
                                onSegmentFinished()
                            }

                        }
                    )
                } else if (obj.type == "you") {
                    YouStoryletObjectView(
                        navController,
                        storyletObject = obj,
                        isCurrent = i == index.value && isCurrent,
                    )
                }
            }
            i += 1
        }
    }
}