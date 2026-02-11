package top.zhangpy.music.data.repository

import top.zhangpy.music.data.api.RecommendationApi
import top.zhangpy.music.data.local.dao.RecentPlayDao
import top.zhangpy.music.data.model.NaturalSearchRequest
import top.zhangpy.music.data.model.NaturalSearchResponse
import top.zhangpy.music.data.model.RecommendRequest
import top.zhangpy.music.data.model.RecommendationResponse
import top.zhangpy.music.data.model.Music
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for recommendation and smart search operations.
 * Handles communication with the AI-powered search/recommendation service.
 */
@Singleton
class RecommendationRepository @Inject constructor(
    private val recommendationApi: RecommendationApi,
    private val recentPlayDao: RecentPlayDao
) {
    
    /**
     * Observable flow of recent play mids.
     * Emits when recent play history changes (new songs played > 10s).
     * Used by RecommendationViewModel to trigger recommendation fetches.
     */
    val recentMidsFlow = recentPlayDao.getRecentMidsFlow()
    
    /**
     * Get daily recommendation based on user's listening history.
     * Automatically fetches recent play history from local database.
     * 
     * @param currentPlayingMid The mid of the song currently playing (highest weight signal).
     *   Prepended to historyMids so the server's time-decay gives it weight index 0 (highest).
     * @param historyLimit Maximum number of recent songs to consider (default 5)
     * @return Recommended song with AI-generated explanation
     */
    suspend fun getDailyRecommendation(
        currentPlayingMid: Int? = null,
        historyLimit: Int = 3
    ): Result<RecommendationResponse> {
        return try {
            // Get recent play history from local DB (only songs played > 10 seconds)
            val historyMids = recentPlayDao.getRecentMids(limit = historyLimit)
            
            // Prepend current playing song (will become last after reverse = highest weight)
            val descMids = if (currentPlayingMid != null) {
                listOf(currentPlayingMid) + historyMids.filter { it != currentPlayingMid }
            } else {
                historyMids
            }
            
            if (descMids.isEmpty()) {
                return Result.failure(Exception("暂无播放历史，请先听几首歌"))
            }
            
            // Server decay formula: weight = 0.8 + 0.2*(i/n)
            // → last element in list gets highest weight (1.0)
            // → DAO returns DESC (newest first), so reverse to ASC (oldest→newest)
            // → currentPlayingMid ends up last = highest weight
            val request = RecommendRequest(historyMids = descMids.reversed())
            val response = recommendationApi.getDailyRecommendation(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get recommendation with custom history mids.
     * Used when caller wants to specify exact song IDs.
     */
    suspend fun getDailyRecommendation(historyMids: List<Int>): Result<RecommendationResponse> {
        return try {
            if (historyMids.isEmpty()) {
                return Result.failure(Exception("播放历史不能为空"))
            }
            
            val request = RecommendRequest(historyMids = historyMids)
            val response = recommendationApi.getDailyRecommendation(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Perform natural language search (smart search).
     * Uses AI to understand intent and search both lyrics and audio features.
     * 
     * NOTE: This operation may take 2-5 seconds due to LLM processing.
     * 
     * @param query Natural language search query (e.g., "适合下雨天听的歌")
     * @param topK Maximum number of results to return
     * @return Search results with match types and relevance scores
     */
    suspend fun naturalSearch(query: String, topK: Int = 10): Result<NaturalSearchResponse> {
        return try {
            if (query.isBlank()) {
                return Result.failure(Exception("搜索内容不能为空"))
            }
            
            val request = NaturalSearchRequest(query = query, topK = topK)
            val response = recommendationApi.naturalSearch(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Extract Music objects from smart search results.
     * Convenience method for UI layers.
     */
    suspend fun naturalSearchMusic(query: String, topK: Int = 10): Result<List<Music>> {
        return naturalSearch(query, topK).map { response ->
            response.results.map { it.music }
        }
    }
}
