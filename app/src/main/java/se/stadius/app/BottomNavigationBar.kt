package se.stadius.app

import GenericDialog
import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import getAccentColor
import getForegroundColor
import se.stadius.app.ui.component.ButtonRow
import se.stadius.app.ui.component.LabelText

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOfNotNull(
        NavigationItem.Home,
        NavigationItem.Discover,
        NavigationItem.Create,
        // Space Play's tab is Categories (search is the top bar's icon there).
        if (BuildConfig.CONTENT_SERVICE_ID == "spacify") NavigationItem.Categories else NavigationItem.Search,
        NavigationItem.Library,
        // Space Play's live channels (features/live).
        NavigationItem.Channels.takeIf { BuildConfig.CONTENT_SERVICE_ID == "spacify" }
    )
    var backgroundColor by remember { mutableStateOf(Color.Transparent) }
    var showCreateMenu by remember { mutableStateOf(false) }
    AppState.backgroundColor.observe(LocalLifecycleOwner.current) {
            color -> backgroundColor = color
        Log.v("T", backgroundColor.value.toString())
    }
    BottomNavigation (
        backgroundColor = MaterialTheme.colorScheme.surface,
        //modifier = Modifier.background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
    ) {
        items.forEach { item ->
            // The create button always shows the accent color: it opens a
            // one-off flow rather than tracking a selected tab.
            val isCreate = item == NavigationItem.Create
            var color = getForegroundColor()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val selected = item.route == currentRoute
            if (selected || isCreate) {
                color = getAccentColor()
            }
            val icon = item.icon
            val title = when (item) {
                NavigationItem.Channels -> stringResource(id = R.string.channels)
                NavigationItem.Categories -> stringResource(id = R.string.categories)
                else -> item.title
            }
            BottomNavigationItem(
                icon = { Icon(painterResource(id = icon), tint = color, contentDescription = title) },
                label = { LabelText(text = title, color = color) },
                selectedContentColor = getAccentColor(),
                unselectedContentColor = getForegroundColor(),
                alwaysShowLabel = true,
                selected = selected,
                onClick = onClick@{
                    if (isCreate) {
                        showCreateMenu = true
                        return@onClick
                    }
                    navController.navigate(item.route) {
                        // Pop up to the start destination of the graph to
                        // avoid building up a large stack of destinations
                        // on the back stack as users select items
                        navController.graph.startDestinationRoute?.let { route ->
                            popUpTo(route) {
                                saveState = true
                            }
                        }
                        // Avoid multiple copies of the same destination when
                        // reselecting the same item
                        launchSingleTop = true
                        // Restore state when reselecting a previously selected item
                        restoreState = true
                    }
                }
            )
        }
    }

    if (showCreateMenu) {
        val isSpacePlay = BuildConfig.CONTENT_SERVICE_ID == "spacify"
        CreateMenuDialog(
            onCreatePlaylist = {
                showCreateMenu = false
                navController.navigate("create_playlist")
            },
            // Space Play's "+" offers a playlist or a video upload; Stadius's a playlist or a hub.
            onCreateHub = if (isSpacePlay) null else {
                {
                    showCreateMenu = false
                    navController.navigate("create_hub")
                }
            },
            onUploadVideo = if (!isSpacePlay) null else {
                {
                    showCreateMenu = false
                    navController.navigate("upload_video")
                }
            },
            onManageContent = if (!isSpacePlay) null else {
                {
                    showCreateMenu = false
                    navController.navigate("manage_content")
                }
            },
            onDismissRequest = { showCreateMenu = false }
        )
    }
}

/** The menu the bottom nav's center "+" opens: one entry per create flow, pushed on top of whatever screen is showing. */
@Composable
private fun CreateMenuDialog(
    onCreatePlaylist: () -> Unit,
    onCreateHub: (() -> Unit)?,
    onUploadVideo: (() -> Unit)?,
    onManageContent: (() -> Unit)?,
    onDismissRequest: () -> Unit
) {
    GenericDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(16.dp)) {
            LabelText(text = stringResource(id = R.string.create), fontWeight = FontWeight.Bold)
            ButtonRow(label = stringResource(id = R.string.create_playlist), onClick = onCreatePlaylist)
            onCreateHub?.let { ButtonRow(label = stringResource(id = R.string.create_hub), onClick = it) }
            onUploadVideo?.let { ButtonRow(label = stringResource(id = R.string.upload_video), onClick = it) }
            onManageContent?.let { ButtonRow(label = stringResource(id = R.string.manage_content), onClick = it) }
        }
    }
}