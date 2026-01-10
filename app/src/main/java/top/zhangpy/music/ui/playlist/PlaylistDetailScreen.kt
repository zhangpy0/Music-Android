package top.zhangpy.music.ui.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage

import top.zhangpy.music.data.model.Music
import top.zhangpy.music.ui.components.ErrorView
import top.zhangpy.music.ui.components.LoadingView
import top.zhangpy.music.ui.components.MusicCard
import top.zhangpy.music.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    pid: Int,
    onMusicClick: (Music) -> Unit,
    onPlayAll: (List<Music>) -> Unit,
    onBackClick: () -> Unit,
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    val detailState by viewModel.detailState.collectAsState()
    
    // Dialog states for song deletion
    var musicToDelete by remember { mutableStateOf<Music?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Load playlist detail
    LaunchedEffect(pid) {
        viewModel.loadPlaylistDetail(pid)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detailState.playlist?.name ?: "歌单详情") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        when {
            detailState.isLoading -> {
                LoadingView(modifier = Modifier.padding(paddingValues))
            }
            detailState.error != null -> {
                ErrorView(
                    message = detailState.error!!,
                    onRetry = { viewModel.loadPlaylistDetail(pid) },
                    modifier = Modifier.padding(paddingValues)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // Header with cover and info
                    item {
                        PlaylistHeader(
                            playlist = detailState.playlist,
                            songCount = detailState.songs.size,
                            onPlayAll = {
                                onPlayAll(detailState.songs)
                            }
                        )
                    }

                    // Songs list
                    items(
                        items = detailState.songs,
                        key = { it.mid }
                    ) { music ->
                        MusicCard(
                            music = music,
                            onClick = { onMusicClick(music) },
                            onLongClick = {
                                musicToDelete = music
                                showDeleteDialog = true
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
    }
    
    // Delete song confirmation dialog
    if (showDeleteDialog && musicToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                musicToDelete = null
            },
            title = { Text("移除歌曲") },
            text = { Text("确定要从歌单中移除 \"${musicToDelete!!.title}\" 吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeSongFromPlaylist(pid, musicToDelete!!.mid)
                        showDeleteDialog = false
                        musicToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("移除")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    musicToDelete = null
                }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun PlaylistHeader(
    playlist: top.zhangpy.music.data.model.Playlist?,
    songCount: Int,
    onPlayAll: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        // Blurred background
        AsyncImage(
            model = playlist?.coverUrl?.let { Constants.BASE_URL + it },
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .blur(20.dp),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        )
                    )
                )
        )

        // Content
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cover image
            AsyncImage(
                model = playlist?.coverUrl?.let { Constants.BASE_URL + it },
                contentDescription = "Cover",
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = playlist?.name ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (!playlist?.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = playlist.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "$songCount 首歌曲",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Play all button
                Button(
                    onClick = onPlayAll,
                    enabled = songCount > 0
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("播放全部")
                }
            }
        }
    }
}
