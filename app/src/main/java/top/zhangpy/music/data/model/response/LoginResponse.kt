package top.zhangpy.music.data.model.response

import com.google.gson.annotations.SerializedName
import top.zhangpy.music.data.model.User

/**
 * Login Response containing JWT token and user info
 * Returned by POST /api/user/login
 */
data class LoginResponse(
    @SerializedName("token")
    val token: String,
    
    @SerializedName("uid")
    val uid: Int,
    
    @SerializedName("username")
    val username: String,
    
    @SerializedName("nickname")
    val nickname: String?,
    
    @SerializedName("role")
    val role: String,
    
    @SerializedName("avatarUrl")
    val avatarUrl: String?
) {
    /**
     * Convert to User model for consistency
     */
    fun toUser(): User = User(
        uid = uid,
        username = username,
        nickname = nickname,
        role = role,
        avatarUrl = avatarUrl,
        status = 1, // Normal status for logged in user
        createTime = null
    )
}
