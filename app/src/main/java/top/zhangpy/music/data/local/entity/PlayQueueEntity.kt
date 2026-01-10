package top.zhangpy.music.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Play queue entry for persisting current playlist
 */
@Entity(tableName = "play_queue")
data class PlayQueueEntity(
    @PrimaryKey
    val mid: Int,
    val title: String,
    val artist: String,
    val coverUri: String?,
    val fileUri: String,
    val lyricUri: String?,
    val duration: Long, // Duration in milliseconds
    val sortOrder: Int,
    val isPlaying: Boolean = false
)

