package top.zhangpy.music.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.launch
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.ui.components.AddToPlaylistDialog
import top.zhangpy.music.ui.components.EmptyView
import top.zhangpy.music.ui.components.ErrorView
import top.zhangpy.music.ui.components.LoadingView
import top.zhangpy.music.ui.components.MusicCard
import top.zhangpy.music.ui.components.SongOptionsDialog
import top.zhangpy.music.ui.playlist.PlaylistViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onMusicClick: (Music) -> Unit,
    onAddToQueue: (Music) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    playlistViewModel: PlaylistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val playlistUiState by playlistViewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    
    // Dialog states
    var selectedMusic by remember { mutableStateOf<Music?>(null) }
    var showSongOptionsDialog by remember { mutableStateOf(false) }
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    
    // Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Load more when reaching end
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    
    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && uiState.hasMore && !uiState.isLoading) {
            viewModel.loadMore()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("发现音乐") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.loadMusicList(refresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.musicList.isEmpty() -> {
                    LoadingView()
                }
                uiState.error != null && uiState.musicList.isEmpty() -> {
                    ErrorView(
                        message = uiState.error!!,
                        onRetry = { viewModel.loadMusicList() }
                    )
                }
                uiState.musicList.isEmpty() -> {
                    EmptyView(
                        title = "暂无音乐",
                        subtitle = "下拉刷新试试"
                    )
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.musicList,
                            key = { it.mid }
                        ) { music ->
                            MusicCard(
                                music = music,
                                onClick = { onMusicClick(music) },
                                onLongClick = {
                                    selectedMusic = music
                                    showSongOptionsDialog = true
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 88.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }
                        
                        // Loading more indicator
                        if (uiState.hasMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Song options dialog
    if (showSongOptionsDialog && selectedMusic != null) {
        SongOptionsDialog(
            music = selectedMusic!!,
            onDismiss = {
                showSongOptionsDialog = false
            },
            onAddToPlaylist = {
                showSongOptionsDialog = false
                // Load playlists and show dialog
                playlistViewModel.loadPlaylists()
                showAddToPlaylistDialog = true
            },
            onAddToQueue = {
                showSongOptionsDialog = false
                onAddToQueue(selectedMusic!!)
            }
        )
    }
    
    // Add to playlist dialog
    if (showAddToPlaylistDialog && selectedMusic != null) {
        AddToPlaylistDialog(
            music = selectedMusic!!,
            playlists = playlistUiState.playlists,
            isLoading = playlistUiState.isLoading,
            onDismiss = {
                showAddToPlaylistDialog = false
                selectedMusic = null
            },
            onPlaylistSelected = { playlist ->
                playlistViewModel.addSongToPlaylist(
                    pid = playlist.pid,
                    mid = selectedMusic!!.mid
                ) { success, message ->
                    scope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                }
                showAddToPlaylistDialog = false
                selectedMusic = null
            }
        )
    }
}
