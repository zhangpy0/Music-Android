package top.zhangpy.music.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import top.zhangpy.music.data.local.dao.PlayQueueDao
import top.zhangpy.music.data.local.dao.SearchHistoryDao
import top.zhangpy.music.data.local.entity.PlayQueueEntity
import top.zhangpy.music.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        SearchHistoryEntity::class,
        PlayQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun playQueueDao(): PlayQueueDao
}
