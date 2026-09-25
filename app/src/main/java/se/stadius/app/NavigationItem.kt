package se.stadius.app

sealed class NavigationItem(var route: String, var icon: Int, var title: String) {
    object Browse : NavigationItem("view/?uri={uri}", R.drawable.ic_home,  "Browse")
    object Search : NavigationItem("search", R.drawable.ic_search, "Search")
    object Library : NavigationItem("library", R.drawable.ic_library, "Library")
}