package top.zhangpy.music.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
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
                placeholder = { 
                    Text(
                        if (uiState.searchMode == SearchMode.SMART) {
                            "描述你想听的歌，如：适合下雨天的歌"
                        } else {
                            "搜索歌曲、歌手、专辑"
                        }
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    Row {
                        // Show search button for smart search mode
                        if (uiState.query.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.search() },
                                enabled = !uiState.isSmartSearchLoading
                            ) {
                                Icon(
                                    Icons.Default.Search, 
                                    contentDescription = "搜索",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        
                        // Clear button
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearSearch() }) {
                                Icon(Icons.Default.Clear, contentDescription = "清空")
                            }
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (uiState.query.isNotEmpty()) {
                            viewModel.search()
                        }
                    }
                ),
                singleLine = true
            )

            // Search mode tabs
            TabRow(
                selectedTabIndex = if (uiState.searchMode == SearchMode.NORMAL) 0 else 1,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = uiState.searchMode == SearchMode.NORMAL,
                    onClick = { viewModel.setSearchMode(SearchMode.NORMAL) },
                    text = { Text("普通搜索") }
                )
                Tab(
                    selected = uiState.searchMode == SearchMode.SMART,
                    onClick = { viewModel.setSearchMode(SearchMode.SMART) },
                    text = { Text("智能搜索") }
                )
            }

            // Smart search hint
            if (uiState.searchMode == SearchMode.SMART && uiState.query.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "💡 智能搜索使用 AI 理解您的需求，可以用自然语言描述场景、心情或风格",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // Smart search loading state with special message
            if (uiState.searchMode == SearchMode.SMART && uiState.isSmartSearchLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "AI 正在理解您的需求...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "这可能需要几秒钟",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                when {
                    uiState.isLoading && uiState.searchMode == SearchMode.NORMAL -> {
                        LoadingView()
                    }
                    uiState.error != null -> {
                        ErrorView(
                            message = uiState.error!!,
                            onRetry = { viewModel.search() }
                        )
                    }
                    uiState.smartSearchError != null && uiState.searchMode == SearchMode.SMART -> {
                        ErrorView(
                            message = uiState.smartSearchError!!,
                            onRetry = { viewModel.search() }
                        )
                    }
                    uiState.hasSearched && uiState.results.isEmpty() -> {
                        EmptyView(
                            title = "未找到结果",
                            subtitle = if (uiState.searchMode == SearchMode.SMART) {
                                "换个描述试试"
                            } else {
                                "换个关键词试试"
                            }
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
                                Column {
                                    // Show match type badge for smart search
                                    if (uiState.searchMode == SearchMode.SMART) {
                                        val resultItem = uiState.smartSearchResults.find { it.music.mid == music.mid }
                                        if (resultItem != null && resultItem.matchType == "DUAL_MATCH") {
                                            Surface(
                                                modifier = Modifier
                                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = MaterialTheme.shapes.small
                                            ) {
                                                Text(
                                                    text = "🎯 精准匹配",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                    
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
                                        headlineContent = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(historyItem.keyword)
                                                if (historyItem.isSmartSearch) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                                        shape = MaterialTheme.shapes.extraSmall
                                                    ) {
                                                        Text(
                                                            text = "🤖 智能",
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                        },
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
                                            viewModel.searchFromHistory(historyItem.keyword, historyItem.isSmartSearch)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        // Initial state
                        EmptyView(
                            title = if (uiState.searchMode == SearchMode.SMART) "智能搜索" else "搜索音乐",
                            subtitle = if (uiState.searchMode == SearchMode.SMART) {
                                "用自然语言描述你想听的歌"
                            } else {
                                "输入歌名、歌手或专辑名"
                            }
                        )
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

