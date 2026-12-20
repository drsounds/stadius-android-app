package se.stadius.app

sealed class NavigationItem(var route: String, var icon: Int, var title: String) {
    object Browse : NavigationItem("view/?uri={uri}", R.drawable.ic_home,  "Browse")
    object Home : NavigationItem("home", R.drawable.ic_home, "Home")
    /**
     * Not a tab with its own selected state: opens a menu of create flows
     * (playlist, hub...) rather than navigating to [route] itself, which
     * names no real destination.
     */
    object Create : NavigationItem("create", R.drawable.add_circle, "Create")
    /** The search view; while its field is empty it shows the content categories. */
    object Search : NavigationItem("search", R.drawable.ic_search, "Search")
    object Library : NavigationItem("library", R.drawable.ic_library, "Library")
    /** Space Play only: Spacify's virtual live channels (features/live). */
    object Channels : NavigationItem("channels", R.drawable.ic_live, "Channels")
}