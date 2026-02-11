package top.zhangpy.music.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import top.zhangpy.music.data.local.entity.SearchHistoryEntity

@Dao
interface SearchHistoryDao {

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT 20")
    fun getRecentSearches(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE keyword = :keyword")
    suspend fun deleteByKeyword(keyword: String)

    @Query("DELETE FROM search_history")
    suspend fun clearAll()

    @Query("SELECT * FROM search_history WHERE keyword LIKE :query || '%' ORDER BY timestamp DESC LIMIT 5")
    fun searchSuggestions(query: String): Flow<List<SearchHistoryEntity>>

    @Query("DELETE FROM search_history WHERE keyword = :keyword AND type = :type AND isSmartSearch = :isSmartSearch")
    suspend fun deleteByKeywordAndType(keyword: String, type: String, isSmartSearch: Boolean)
}
