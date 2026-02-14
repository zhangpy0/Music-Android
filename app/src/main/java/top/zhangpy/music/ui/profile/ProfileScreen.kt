package top.zhangpy.music.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage

import top.zhangpy.music.ui.components.LoadingView
import top.zhangpy.music.util.Constants
import top.zhangpy.music.util.InputConstraints
import top.zhangpy.music.util.InputValidator
import top.zhangpy.music.util.limitLength
import top.zhangpy.music.util.rememberImagePickerWithCrop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Handle logout
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogout()
        }
    }

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showBaseUrlDialog by remember { mutableStateOf(false) }
    var showEditNicknameDialog by remember { mutableStateOf(false) }
    var tempBaseUrl by remember { mutableStateOf("") }
    
    // Image picker with circle overlay for avatar
    val imagePicker = rememberImagePickerWithCrop(
        context = context,
        isCircleOverlay = true // Circle overlay for avatar
    ) { result ->
        result.croppedUri?.let { uri ->
            viewModel.uploadAvatar(uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的") }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            LoadingView(modifier = Modifier.padding(paddingValues))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Profile header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clickable Avatar with upload indicator
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable { imagePicker.launch() },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = uiState.user?.avatarUrl?.let { uiState.baseUrl + it },
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentScale = ContentScale.Crop
                        )
                        
                        // Upload overlay when uploading
                        if (uiState.isUploading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        } else if (uiState.user?.avatarUrl.isNullOrBlank()) {
                            // Camera icon overlay only when no avatar URL set
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Change Avatar",
                                    modifier = Modifier.size(24.dp),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = uiState.user?.nickname ?: "用户",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onLongPress = {
                                        showEditNicknameDialog = true
                                    }
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "@${uiState.user?.username ?: ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.user?.isAdmin() == true) {
                            Spacer(modifier = Modifier.height(4.dp))
                            AssistChip(
                                onClick = onNavigateToAdmin,
                                label = { Text("管理员") },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.AdminPanelSettings,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                HorizontalDivider()

                // Menu items
                ListItem(
                    headlineContent = { Text("服务器设置") },
                    leadingContent = {
                        Icon(Icons.Default.Settings, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    },
                    modifier = Modifier.clickable {
                        tempBaseUrl = uiState.baseUrl
                        showBaseUrlDialog = true
                    }
                )

                Spacer(modifier = Modifier.weight(1f))

                // Logout button
                ListItem(
                    headlineContent = {
                        Text(
                            "退出登录",
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    leadingContent = {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    modifier = Modifier.padding(bottom = 16.dp),
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    ),
                    tonalElevation = 0.dp
                )

                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("退出登录")
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Logout confirmation dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("退出登录") },
            text = { Text("确定要退出登录吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.logout()
                        showLogoutDialog = false
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // Base URL Dialog
    if (showBaseUrlDialog) {
        AlertDialog(
            onDismissRequest = { showBaseUrlDialog = false },
            title = { Text("服务器设置") },
            text = {
                Column {
                    Text(
                        text = "请输入服务器地址 (以 http:// 或 https:// 开头，以 / 结尾)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val baseUrlValidation = remember(tempBaseUrl) {
                        if (tempBaseUrl.isBlank()) null else InputValidator.validateBaseUrl(tempBaseUrl)
                    }
                    OutlinedTextField(
                        value = tempBaseUrl,
                        onValueChange = { tempBaseUrl = it.limitLength(InputConstraints.BASE_URL_MAX_LENGTH) },
                        label = { Text("Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        isError = baseUrlValidation?.isValid == false,
                        supportingText = {
                            baseUrlValidation?.errorMessage?.let { Text(it) }
                        }
                    )
                }
            },
            confirmButton = {
                val isValidUrl = remember(tempBaseUrl) {
                    InputValidator.validateBaseUrl(tempBaseUrl).isValid
                }
                TextButton(
                    onClick = {
                        viewModel.updateBaseUrl(tempBaseUrl)
                        showBaseUrlDialog = false
                    },
                    enabled = isValidUrl
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBaseUrlDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // Edit Nickname Dialog
    if (showEditNicknameDialog) {
        var tempNickname by remember { mutableStateOf(uiState.user?.nickname ?: "") }
        AlertDialog(
            onDismissRequest = { showEditNicknameDialog = false },
            title = { Text("修改昵称") },
            text = {
                OutlinedTextField(
                    value = tempNickname,
                    onValueChange = { tempNickname = it.limitLength(20) },
                    label = { Text("新昵称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (tempNickname.isNotBlank()) {
                            viewModel.updateNickname(tempNickname)
                            showEditNicknameDialog = false
                        }
                    },
                    enabled = tempNickname.isNotBlank()
                ) {
                    Text("保存")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNicknameDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
