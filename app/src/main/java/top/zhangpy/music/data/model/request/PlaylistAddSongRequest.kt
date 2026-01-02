package top.zhangpy.music.data.model.request

import com.google.gson.annotations.SerializedName

/**
 * Request body for adding song to playlist
 * POST /api/playlist/addSong
 */
data class PlaylistAddSongRequest(
    @SerializedName("pid")
    val pid: Int,
    
    @SerializedName("mid")
    val mid: Int
)
