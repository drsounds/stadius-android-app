package se.stadius.app

import android.util.Log
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import getAccentColor
import getForegroundColor
import se.stadius.app.ui.component.LabelText

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        NavigationItem.Home,
        NavigationItem.Discover,
        NavigationItem.CreatePlaylist,
        NavigationItem.Search,
        NavigationItem.Library
    )
    var backgroundColor by remember { mutableStateOf(Color.Transparent) }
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
            val isCreate = item == NavigationItem.CreatePlaylist
            var color = getForegroundColor()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            val selected = item.route == currentRoute
            if (selected || isCreate) {
                color = getAccentColor()
            }
            BottomNavigationItem(
                icon = { Icon(painterResource(id = item.icon), tint = color, contentDescription = item.title) },
                label = { LabelText(text = item.title, color = color) },
                selectedContentColor = getAccentColor(),
                unselectedContentColor = getForegroundColor(),
                alwaysShowLabel = true,
                selected = selected,
                onClick = onClick@{
                    if (isCreate) {
                        // A one-off action, not a tab to land back on when
                        // reselecting another item, so it's pushed on top
                        // of the current destination rather than joining
                        // the popUpTo/saveState dance below.
                        navController.navigate(item.route)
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
}