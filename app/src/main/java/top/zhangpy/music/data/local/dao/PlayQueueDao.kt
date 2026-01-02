package top.zhangpy.music.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import top.zhangpy.music.data.local.entity.PlayQueueEntity

@Dao
interface PlayQueueDao {

    @Query("SELECT * FROM play_queue ORDER BY sortOrder ASC")
    fun getPlayQueue(): Flow<List<PlayQueueEntity>>

    @Query("SELECT * FROM play_queue WHERE isPlaying = 1 LIMIT 1")
    suspend fun getCurrentPlaying(): PlayQueueEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<PlayQueueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PlayQueueEntity)

    @Query("UPDATE play_queue SET isPlaying = 0")
    suspend fun clearCurrentPlaying()

    @Query("UPDATE play_queue SET isPlaying = 1 WHERE mid = :mid")
    suspend fun setCurrentPlaying(mid: Int)

    @Query("DELETE FROM play_queue WHERE mid = :mid")
    suspend fun deleteByMid(mid: Int)

    @Query("DELETE FROM play_queue")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceQueue(entities: List<PlayQueueEntity>) {
        clearAll()
        insertAll(entities)
    }
}
