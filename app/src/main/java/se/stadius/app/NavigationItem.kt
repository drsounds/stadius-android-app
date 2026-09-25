package se.stadius.app

sealed class NavigationItem(var route: String, var icon: Int, var title: String) {
    object Browse : NavigationItem("view/?uri={uri}", R.drawable.ic_home,  "Browse")
    object Home : NavigationItem("home", R.drawable.ic_home, "Home")
    object Discover : NavigationItem("discover", R.drawable.ic_discover, "Discover")
    /** Not a tab with its own selected state: opens the create-playlist flow directly. */
    object CreatePlaylist : NavigationItem("create_playlist", R.drawable.add_circle, "Create")
    object Search : NavigationItem("search", R.drawable.ic_search, "Search")
    object Library : NavigationItem("library", R.drawable.ic_library, "Library")
}