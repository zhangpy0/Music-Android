package top.zhangpy.music.data.model

import com.google.gson.annotations.SerializedName

/**
 * Music entity from API
 */
data class Music(
    @SerializedName("mid")
    val mid: Int,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("artist")
    val artist: String,
    
    @SerializedName("album")
    val album: String?,
    
    @SerializedName("duration")
    val duration: Int?, // Duration in seconds
    
    @SerializedName("fileUrl")
    val fileUrl: String, // Relative path, e.g., "uploads/music/1.mp3"
    
    @SerializedName("coverUrl")
    val coverUrl: String?,
    
    @SerializedName("lyricUrl")
    val lyricUrl: String?,
    
    @SerializedName("playCount")
    val playCount: Int?,
    
    @SerializedName("createTime")
    val createTime: String?,
    
    @SerializedName("updateTime")
    val updateTime: String?
)
