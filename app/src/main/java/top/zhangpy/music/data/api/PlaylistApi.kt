package top.zhangpy.music.data.api

import okhttp3.MultipartBody
import retrofit2.http.*
import top.zhangpy.music.data.model.Playlist
import top.zhangpy.music.data.model.request.PlaylistAddSongRequest
import top.zhangpy.music.data.model.response.ApiResponse
import top.zhangpy.music.data.model.response.PlaylistDetailResponse

/**
 * Playlist Management API
 * Endpoints: /api/playlist/*
 */
 */
interface PlaylistApi {

    /**
     * Get My Playlists
     * GET /api/playlist/my
     */
    @GET("api/playlist/my")
    suspend fun getMyPlaylists(@Query("uid") uid: Int): ApiResponse<List<Playlist>>

    /**
     * Get Playlist Details (with songs)
     * GET /api/playlist/detail
     */
    @GET("api/playlist/detail")
    suspend fun getPlaylistDetail(@Query("pid") pid: Int): ApiResponse<PlaylistDetailResponse>

    /**
     * Create Playlist
     * POST /api/playlist/create (multipart/form-data)
     */
    @Multipart
    @POST("api/playlist/create")
    suspend fun createPlaylist(
        @Query("uid") uid: Int,
        @Query("name") name: String,
        @Query("description") description: String? = null,
        @Part cover: MultipartBody.Part? = null
    ): ApiResponse<Playlist>

    /**
     * Delete Playlist
     * POST /api/playlist/delete
     */
    @POST("api/playlist/delete")
    suspend fun deletePlaylist(
        @Query("pid") pid: Int,
        @Query("uid") uid: Int
    ): ApiResponse<String>

    /**
     * Add Song to Playlist
     * POST /api/playlist/addSong
     */
    @POST("api/playlist/addSong")
    suspend fun addSong(
        @Query("uid") uid: Int,
        @Body request: PlaylistAddSongRequest
    ): ApiResponse<String>

    /**
     * Remove Song from Playlist
     * POST /api/playlist/removeSong
     */
    @POST("api/playlist/removeSong")
    suspend fun removeSong(
        @Query("pid") pid: Int,
        @Query("mid") mid: Int,
        @Query("uid") uid: Int
    ): ApiResponse<String>
}
