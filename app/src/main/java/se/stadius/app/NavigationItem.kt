package se.stadius.app

sealed class NavigationItem(var route: String, var icon: Int, var title: String) {
    object Browse : NavigationItem("view/?uri={uri}", R.drawable.ic_home,  "Browse")
    object Home : NavigationItem("home", R.drawable.ic_home, "Home")
    object Discover : NavigationItem("discover", R.drawable.ic_discover, "Discover")
    /**
     * Not a tab with its own selected state: opens a menu of create flows
     * (playlist, hub...) rather than navigating to [route] itself, which
     * names no real destination.
     */
    object Create : NavigationItem("create", R.drawable.add_circle, "Create")
    object Search : NavigationItem("search", R.drawable.ic_search, "Search")
    /**
     * Space Play only: the tab that was Search, now the content categories as coloured boxes;
     * search itself opens from the icon at the top left of the app bar.
     */
    object Categories : NavigationItem("categories", R.drawable.ic_categories, "Categories")
    object Library : NavigationItem("library", R.drawable.ic_library, "Library")
    /** Space Play only: Spacify's virtual live channels (features/live). */
    object Channels : NavigationItem("channels", R.drawable.ic_live, "Channels")
}