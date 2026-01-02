package top.zhangpy.music.data.api

import retrofit2.http.POST
import retrofit2.http.Query
import top.zhangpy.music.data.model.response.ApiResponse

/*
 * Admin Management API (Admin Only)
 * Endpoints: /api/admin/*
 */
 */
interface AdminApi {

    /**
     * Ban User
     * POST /api/admin/user/ban
     */
    @POST("api/admin/user/ban")
    suspend fun banUser(@Query("uid") uid: Int): ApiResponse<String>
}
