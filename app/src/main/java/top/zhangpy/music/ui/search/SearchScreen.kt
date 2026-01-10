package top.zhangpy.music.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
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
fun SearchScreen(
    onMusicClick: (Music) -> Unit,
    onAddToQueue: (Music) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
    playlistViewModel: PlaylistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val playlistUiState by playlistViewModel.uiState.collectAsState()
    
    // Dialog states
    var selectedMusic by remember { mutableStateOf<Music?>(null) }
    var showSongOptionsDialog by remember { mutableStateOf(false) }
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    
    // Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("搜索") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            OutlinedTextField(
                value = uiState.query,
                onValueChange = { viewModel.onQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("搜索歌曲、歌手、专辑") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearSearch() }) {
                            Icon(Icons.Default.Clear, contentDescription = "清空")
                        }
                    }
                },
                singleLine = true
            )

            when {
                uiState.isLoading -> {
                    LoadingView()
                }
                uiState.error != null -> {
                    ErrorView(
                        message = uiState.error!!,
                        onRetry = { viewModel.search() }
                    )
                }
                uiState.hasSearched && uiState.results.isEmpty() -> {
                    EmptyView(
                        title = "未找到结果",
                        subtitle = "换个关键词试试"
                    )
                }
                uiState.results.isNotEmpty() -> {
                    // Search results
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.results,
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
                    }
                }
                uiState.history.isNotEmpty() -> {
                    // Search history
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "搜索历史",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = { viewModel.clearHistory() }) {
                                Text("清空")
                            }
                        }
                        
                        LazyColumn {
                            items(
                                items = uiState.history,
                                key = { it.id }
                            ) { historyItem ->
                                ListItem(
                                    headlineContent = { Text(historyItem.keyword) },
                                    leadingContent = {
                                        Icon(
                                            Icons.Default.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    trailingContent = {
                                        IconButton(onClick = {
                                            viewModel.deleteHistoryItem(historyItem.keyword)
                                        }) {
                                            Icon(
                                                Icons.Default.Clear,
                                                contentDescription = "删除",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        viewModel.searchFromHistory(historyItem.keyword)
                                    }
                                )
                            }
                        }
                    }
                }
                else -> {
                    // Initial state
                    EmptyView(
                        title = "搜索音乐",
                        subtitle = "输入歌名、歌手或专辑名"
                    )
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
