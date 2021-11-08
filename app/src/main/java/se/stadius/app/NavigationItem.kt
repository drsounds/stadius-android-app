package se.stadius.app

sealed class NavigationItem(var route: String, var icon: Int, var title: String) {
    object Browse : NavigationItem("browse", R.drawable.ic_launcher_foreground, "Browse")
    object Show : NavigationItem("show/{url}", R.drawable.ic_launcher_foreground, "Show")
}