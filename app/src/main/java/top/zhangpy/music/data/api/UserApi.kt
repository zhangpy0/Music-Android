package top.zhangpy.music.data.api

import okhttp3.MultipartBody
import retrofit2.http.*
import top.zhangpy.music.data.model.User
import top.zhangpy.music.data.model.request.LoginRequest
import top.zhangpy.music.data.model.request.RegisterRequest
import top.zhangpy.music.data.model.response.ApiResponse
import top.zhangpy.music.data.model.response.LoginResponse

/**
 * User Management API
 * Endpoints: /api/user/*
 */*/
interface UserApi {

    /**
     * User Login
     * POST /api/user/login
     * @return LoginResponse containing JWT token and user info
     */
    @POST("api/user/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginResponse>

    /**
     * User Registration
     * POST /api/user/register
     * @return Created User object
     */
    @POST("api/user/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<User>

    /**
     * Get User Profile
     * GET /api/user/profile
     */
    @GET("api/user/profile")
    suspend fun getProfile(@Query("uid") uid: Int): ApiResponse<User>

    /**
     * Update User Profile
     * POST /api/user/update
     */
    @POST("api/user/update")
    suspend fun updateProfile(
        @Query("uid") uid: Int,
        @Query("nickname") nickname: String? = null,
        @Query("avatarUrl") avatarUrl: String? = null
    ): ApiResponse<String>

    /**
     * Upload Avatar
     * POST /api/user/avatar
     * @return Uploaded avatar URL
     */
    @Multipart
    @POST("api/user/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): ApiResponse<String>
}
