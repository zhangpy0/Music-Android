package top.zhangpy.music.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.ui.auth.LoginScreen
import top.zhangpy.music.ui.auth.RegisterScreen
import top.zhangpy.music.ui.components.BottomNavBar
import top.zhangpy.music.ui.components.MiniPlayerBar
import top.zhangpy.music.ui.home.HomeScreen
import top.zhangpy.music.ui.player.PlayerScreen
import top.zhangpy.music.ui.player.PlayerViewModel
import top.zhangpy.music.ui.playlist.MyPlaylistsScreen
import top.zhangpy.music.ui.playlist.PlaylistDetailScreen
import top.zhangpy.music.ui.profile.ProfileScreen
import top.zhangpy.music.ui.search.SearchScreen
import top.zhangpy.music.ui.recommendation.RecommendationFloatingWindow
import top.zhangpy.music.ui.recommendation.RecommendationViewModel
import top.zhangpy.music.ui.auth.SplashScreen
import top.zhangpy.music.ui.admin.AdminScreen

@Composable
fun MusicNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route,
    playerViewModel: PlayerViewModel = hiltViewModel(),
    isLoggedIn: Boolean = false
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Global logout listener
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            // Check if we are already in Login or Splash or Register to avoid loop/unnecessary nav
            // But if we are in Home and token expires, we must go to Login
            val current = navController.currentDestination?.route
            if (current != Screen.Login.route && current != Screen.Register.route && current != Screen.Splash.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }
    
    // Screens that should show bottom navigation
    val showBottomNav = currentRoute in listOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.MyPlaylists.route,
        Screen.Profile.route
    )
    
    // Screens that should show mini player
    val showMiniPlayer = showBottomNav && currentRoute != Screen.Player.route
    
    val currentMusic by playerViewModel.currentMusic.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val playQueue by playerViewModel.playQueue.collectAsState()
    val playMode by playerViewModel.playMode.collectAsState()
    
    var showQueueDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    val addToQueue: (Music) -> Unit = { music ->
        if (playerViewModel.addToQueue(music)) {
            Toast.makeText(context, "已添加到播放队列", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "歌曲已在播放队列中", Toast.LENGTH_SHORT).show()
        }
    }
    
    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Calculate extra bottom padding for mini player
            val miniPlayerHeight: Dp = if (showMiniPlayer && currentMusic != null) 64.dp else 0.dp
            
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(bottom = miniPlayerHeight)
            ) {
                // Splash Screen
                composable(Screen.Splash.route) {
                    SplashScreen(
                        onNavigateToHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Auth screens
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        }
                    )
                }
                
                composable(Screen.Register.route) {
                    RegisterScreen(
                        onRegisterSuccess = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Register.route) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = { navController.popBackStack() }
                    )
                }
                
                // Main screens
                composable(Screen.Home.route) {
                    HomeScreen(
                        onMusicClick = { music ->
                            playerViewModel.insertAndPlay(music)
                            navController.navigate(Screen.Player.route)
                        },
                        onAddToQueue = addToQueue
                    )
                }
                
                composable(Screen.Search.route) {
                    SearchScreen(
                        onMusicClick = { music ->
                            playerViewModel.insertAndPlay(music)
                            navController.navigate(Screen.Player.route)
                        },
                        onAddToQueue = addToQueue
                    )
                }
                
                composable(Screen.MyPlaylists.route) {
                    MyPlaylistsScreen(
                        onPlaylistClick = { pid ->
                            navController.navigate(Screen.PlaylistDetail.createRoute(pid))
                        }
                    )
                }
                
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onLogout = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToAdmin = {
                            navController.navigate(Screen.Admin.route)
                        }
                    )
                }
                
                // Detail screens
                composable(
                    route = Screen.PlaylistDetail.route,
                    arguments = listOf(navArgument("pid") { type = NavType.IntType })
                ) { backStackEntry ->
                    val pid = backStackEntry.arguments?.getInt("pid") ?: return@composable
                    PlaylistDetailScreen(
                        pid = pid,
                        onMusicClick = { music ->
                            playerViewModel.insertAndPlay(music)
                            navController.navigate(Screen.Player.route)
                        },
                        onPlayAll = { songs ->
                            playerViewModel.replacePlaylist(songs)
                            navController.navigate(Screen.Player.route)
                        },
                        onAddToQueue = addToQueue,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                
                composable(Screen.Player.route) {
                    PlayerScreen(
                        viewModel = playerViewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }
                
                composable(Screen.Admin.route) {
                    AdminScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
            
            // Mini player overlay
            if (showMiniPlayer && currentMusic != null) {
                MiniPlayerBar(
                    music = currentMusic!!,
                    isPlaying = isPlaying,
                    onPlayPauseClick = { playerViewModel.togglePlayPause() },
                    onPlayQueueClick = { showQueueDialog = true },
                    onClick = { navController.navigate(Screen.Player.route) },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                )
            }
            
            // Play Queue Dialog
            if (showQueueDialog) {
                top.zhangpy.music.ui.components.PlayQueueDialog(
                    queue = playQueue,
                    currentPlayingMid = currentMusic?.mid,
                    playMode = playMode,
                    onDismiss = { showQueueDialog = false },
                    onPlayModeChange = { playerViewModel.togglePlayMode() },
                    onItemClick = { item -> playerViewModel.skipToItem(item.mid) },
                    onItemRemove = { item -> playerViewModel.removeSongFromQueue(item) },
                    onReorder = { from, to -> playerViewModel.reorderQueue(from, to) }
                )
            }
            
            // Recommendation Floating Window
            val recommendationViewModel: RecommendationViewModel = hiltViewModel()
            val isHeartbeatMode by playerViewModel.isHeartbeatMode.collectAsState()
            val currentRecommendation by recommendationViewModel.recommendation.collectAsState()
            val currentMusic by playerViewModel.currentMusic.collectAsState()
            
            // Sync current playing song mid to RecommendationViewModel —
            // ensures recommendation request includes the song being listened to
            LaunchedEffect(currentMusic) {
                recommendationViewModel.setCurrentPlayingMid(currentMusic?.mid)
            }
            
            // Bridge: when RecommendationVM gets new recommendation during heartbeat mode,
            // write it to PlayerVM's pre-fetch buffer for auto-play on song end
            LaunchedEffect(currentRecommendation, isHeartbeatMode) {
                if (isHeartbeatMode && currentRecommendation != null) {
                    playerViewModel.setNextHeartbeatSong(currentRecommendation!!.song)
                }
            }
            
            RecommendationFloatingWindow(
                isHeartbeatMode = isHeartbeatMode,
                onSongClick = { music ->
                    playerViewModel.insertAndPlay(music)
                },
                onHeartbeatStart = { music ->
                    // Start heartbeat: play current recommendation immediately
                    playerViewModel.startHeartbeatWithSong(music)
                },
                onHeartbeatStop = {
                    playerViewModel.disableHeartbeatMode()
                },
                viewModel = recommendationViewModel
            )
        }
    }
}
