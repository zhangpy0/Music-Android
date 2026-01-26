package top.zhangpy.music.ui.playlist

import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage

import top.zhangpy.music.data.model.Playlist
import top.zhangpy.music.ui.components.EmptyView
import top.zhangpy.music.ui.components.ErrorView
import top.zhangpy.music.ui.components.LoadingView
import top.zhangpy.music.util.Constants
import top.zhangpy.music.util.InputConstraints
import top.zhangpy.music.util.InputValidator
import top.zhangpy.music.util.limitLength
import top.zhangpy.music.util.rememberImagePickerWithCrop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPlaylistsScreen(
    onPlaylistClick: (Int) -> Unit,
    viewModel: PlaylistViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var playlistToDelete by remember { mutableStateOf<Playlist?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的歌单") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "创建歌单")
            }
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                LoadingView(modifier = Modifier.padding(paddingValues))
            }
            uiState.error != null -> {
                ErrorView(
                    message = uiState.error!!,
                    onRetry = { viewModel.loadPlaylists() },
                    modifier = Modifier.padding(paddingValues)
                )
            }
            uiState.playlists.isEmpty() -> {
                EmptyView(
                    title = "暂无歌单",
                    subtitle = "点击右下角按钮创建",
                    modifier = Modifier.padding(paddingValues)
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    items(
                        items = uiState.playlists,
                        key = { it.pid }
                    ) { playlist ->
                        PlaylistGridItem(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist.pid) },
                            onLongClick = {
                                playlistToDelete = playlist
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // Create playlist dialog
    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, description, coverUri ->
                viewModel.createPlaylist(name, description, coverUri)
                showCreateDialog = false
            }
        )
    }
    
    // Delete playlist confirmation dialog
    if (showDeleteDialog && playlistToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                playlistToDelete = null
            },
            title = { Text("删除歌单") },
            text = { Text("确定要删除歌单 \"${playlistToDelete!!.name}\" 吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deletePlaylist(playlistToDelete!!.pid)
                        showDeleteDialog = false
                        playlistToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    playlistToDelete = null
                }) {
                    Text("取消")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistGridItem(
    playlist: Playlist,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            // Cover image
            AsyncImage(
                model = playlist.coverUrl?.let { Constants.BASE_URL + it },
                contentDescription = "Playlist Cover",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )
            
            // Info
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${playlist.songCount}首歌曲",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String?, Uri?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCoverUri by remember { mutableStateOf<Uri?>(null) }
    
    val context = LocalContext.current
    
    // Image picker with crop
    val imagePicker = rememberImagePickerWithCrop(
        context = context,
        isCircleOverlay = false // Square crop for playlist cover
    ) { result ->
        result.croppedUri?.let { uri ->
            selectedCoverUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("创建歌单") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cover image picker
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { imagePicker.launch() },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedCoverUri != null) {
                        AsyncImage(
                            model = selectedCoverUri,
                            contentDescription = "Selected Cover",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Cover",
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "添加封面",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                val nameValidation = remember(name) {
                    if (name.isEmpty()) null else InputValidator.validatePlaylistName(name)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.limitLength(InputConstraints.PLAYLIST_NAME_MAX_LENGTH) },
                    label = { Text("歌单名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = nameValidation?.isValid == false,
                    supportingText = {
                        nameValidation?.errorMessage?.let { Text(it) }
                            ?: Text("${name.length}/${InputConstraints.PLAYLIST_NAME_MAX_LENGTH}")
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                val descValidation = remember(description) {
                    InputValidator.validatePlaylistDescription(description)
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.limitLength(InputConstraints.PLAYLIST_DESC_MAX_LENGTH) },
                    label = { Text("简介（可选）") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    isError = !descValidation.isValid,
                    supportingText = {
                        descValidation.errorMessage?.let { Text(it) }
                            ?: Text("${description.length}/${InputConstraints.PLAYLIST_DESC_MAX_LENGTH}")
                    }
                )
            }
        },
        confirmButton = {
            val isValid = remember(name, description) {
                InputValidator.validatePlaylistName(name).isValid &&
                InputValidator.validatePlaylistDescription(description).isValid
            }
            TextButton(
                onClick = { onCreate(name, description.ifBlank { null }, selectedCoverUri) },
                enabled = isValid
            ) {
                Text("创建")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

