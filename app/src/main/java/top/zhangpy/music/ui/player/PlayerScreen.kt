package top.zhangpy.music.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.minimumInteractiveComponentSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import top.zhangpy.music.ui.components.AddToPlaylistDialog
import top.zhangpy.music.ui.playlist.PlaylistViewModel
import top.zhangpy.music.ui.theme.PlayerBackground
import top.zhangpy.music.util.LyricLine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    playlistViewModel: PlaylistViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {
    val currentMusic by viewModel.currentMusic.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val playlistUiState by playlistViewModel.uiState.collectAsState()
    
    // UI States
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Lyrics
    val lyrics by viewModel.lyrics.collectAsState()
    val currentLyricLine by viewModel.currentLyricLine.collectAsState()
    
    // Rotation animation for vinyl disc using Animatable for smooth pause/resume
    val rotation = remember { Animatable(0f) }
    
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            // Continue rotating from current angle
            while (isActive) {
                val currentAngle = rotation.value
                rotation.animateTo(
                    targetValue = currentAngle + 360f,
                    animationSpec = tween(
                        durationMillis = 20000,
                        easing = LinearEasing
                    )
                )
            }
        } else {
            // Stop animation and preserve current angle
            rotation.stop()
        }
    }
    
    // View Mode: Cover or Lyrics
    var showLyrics by remember { mutableStateOf(false) }

    val music = currentMusic

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            PlayerBackground
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top bar
                TopAppBar(
                    title = {
                        Text(
                            "正在播放",
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "返回",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                if (music != null) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable { showLyrics = !showLyrics },
                        contentAlignment = Alignment.Center
                    ) {
                        if (showLyrics) {
                            LyricView(
                                lyrics = lyrics,
                                currentLyricLine = currentLyricLine,
                                onSeek = { viewModel.seekTo(it) }
                            )
                        } else {
                            // Vinyl disc / Album cover
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .padding(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Outer disc
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color(0xFF1A1A1A))
                                        .graphicsLayer {
                                            rotationZ = rotation.value % 360f
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Album cover in center
                                    AsyncImage(
                                        model = viewModel.getCoverUrl(music),
                                        contentDescription = "Album Cover",
                                        modifier = Modifier
                                            .fillMaxSize(0.7f)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                // Center hole
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(PlayerBackground)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Song info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = music.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = music.artist,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Progress bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp)
                    ) {
                        var sliderPosition by remember { mutableFloatStateOf(0f) }
                        var isDragging by remember { mutableStateOf(false) }

                        val displayPosition =
                            if (isDragging) sliderPosition else currentPosition.toFloat()
                        val totalDuration = duration.coerceAtLeast(0L).toFloat()

                        Slider(
                            value = displayPosition,
                            onValueChange = {
                                isDragging = true
                                sliderPosition = it
                            },
                            onValueChangeFinished = {
                                viewModel.seekTo(sliderPosition.toLong())
                                isDragging = false
                            },
                            valueRange = 0f..totalDuration.coerceAtLeast(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatTime(displayPosition.toLong()),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = formatTime(duration),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Playback controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Play Mode
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = { viewModel.togglePlayMode() },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = when (playMode) {
                                        top.zhangpy.music.data.model.PlayMode.SEQUENCE -> Icons.Default.FormatListNumbered
                                        top.zhangpy.music.data.model.PlayMode.LOOP -> Icons.Default.Repeat
                                        top.zhangpy.music.data.model.PlayMode.SHUFFLE -> Icons.Default.Shuffle
                                        top.zhangpy.music.data.model.PlayMode.SINGLE_LOOP -> Icons.Default.RepeatOne
                                    },
                                    contentDescription = "切换播放模式",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        // Center: Main controls
                        Row(
                            modifier = Modifier.weight(3f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.playPrevious() }) {
                                Icon(
                                    Icons.Default.SkipPrevious,
                                    contentDescription = "上一曲",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                            }

                            FilledIconButton(
                                onClick = { viewModel.togglePlayPause() },
                                modifier = Modifier.size(72.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "暂停" else "播放",
                                    modifier = Modifier.size(40.dp)
                                )
                            }

                            IconButton(onClick = { viewModel.playNext() }) {
                                Icon(
                                    Icons.Default.SkipNext,
                                    contentDescription = "下一曲",
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        // Right: Add to Playlist
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = {
                                    playlistViewModel.loadPlaylists()
                                    showAddToPlaylistDialog = true
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Default.PlaylistAdd,
                                    contentDescription = "添加至歌单",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp) // sized slightly smaller (from 32 to 28) to match the play mode toggle
                                )
                            }
                        }
                    }
                }
            }

            // Add to playlist dialog
            if (showAddToPlaylistDialog && music != null) {
                AddToPlaylistDialog(
                    music = music,
                    playlists = playlistUiState.playlists,
                    isLoading = playlistUiState.isLoading,
                    onDismiss = {
                        showAddToPlaylistDialog = false
                    },
                    onPlaylistSelected = { playlist ->
                        playlistViewModel.addSongToPlaylist(
                            pid = playlist.pid,
                            mid = music.mid
                        ) { success, message ->
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                        showAddToPlaylistDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun LyricView(
    lyrics: List<LyricLine>,
    currentLyricLine: LyricLine?,
    onSeek: (Long) -> Unit
) {
    val listState = rememberLazyListState()
    
    // Auto-scroll to current lyric
    LaunchedEffect(currentLyricLine) {
        currentLyricLine?.let { line ->
            val index = lyrics.indexOf(line)
            if (index >= 0) {
                listState.animateScrollToItem(index.coerceAtLeast(0), scrollOffset = -200) // -200 to center roughly
            }
        }
    }

    if (lyrics.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "暂无歌词", color = Color.White.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 150.dp), // Padding to allow center focus
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(lyrics) { line ->
                val isCurrent = line == currentLyricLine
                Text(
                    text = line.text,
                    modifier = Modifier
                        .padding(vertical = 8.dp, horizontal = 16.dp)
                        .clickable { onSeek(line.time) },
                    style = if (isCurrent) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                    color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.5f),
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
