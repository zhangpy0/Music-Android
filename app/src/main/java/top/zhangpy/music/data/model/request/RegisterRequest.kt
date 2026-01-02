package top.zhangpy.music.data.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request body for user registration
 * POST /api/user/register
 */
data class RegisterRequest(
    @SerializedName("username")
    val username: String,
    
    @SerializedName("password")
    val password: String,
    
    @SerializedName("nickname")
    val nickname: String
)
