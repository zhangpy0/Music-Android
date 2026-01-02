package top.zhangpy.music.data.model

import com.google.gson.annotations.SerializedName

/**
 * Playlist entity from API
 */
data class Playlist(
    @SerializedName("pid")
    val pid: Int,
    
    @SerializedName("uid")
    val uid: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("coverUrl")
    val coverUrl: String?,
    
    @SerializedName("songCount")
    val songCount: Int
)
