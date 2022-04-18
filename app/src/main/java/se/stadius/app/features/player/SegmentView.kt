package se.stadius.app.features.storylet

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.models.Segment
import se.stadius.app.models.StoryletObject
import se.stadius.app.models.StoryletSegment
@ExperimentalCoilApi
@ExperimentalAnimationApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun SegmentView(
    modifier: Modifier = Modifier,
    navController: NavController,
    segment: Segment,
    theme: String = "dark",
    color: String = "#ffffff",
    isCurrent: Boolean,
    onSegmentFinished: () -> Unit
) {
    val storyletObject = StoryletObject()
    storyletObject.name=segment.name
    storyletObject.description = segment.description
    storyletObject.canvasObject = segment.canvasObject
    storyletObject.imageUrl = segment.imageUrl
    storyletObject.theme = theme
    storyletObject.type = segment.segmentType
    storyletObject.colorHex = color
    storyletObject.url = ""
    Box(
        modifier = modifier
    ) {
        when {
            segment.segmentType!! == "canvas" -> {
                CanvasStoryletObjectView(
                    navController = navController,
                    storyletObject = storyletObject,
                    isCurrent = true,
                    onObjectFinished = {
                        onSegmentFinished()
                    }
                )
            }
            segment.segmentType!! == "html5" -> {
                HTML5StoryletObjectView(
                    navController,
                    storyletObject = storyletObject,
                    isCurrent = true,
                    onObjectFinished = {
                        onSegmentFinished()
                    }
                )
            }
            segment.segmentType == "you" -> {
                YouStoryletObjectView(
                    navController,
                    storyletObject = storyletObject,
                    isCurrent = true
                )
            }
        }
    }
}