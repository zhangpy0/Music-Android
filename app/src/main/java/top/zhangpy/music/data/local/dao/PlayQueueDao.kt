package top.zhangpy.music.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import top.zhangpy.music.data.local.entity.PlayQueueEntity

@Dao
interface PlayQueueDao {

    @Query("SELECT * FROM play_queue ORDER BY sortOrder ASC")
    fun getPlayQueue(): Flow<List<PlayQueueEntity>>

    @Query("SELECT * FROM play_queue ORDER BY sortOrder ASC")
    suspend fun getPlayQueueList(): List<PlayQueueEntity>

    @Query("SELECT * FROM play_queue WHERE isPlaying = 1 LIMIT 1")
    suspend fun getCurrentPlaying(): PlayQueueEntity?

    @Query("SELECT MAX(sortOrder) FROM play_queue")
    suspend fun getMaxSortOrder(): Int?

    @Query("SELECT sortOrder FROM play_queue WHERE mid = :mid")
    suspend fun getSortOrderByMid(mid: Int): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<PlayQueueEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PlayQueueEntity)

    @Update
    suspend fun updateAll(entities: List<PlayQueueEntity>)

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

    /**
     * Insert a new entity after the current playing song
     * If no song is playing, insert at the end of the queue
     */
    @Transaction
    suspend fun insertAfterCurrent(entity: PlayQueueEntity) {
        val currentPlaying = getCurrentPlaying()
        val currentSortOrder = currentPlaying?.sortOrder ?: (getMaxSortOrder() ?: -1)
        
        // Shift all items after current position
        val queue = getPlayQueueList()
        val entitiesToUpdate = queue.filter { it.sortOrder > currentSortOrder }
            .map { it.copy(sortOrder = it.sortOrder + 1) }
        
        if (entitiesToUpdate.isNotEmpty()) {
            updateAll(entitiesToUpdate)
        }
        
        // Insert new entity after current
        insert(entity.copy(sortOrder = currentSortOrder + 1))
    }

    /**
     * Reorder items by moving item from one position to another
     */
    @Transaction
    suspend fun reorderItems(fromMid: Int, toMid: Int) {
        val queue = getPlayQueueList().toMutableList()
        val fromIndex = queue.indexOfFirst { it.mid == fromMid }
        val toIndex = queue.indexOfFirst { it.mid == toMid }
        
        if (fromIndex == -1 || toIndex == -1 || fromIndex == toIndex) return
        
        val item = queue.removeAt(fromIndex)
        queue.add(toIndex, item)
        
        // Update sort orders
        val updatedEntities = queue.mapIndexed { index, entity ->
            entity.copy(sortOrder = index)
        }
        updateAll(updatedEntities)
    }
}

