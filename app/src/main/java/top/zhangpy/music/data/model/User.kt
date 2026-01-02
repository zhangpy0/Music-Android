package top.zhangpy.music.data.model

import com.google.gson.annotations.SerializedName

/**
 * User entity from API
 */
data class User(
    @SerializedName("uid")
    val uid: Int,
    
    @SerializedName("username")
    val username: String,
    
    @SerializedName("nickname")
    val nickname: String?,
    
    @SerializedName("role")
    val role: String, // "user" or "admin"
    
    @SerializedName("avatarUrl")
    val avatarUrl: String?,
    
    @SerializedName("status")
    val status: Int, // 1=Normal, 0=Banned
    
    @SerializedName("createTime")
    val createTime: String?
) {
    fun isAdmin(): Boolean = role == "admin"
    fun isBanned(): Boolean = status == 0
}
