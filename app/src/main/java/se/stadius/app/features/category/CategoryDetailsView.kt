package se.stadius.app.features.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import getAccentColor
import getForegroundColor
import se.stadius.app.R
import se.stadius.app.features.categories.CategoryBoxGrid
import se.stadius.app.models.Category
import se.stadius.app.models.Node
import se.stadius.app.ui.component.GenericRow
import se.stadius.app.ui.component.GenericView
import se.stadius.app.ui.component.LabelText

/**
 * A category's page: its name over its colour, its sub categories as coloured boxes (two to a row,
 * like the Categories tab), then tabs for the episodes and the shows filed under it.
 */
@Composable
fun CategoryDetailsView(
    navController: NavController,
    category: Category,
    onShareClicked: () -> Unit,
    onFavoriteClicked: () -> Unit,
    onFollowClicked: () -> Unit
) {
    // Episodes first, unless the category only has shows.
    var selectedTab by rememberSaveable(category.id) {
        mutableStateOf(if (category.episodes.isEmpty() && category.shows.isNotEmpty()) 1 else 0)
    }
    GenericView(
        color = category.color,
        imageUrl = null,
        headerImageUrl = null,
        colorScheme = null,
        imageBackgroundTint = false,
        onBackClicked = {
            navController.popBackStack()
        },
        onShareClicked = {
            onShareClicked()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(category.color, Color.Transparent)))
                .padding(horizontal = 13.dp, vertical = 20.dp)
        ) {
            LabelText(
                text = category.name,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = getForegroundColor(),
                maxLines = 3
            )
            if (category.description.isNotBlank()) {
                LabelText(
                    text = category.description,
                    maxLines = 6,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        if (category.categories.isNotEmpty()) {
            LabelText(
                text = stringResource(R.string.sub_categories),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 13.dp, end = 13.dp, top = 10.dp, bottom = 10.dp)
            )
            CategoryBoxGrid(
                categories = category.categories,
                onClick = { sub -> navController.navigate("category/${sub.id}") },
                modifier = Modifier.padding(horizontal = 13.dp)
            )
        }

        val tabs = listOf(stringResource(R.string.episodes), stringResource(R.string.shows))
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = getForegroundColor(),
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = getAccentColor()
                )
            },
            modifier = Modifier.padding(top = 20.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) getAccentColor() else getForegroundColor()
                        )
                    }
                )
            }
        }

        val nodes: List<Node> = if (selectedTab == 0) category.episodes else category.shows
        if (nodes.isEmpty()) {
            LabelText(
                text = stringResource(if (selectedTab == 0) R.string.category_empty_episodes else R.string.category_empty_shows),
                maxLines = 3,
                modifier = Modifier.padding(20.dp)
            )
        } else {
            Column(modifier = Modifier.padding(vertical = 10.dp)) {
                for (node in nodes) {
                    GenericRow(
                        navController = navController,
                        node = node,
                        isExpanded = true,
                        isEpisode = selectedTab == 0,
                        isVideo = node.isVideo,
                        onClick = { false }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(100.dp))
    }
}
