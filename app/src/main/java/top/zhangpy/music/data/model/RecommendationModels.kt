package top.zhangpy.music.data.model

import com.google.gson.annotations.SerializedName

/**
 * Request for daily recommendation
 * POST /api/sr/recommend/daily
 */
data class RecommendRequest(
    @SerializedName("history_mids")
    val historyMids: List<Int>
)

/**
 * Response for daily recommendation
 */
data class RecommendationResponse(
    @SerializedName("song")
    val song: Music,
    
    @SerializedName("reason")
    val reason: String,
    
    @SerializedName("score")
    val score: Double
)

/**
 * Request for natural language search
 * POST /api/sr/search/natural
 */
data class NaturalSearchRequest(
    @SerializedName("query")
    val query: String,
    
    @SerializedName("top_k")
    val topK: Int = 10
)

/**
 * Query rewrite result from LLM
 */
data class QueryRewrite(
    @SerializedName("bge_query")
    val bgeQuery: String?,
    
    @SerializedName("clap_query")
    val clapQuery: String?
)

/**
 * Single search result item
 */
data class SearchResultItem(
    @SerializedName("music")
    val music: Music,
    
    @SerializedName("score")
    val score: Double,
    
    @SerializedName("match_type")
    val matchType: String,  // "DUAL_MATCH" or "SINGLE_MATCH"
    
    @SerializedName("preview")
    val preview: String?    // Lyrics preview snippet
)

/**
 * Response for natural language search
 */
data class NaturalSearchResponse(
    @SerializedName("rewrite")
    val rewrite: QueryRewrite?,
    
    @SerializedName("results")
    val results: List<SearchResultItem>
)
