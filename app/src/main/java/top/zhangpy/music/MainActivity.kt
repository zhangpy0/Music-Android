package top.zhangpy.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import top.zhangpy.music.data.preferences.PreferencesManager
import top.zhangpy.music.ui.navigation.MusicNavGraph
import top.zhangpy.music.ui.navigation.Screen
import top.zhangpy.music.ui.theme.MusicTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // todo 通知权限
        setContent {
            MusicTheme {
                val navController = rememberNavController()
                val isLoggedIn by preferencesManager.isLoggedInFlow.collectAsState(initial = false)
                
                val startDestination = if (isLoggedIn) {
                    Screen.Home.route
                } else {
                    Screen.Login.route
                }

                MusicNavGraph(
                    navController = navController,
                    startDestination = startDestination
                )
            }
        }
    }
}
