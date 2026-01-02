package top.zhangpy.music.data.api

import okhttp3.MultipartBody
import retrofit2.http.*
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.model.response.ApiResponse

/**
 * Music Management API
 * Endpoints: /api/music/*
 *
 */
 */
interface MusicApi {

    /**
     * Get Paginated Music List
     * GET /api/music/list
     */
    @GET("api/music/list")
    suspend fun getMusicList(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<List<Music>>

    /**
     * Search Music
     * GET /api/music/search
     * @param keyword Search term
     * @param type Search scope: "title", "artist", or "album"
     */
    @GET("api/music/search")
    suspend fun searchMusic(
        @Query("keyword") keyword: String,
        @Query("type") type: String? = null
    ): ApiResponse<List<Music>>

    /**
     * Upload Music (Admin Only)
     * POST /api/music/add
     */
    @Multipart
    @POST("api/music/add")
    suspend fun addMusic(
        @Query("title") title: String,
        @Query("artist") artist: String,
        @Query("album") album: String?,
        @Part file: MultipartBody.Part,
        @Part cover: MultipartBody.Part? = null,
        @Part lyric: MultipartBody.Part? = null
    ): ApiResponse<Music>

    /**
     * Delete Music (Admin Only)
     * POST /api/music/delete
     */
    @POST("api/music/delete")
    suspend fun deleteMusic(@Query("mid") mid: Int): ApiResponse<String>
}
