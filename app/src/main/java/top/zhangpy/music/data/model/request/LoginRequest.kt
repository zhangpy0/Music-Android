package top.zhangpy.music.data.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request body for user login
 * POST /api/user/login
 */
data class LoginRequest(
    @SerializedName("username")
    val username: String,
    
    @SerializedName("password")
    val password: String
)
