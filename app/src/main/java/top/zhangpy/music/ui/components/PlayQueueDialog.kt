package top.zhangpy.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState // 必须导入
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

import top.zhangpy.music.data.local.entity.PlayQueueEntity
import top.zhangpy.music.data.model.PlayMode
import top.zhangpy.music.util.Constants

@Composable
fun PlayQueueDialog(
    queue: List<PlayQueueEntity>,
    currentPlayingMid: Int?,
    playMode: PlayMode,
    onDismiss: () -> Unit,
    onPlayModeChange: () -> Unit,
    onItemClick: (PlayQueueEntity) -> Unit,
    onItemRemove: (PlayQueueEntity) -> Unit,
    onReorder: (Int, Int) -> Unit
) {
    // 1. 必须先声明 LazyListState
    val lazyListState = rememberLazyListState()

    // 2. 将 lazyListState 传入 rememberReorderableLazyListState
    val reorderState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        onMove = { from, to ->
            // 从 queue 中根据 index 获取实体
            val fromItem = queue.getOrNull(from.index)
            val toItem = queue.getOrNull(to.index)
            if (fromItem != null && toItem != null) {
                onReorder(fromItem.mid, toItem.mid)
            }
        }
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header (保持原样...)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "播放列表 (${queue.size})", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onPlayModeChange) {
                        Icon(
                            imageVector = when (playMode) {
                                PlayMode.SEQUENCE -> Icons.Default.FormatListNumbered
                                PlayMode.LOOP -> Icons.Default.Repeat
                                PlayMode.SHUFFLE -> Icons.Default.Shuffle
                                PlayMode.SINGLE_LOOP -> Icons.Default.RepeatOne
                            },
                            contentDescription = null
                        )
                    }
                }

                HorizontalDivider()

                if (queue.isEmpty()) {
                    // 空列表处理...
                } else {
                    // 3. 传入 reorderState.listState (即我们刚才创建的 lazyListState)
                    // 移除之前的 .reorderable(reorderState)
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(queue, key = { it.mid }) { item ->
                            // 4. 使用 ReorderableItem
                            ReorderableItem(state = reorderState, key = item.mid) { isDragging ->
                                val isCurrentPlaying = item.mid == currentPlayingMid

                                PlayQueueItem(
                                    item = item,
                                    isPlaying = isCurrentPlaying,
                                    // 5. 使用 Modifier.longPressDraggable 触发拖拽
                                    modifier = Modifier.longPressDraggableHandle(),
                                    isDragging = isDragging,
                                    onClick = { onItemClick(item) },
                                    onRemove = { onItemRemove(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayQueueItem(
    item: PlayQueueEntity,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    isDragging: Boolean = false, // 接收拖拽状态
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    // 拖拽时稍微改变背景色或提升高度
    val backgroundColor = if (isDragging) {
        MaterialTheme.colorScheme.surfaceVariant
    } else if (isPlaying) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    } else {
        Color.Transparent
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = backgroundColor,
        tonalElevation = if (isDragging) 4.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 6. 将 dragModifier 放在这个图标上，作为“拖动手柄”
            Box(modifier = modifier.padding(end = 8.dp)) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "拖动",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }

            AsyncImage(
                model = item.coverUri?.let {
                    if (it.startsWith("http")) it else Constants.BASE_URL + it
                },
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isPlaying) {
                Icon(Icons.Default.Equalizer, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }

            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Close, null, Modifier.size(18.dp))
            }
        }
    }
}
