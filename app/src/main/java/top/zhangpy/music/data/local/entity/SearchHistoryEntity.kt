package top.zhangpy.music.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Search history entry for Room database
 */
@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val keyword: String,
    val type: String, // "title", "artist", "album"
    val timestamp: Long = System.currentTimeMillis(),
    val isSmartSearch: Boolean = false // true for AI smart search
)
