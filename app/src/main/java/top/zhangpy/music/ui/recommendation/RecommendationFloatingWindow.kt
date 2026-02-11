package top.zhangpy.music.ui.recommendation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import top.zhangpy.music.data.model.Music
import kotlin.math.roundToInt

/**
 * Recommendation Floating Window.
 * Features: draggable, expandable/collapsible, loading/error states, heartbeat mode trigger.
 */
@Composable
fun RecommendationFloatingWindow(
    isHeartbeatMode: Boolean,
    onSongClick: (Music) -> Unit,
    onHeartbeatStart: (Music) -> Unit,
    onHeartbeatStop: () -> Unit,
    viewModel: RecommendationViewModel = hiltViewModel()
) {
    val recommendation by viewModel.recommendation.collectAsState()
    val isVisible by viewModel.isVisible.collectAsState()
    val isExpanded by viewModel.isExpanded.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Pre-calculate screen bounds in px
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val windowWidthPx = remember(configuration, density) {
        with(density) { configuration.screenWidthDp.dp.toPx() }
    }
    val windowHeightPx = remember(configuration, density) {
        with(density) { configuration.screenHeightDp.dp.toPx() }
    }
    val cardWidthPx = remember(density) { with(density) { 220.dp.toPx() } }

    // Draggable position
    var offsetX by remember { mutableStateOf(windowWidthPx - cardWidthPx - with(density) { 16.dp.toPx() }) }
    var offsetY by remember { mutableStateOf(windowHeightPx * 0.5f) }

    // Show when: visible AND (has recommendation OR is loading OR has error)
    val shouldShow = isVisible && (recommendation != null || isLoading || error != null)

    if (shouldShow) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f)
        ) {
            Surface(
                modifier = Modifier
                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                    .width(220.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val expandedHeightPx = if (isExpanded) 220.dp.toPx() else 60.dp.toPx()
                            offsetX = (offsetX + dragAmount.x).coerceIn(0f, windowWidthPx - cardWidthPx)
                            offsetY = (offsetY + dragAmount.y).coerceIn(0f, windowHeightPx - expandedHeightPx)
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHeartbeatMode) "💓 心动模式" else "💫 推荐",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )

                        Row {
                            IconButton(
                                onClick = { viewModel.toggleExpanded() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isExpanded) "收起" else "展开",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.dismiss() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "关闭",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Expandable content
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn() + expandVertically(
                            animationSpec = spring(stiffness = Spring.StiffnessLow)
                        ),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(8.dp))

                            when {
                                // --- Loading state ---
                                isLoading -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "正在获取推荐...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // --- Error state ---
                                error != null -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = error ?: "获取推荐失败",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        TextButton(
                                            onClick = {
                                                viewModel.clearError()
                                                viewModel.fetchRecommendation()
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("重试", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }

                                // --- Recommendation content ---
                                recommendation != null -> {
                                    // Heartbeat mode label
                                    if (isHeartbeatMode) {
                                        Text(
                                            text = "下一首推荐",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    // Song title and artist
                                    Text(
                                        text = recommendation!!.song.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = recommendation!!.song.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // AI reason - scrollable so full text is visible
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.heightIn(max = 100.dp)
                                    ) {
                                        val scrollState = rememberScrollState()
                                        Text(
                                            text = recommendation!!.reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .verticalScroll(scrollState)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Action buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Play recommended song
                                        Button(
                                            onClick = { onSongClick(recommendation!!.song) },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp)
                                        ) {
                                            Text("播放", style = MaterialTheme.typography.labelMedium)
                                        }

                                        // Heartbeat mode toggle
                                        OutlinedButton(
                                            onClick = {
                                                if (isHeartbeatMode) {
                                                    onHeartbeatStop()
                                                } else {
                                                    onHeartbeatStart(recommendation!!.song)
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
                                            colors = if (isHeartbeatMode) {
                                                ButtonDefaults.outlinedButtonColors(
                                                    contentColor = MaterialTheme.colorScheme.error
                                                )
                                            } else {
                                                ButtonDefaults.outlinedButtonColors()
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isHeartbeatMode) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "心动模式",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isHeartbeatMode) "停止" else "心动",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
