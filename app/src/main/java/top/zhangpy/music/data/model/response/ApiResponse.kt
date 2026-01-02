package top.zhangpy.music.data.model.response

import com.google.gson.annotations.SerializedName

/**
 * Generic API response wrapper
 * All server responses follow this structure
 */
data class ApiResponse<T>(
    @SerializedName("code")
    val code: Long, // 200 = Success
    
    @SerializedName("message")
    val message: String,
    
    @SerializedName("data")
    val data: T?
) {
    fun isSuccess(): Boolean = code == 200L
}
