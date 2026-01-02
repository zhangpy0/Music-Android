package top.zhangpy.music.data.model.response

import com.google.gson.annotations.SerializedName
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.model.Playlist

/**
 * Response for playlist detail endpoint
 * GET /api/playlist/detail
 * Returns composite object with playlist info and songs list
 */
data class PlaylistDetailResponse(
    @SerializedName("playlist")
    val playlist: Playlist,
    
    @SerializedName("songs")
    val songs: List<Music>
)
