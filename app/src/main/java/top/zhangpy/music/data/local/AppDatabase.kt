package top.zhangpy.music.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import top.zhangpy.music.data.local.dao.PlayQueueDao
import top.zhangpy.music.data.local.dao.SearchHistoryDao
import top.zhangpy.music.data.local.entity.PlayQueueEntity
import top.zhangpy.music.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        SearchHistoryEntity::class,
        PlayQueueEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun playQueueDao(): PlayQueueDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add lyricUri column to play_queue table
                db.execSQL("ALTER TABLE play_queue ADD COLUMN lyricUri TEXT")
            }
        }
    }
}

