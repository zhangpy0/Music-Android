package top.zhangpy.music.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import top.zhangpy.music.data.local.dao.PlayQueueDao
import top.zhangpy.music.data.local.dao.RecentPlayDao
import top.zhangpy.music.data.local.dao.SearchHistoryDao
import top.zhangpy.music.data.local.entity.PlayQueueEntity
import top.zhangpy.music.data.local.entity.RecentPlayEntity
import top.zhangpy.music.data.local.entity.SearchHistoryEntity

@Database(
    entities = [
        SearchHistoryEntity::class,
        PlayQueueEntity::class,
        RecentPlayEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun playQueueDao(): PlayQueueDao
    abstract fun recentPlayDao(): RecentPlayDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add lyricUri column to play_queue table
                db.execSQL("ALTER TABLE play_queue ADD COLUMN lyricUri TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create recent_play table for recommendation system
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS recent_play (
                        mid INTEGER PRIMARY KEY NOT NULL,
                        title TEXT NOT NULL,
                        artist TEXT NOT NULL,
                        playedAt INTEGER NOT NULL,
                        playDuration INTEGER NOT NULL
                    )
                """)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add isSmartSearch column to search_history table
                db.execSQL("ALTER TABLE search_history ADD COLUMN isSmartSearch INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
