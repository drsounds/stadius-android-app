package se.stadius.app.features.book

import android.annotation.SuppressLint
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.annotation.ExperimentalCoilApi
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.models.Book
import se.stadius.app.models.Season
import se.stadius.app.ui.component.*
import se.stadius.app.utils.navigateStadiusUri
import kotlin.time.ExperimentalTime

@ExperimentalTime
@ExperimentalCoilApi
@SuppressLint("UnrememberedMutableState")
@ExperimentalAnimationApi
@Composable
fun BookDetailsView(
    navController : NavController,
    book : Book,
    position: Long = 0,
    color: Color,
    season: Season? = null,
    selectedSeasonId : String,
    onSeasonIdSelected: (String) -> Unit,
    onShareClicked: () -> Unit,
    isFavorite: Boolean = false,
    onPlayButtonClicked: (Book, Long) -> Unit,
    onVibrantColorPaletteGenerated : (Palette?) -> Unit,
    onRefreshClicked: () -> Unit,
    onFavoriteBookClick: () -> Unit
) {
    val context = LocalContext.current
    GenericView(
        color = color,
        height = 48f,
        imageUrl = book.imageUrl,
        headerImageUrl = book.headerImageUrl,
        colorScheme = null,
        onShareClicked = {
            onShareClicked()
        },
        onImageVibrantColorPaletteGenerated = {
            colors ->
            onVibrantColorPaletteGenerated(colors)
        },
        onBackClicked = {
            navController.popBackStack()
        },
        isDarkTheme = isSystemInDarkTheme()
    ) {
        Row(
            modifier=Modifier.height(80.dp)
        ) {
            IconButton(
                onClick = {
                    onRefreshClicked()
                },
                modifier=Modifier.padding(13.dp)
            ) {

                if (isFavorite) {
                    Icon(
                        painter= painterResource(R.drawable.ic_refresh),
                        "refresh",
                        modifier = Modifier.size(128.dp)
                    )
                }
            }
            /*IconButton(
                onClick = {
                    onSaveBookClick()
                },
                modifier=Modifier.padding(13.dp)
            ) {

                if (isSaved) {
                    Icon(
                        painter= painterResource(R.drawable.ic_heart_fill),
                        "heart_fill",
                        modifier = Modifier.size(128.dp)
                    )
                } else {
                    Icon(
                        painter= painterResource(R.drawable.ic_heart),
                        "heart_fill",
                        modifier = Modifier.size(128.dp)
                    )
                }
            }*/
        }
        Column(
            modifier = Modifier.padding(0.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AnimatedComponent(0) {
                Row {
                    if (book.imageUrl != null) {
                        WebImage(
                            url = book.imageUrl!!,
                            modifier= Modifier
                                .fillMaxHeight(0.3f)
                                .aspectRatio(9f / 16f)
                        )
                        Column(
                            verticalArrangement = Arrangement.Top
                        ) {
                            LabelText(
                                text =book.name
                            )
                            AnimatedComponent(0) {
                                PrimaryButton(
                                    label = stringResource(R.string.play),
                                    onClick = {
                                        onPlayButtonClicked(book, 0)
                                    },

                                    modifier = Modifier.fillMaxWidth(1f)
                                )
                            }
                        }
                    }
                }
            }


            for (creator in book.creators) {
                AnimatedComponent(0) {
                    LabelText(
                        text = creator.name,
                        modifier = Modifier
                            .padding(13.dp)
                            .clickable {
                                navigateStadiusUri(
                                    navController,
                                    creator.uri!!,
                                    context
                                )
                            },
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            if (book.description != null) {
                AnimatedComponent(0) {
                    HtmlText(html = book.description!!,
                        color = Color(1f, 1f, 1f, 0.8f),
                        modifier = Modifier.padding(13.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(13.dp)
            ) {
                AnimatedComponent(0) {
                    FavoriteButton(
                        isFavorite = isFavorite,
                        onClick = onFavoriteBookClick
                    )
                }
            }
            AnimatedComponent(0) {
                Row(modifier = Modifier.padding(13.dp)) {
                    Column {
                        LabelText(
                            text = stringResource(R.string.published),
                            modifier = Modifier.padding(0.dp),
                            color = Color(1f, 1f, 1f, 0.4f)
                        )
                        DateDisplay(date = book.published)
                    }
                }
            }
            val segments = book.segments
            if (segments != null && segments.count() > 0) {
                Divider()
                LabelText(text = "Segments", modifier=Modifier.padding(13.dp))
                for(segment in segments) {
                    var foreColor = getForegroundColor()
                    if (position >= segment.position && position <= segment.position + segment.duration) {
                        foreColor = Color.Green


                    }
                    var currentPosition = position - segment.position
                    SegmentRow(
                        navController = navController,
                        name = segment.name,
                        imageUrl = segment.imageUrl,
                        color = foreColor,
                        description = segment.description,
                        position = segment.position,
                        currentPosition = currentPosition,
                        duration = segment.duration,
                        id = segment.id,
                        onClick = {
                                position ->

                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}