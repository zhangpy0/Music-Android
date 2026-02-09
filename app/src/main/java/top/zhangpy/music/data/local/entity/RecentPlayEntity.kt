package top.zhangpy.music.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Recent play history entry for recommendation system.
 * Tracks songs that were played for a meaningful duration.
 */
@Entity(tableName = "recent_play")
data class RecentPlayEntity(
    @PrimaryKey
    val mid: Int,
    val title: String,
    val artist: String,
    val playedAt: Long,        // Timestamp when the song was played
    val playDuration: Long     // Actual play duration in milliseconds (used to filter short plays)
)
