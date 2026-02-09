package top.zhangpy.music.data.api

import retrofit2.http.Body
import retrofit2.http.POST
import top.zhangpy.music.data.model.NaturalSearchRequest
import top.zhangpy.music.data.model.NaturalSearchResponse
import top.zhangpy.music.data.model.RecommendRequest
import top.zhangpy.music.data.model.RecommendationResponse

/**
 * Search & Recommendation Service API
 * Endpoints: /api/sr/*
 * 
 * Note: These endpoints may have longer response times (several seconds)
 * due to AI processing (LLM query rewrite, vector search).
 */*/
interface RecommendationApi {

    /**
     * Get Daily Recommendation
     * POST /api/sr/recommend/daily
     * 
     * Based on user's recent listening history, returns a personalized
     * song recommendation with AI-generated explanation.
     * 
     * @param request Contains list of recently played song IDs
     * @return Recommended song with reason and match score
     */
    @POST("api/sr/recommend/daily")
    suspend fun getDailyRecommendation(
        @Body request: RecommendRequest
    ): RecommendationResponse

    /**
     * Natural Language Search (Prompt-to-Music)
     * POST /api/sr/search/natural
     * 
     * Allows searching music using natural language descriptions
     * like "适合下雨天在咖啡馆听的歌" (songs for a rainy day in a cafe).
     * 
     * Response time may be 2-5 seconds due to:
     * - LLM query understanding and rewrite
     * - Dual-path vector retrieval (lyrics + audio)
     * - RRF rank fusion
     * 
     * @param request Contains the natural language query and optional topK limit
     * @return Rewritten queries and ranked search results
     */
    @POST("api/sr/search/natural")
    suspend fun naturalSearch(
        @Body request: NaturalSearchRequest
    ): NaturalSearchResponse
}
