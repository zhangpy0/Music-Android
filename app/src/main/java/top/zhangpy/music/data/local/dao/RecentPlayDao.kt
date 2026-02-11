package top.zhangpy.music.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import top.zhangpy.music.data.local.entity.RecentPlayEntity

/**
 * DAO for recent play history operations.
 * Used by recommendation system to get user's listening preferences.
 */
@Dao
interface RecentPlayDao {

    /**
     * Get recent play history as Flow for UI observation
     * @param limit Maximum number of entries to return
     */
    @Query("SELECT * FROM recent_play ORDER BY playedAt DESC LIMIT :limit")
    fun getRecentPlays(limit: Int = 50): Flow<List<RecentPlayEntity>>

    /**
     * Get recent song IDs for recommendation request.
     * Only includes songs played for at least minPlayDuration milliseconds.
     * @param limit Maximum number of mids to return
     * @param minPlayDuration Minimum play duration in ms to be considered valid (default 10 seconds)
     */
    @Query("""
        SELECT mid FROM recent_play 
        WHERE playDuration >= :minPlayDuration 
        ORDER BY playedAt DESC 
        LIMIT :limit
    """)
    suspend fun getRecentMids(limit: Int = 5, minPlayDuration: Long = 10000): List<Int>

    /**
     * Get recent mids as Flow for reactive updates
     */
    @Query("""
        SELECT mid FROM recent_play 
        WHERE playDuration >= :minPlayDuration 
        ORDER BY playedAt DESC 
        LIMIT :limit
    """)
    fun getRecentMidsFlow(limit: Int = 5, minPlayDuration: Long = 10000): Flow<List<Int>>

    /**
     * Insert or update a play record.
     * If the song was already played, update with new timestamp and duration.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: RecentPlayEntity)

    /**
     * Insert a new play record, or update playedAt while preserving existing playDuration.
     * Used when a song starts playing — avoids overwriting a valid duration with 0,
     * which would remove it from the >= 10s filtered queries.
     */
    @Query("""
        INSERT OR REPLACE INTO recent_play (mid, title, artist, playedAt, playDuration) 
        VALUES (:mid, :title, :artist, :playedAt, 
            COALESCE((SELECT playDuration FROM recent_play WHERE mid = :mid), 0))
    """)
    suspend fun insertOrUpdateKeepDuration(mid: Int, title: String, artist: String, playedAt: Long)

    /**
     * Update play duration for a specific song.
     * Called when song transitions to update the accumulated play time.
     */
    @Query("UPDATE recent_play SET playDuration = :duration WHERE mid = :mid")
    suspend fun updatePlayDuration(mid: Int, duration: Long)

    /**
     * Get the most recent play entry (for checking current song)
     */
    @Query("SELECT * FROM recent_play ORDER BY playedAt DESC LIMIT 1")
    suspend fun getMostRecent(): RecentPlayEntity?

    /**
     * Clear old history entries, keeping only the most recent ones
     * @param keepCount Number of recent entries to keep
     */
    @Query("""
        DELETE FROM recent_play WHERE mid NOT IN (
            SELECT mid FROM recent_play ORDER BY playedAt DESC LIMIT :keepCount
        )
    """)
    suspend fun pruneOldEntries(keepCount: Int = 100)

    /**
     * Clear all history
     */
    @Query("DELETE FROM recent_play")
    suspend fun clearAll()
}
