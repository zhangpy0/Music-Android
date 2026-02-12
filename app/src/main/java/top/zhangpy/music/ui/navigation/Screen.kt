package top.zhangpy.music.ui.navigation

/**
 * Navigation destinations for the app
 */
sealed class Screen(val route: String) {
    // Auth
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Splash : Screen("splash")
    
    // Main
    data object Home : Screen("home")
    data object Search : Screen("search")
    data object MyPlaylists : Screen("my_playlists")
    data object Profile : Screen("profile")
    
    // Detail
    data object PlaylistDetail : Screen("playlist/{pid}") {
        fun createRoute(pid: Int) = "playlist/$pid"
    }
    
    data object Player : Screen("player")
    
    // Admin (optional)
    data object AdminUpload : Screen("admin/upload")
}
