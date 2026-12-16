package se.stadius.app.features.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import coil.compose.rememberImagePainter
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import getForegroundColor
import getShimmerColor
import se.stadius.app.R
import se.stadius.app.features.search.SearchViewModel
import se.stadius.app.models.Category
import se.stadius.app.ui.component.LabelText

/**
 * The Categories tab (Space Play): every top category as a box in its own colour, two to a row,
 * like Spotify's "Browse all". A box opens the category's page (sub categories, its episodes and
 * shows). Searching is the search icon in the top bar.
 */
@Composable
fun CategoriesScreen(navController: NavController, model: SearchViewModel) {
    val context = LocalContext.current
    val categories by model.categories.observeAsState()
    LaunchedEffect(Unit) {
        model.loadCategories(context)
    }
    val loaded = categories
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(13.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            LabelText(
                text = stringResource(R.string.categories),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = getForegroundColor(),
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }
        when {
            loaded == null -> items(List(8) { it }) { CategoryBoxShimmer() }
            loaded.isEmpty() -> item(span = { GridItemSpan(2) }) {
                LabelText(text = stringResource(R.string.categories_empty), modifier = Modifier.padding(vertical = 20.dp))
            }
            else -> items(loaded, key = { it.id }) { category ->
                CategoryBox(category = category, onClick = { navController.navigate("category/${category.id}") })
            }
        }
        item(span = { GridItemSpan(2) }) { Spacer(modifier = Modifier.size(100.dp)) }
    }
}

/** A category as a box in its own colour, with its name and, when it has one, its image tilted in the corner. */
@Composable
fun CategoryBox(category: Category, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val background = category.color
    val textColor = if (background.luminance() > 0.6f) Color.Black else Color.White
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.6f)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .clickable(onClick = onClick)
    ) {
        // Only an image of its own (imageUrl falls back to a placeholder).
        val image = category._imageUrl?.takeIf { it.isNotBlank() }
        if (image != null) {
            Image(
                painter = rememberImagePainter(image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(64.dp)
                    .rotate(25f)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
        LabelText(
            text = category.name,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )
    }
}

/** Two-column grid of category boxes, for a category's sub categories inside a scrolling page. */
@Composable
fun CategoryBoxGrid(categories: List<Category>, onClick: (Category) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        for (row in categories.chunked(2)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (category in row) {
                    CategoryBox(category = category, onClick = { onClick(category) }, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CategoryBoxShimmer() {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.Window)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.6f)
            .shimmer(shimmer)
            .clip(RoundedCornerShape(8.dp))
            .background(getShimmerColor())
    )
}
