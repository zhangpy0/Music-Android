package top.zhangpy.music.data.repository

import top.zhangpy.music.data.api.MusicApi
import top.zhangpy.music.data.local.dao.SearchHistoryDao
import top.zhangpy.music.data.local.entity.SearchHistoryEntity
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.util.Constants
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for music-related operations
 * Handles music list, search, and caching
 */
@Singleton
class MusicRepository @Inject constructor(
    private val musicApi: MusicApi,
    private val searchHistoryDao: SearchHistoryDao
) {
    
    val recentSearches = searchHistoryDao.getRecentSearches()
    
    /**
     * Get paginated music list
     */
    suspend fun getMusicList(page: Int = 1, size: Int = 20): Result<List<Music>> {
        return try {
            val response = musicApi.getMusicList(page, size)
            if (response.isSuccess() && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Search music by keyword
     * @param keyword Search term
     * @param type Search type: "title", "artist", "album", or null for all
     */
    suspend fun searchMusic(keyword: String, type: String? = null): Result<List<Music>> {
        return try {
            // Save to search history (with dedup)
            val searchType = type ?: "all"
            searchHistoryDao.deleteByKeywordAndType(keyword, searchType, false)
            searchHistoryDao.insert(
                SearchHistoryEntity(
                    keyword = keyword,
                    type = searchType,
                    isSmartSearch = false
                )
            )
            
            val response = musicApi.searchMusic(keyword, type)
            if (response.isSuccess() && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Save search history for smart search
     */
    suspend fun saveSmartSearchHistory(keyword: String) {
        // Dedup smart search history
        searchHistoryDao.deleteByKeywordAndType(keyword, "smart", true)
        searchHistoryDao.insert(
            SearchHistoryEntity(
                keyword = keyword,
                type = "smart",
                isSmartSearch = true
            )
        )
    }
    
    /**
     * Clear search history
     */
    suspend fun clearSearchHistory() {
        searchHistoryDao.clearAll()
    }
    
    /**
     * Delete specific search history entry
     */
    suspend fun deleteSearchHistoryItem(keyword: String) {
        searchHistoryDao.deleteByKeyword(keyword)
    }
    
    /**
     * Build full URL for music file
     */
    fun getFileUrl(relativePath: String?): String? {
        if (relativePath.isNullOrBlank()) return null
        return Constants.BASE_URL + relativePath
    }
}
