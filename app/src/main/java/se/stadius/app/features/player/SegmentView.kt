package se.stadius.app.features.player

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import coil.annotation.ExperimentalCoilApi
import se.stadius.app.features.storylet.CanvasStoryletObjectView
import se.stadius.app.features.storylet.HTML5StoryletObjectView
import se.stadius.app.features.storylet.YouStoryletObjectView
import se.stadius.app.models.Segment
import se.stadius.app.models.SegmentObject

@ExperimentalCoilApi
@ExperimentalAnimationApi
@SuppressLint("UnrememberedMutableState")
@Composable
fun SegmentView(
    modifier: Modifier = Modifier,
    navController: NavController,
    segment: Segment,
    theme: String = "dark",
    colorHex: String = "#ffffff",
    isCurrent: Boolean,
    onSegmentFinished: () -> Unit
) {
    val segmentObject = SegmentObject()
    segmentObject.apply {
        name = segment.name
        description = segment.description
        canvasObject = segment.canvasObject
        imageUrl = segment.imageUrl
        colorScheme = null
        this.theme = theme
        type = segment.segmentType
        this.colorHex = colorHex
        url = ""
    }
    Box(
        modifier = modifier
    ) {
        when {
            segment.segmentType == "canvas" -> {
                CanvasStoryletObjectView(
                    navController = navController,
                    storyletObject = segmentObject,
                    isCurrent = true,
                    onObjectFinished = {
                        onSegmentFinished()
                    }
                )
            }
            segment.segmentType == "html5" -> {
                HTML5StoryletObjectView(
                    navController,
                    storyletObject = segmentObject,
                    isCurrent = true,
                    onObjectFinished = {
                        onSegmentFinished()
                    }
                )
            }
            segment.segmentType == "you" -> {
                YouStoryletObjectView(
                    navController,
                    segmentObject = segmentObject,
                    isCurrent = true
                )
            }
        }
    }
}