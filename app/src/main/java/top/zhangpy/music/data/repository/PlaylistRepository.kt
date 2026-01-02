package top.zhangpy.music.data.repository

import kotlinx.coroutines.flow.first
import top.zhangpy.music.data.api.PlaylistApi
import top.zhangpy.music.data.model.Playlist
import top.zhangpy.music.data.model.request.PlaylistAddSongRequest
import top.zhangpy.music.data.model.response.PlaylistDetailResponse
import top.zhangpy.music.data.preferences.PreferencesManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for playlist-related operations
 */
@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistApi: PlaylistApi,
    private val preferencesManager: PreferencesManager
) {
    
    private suspend fun getCurrentUserId(): Int {
        return preferencesManager.userIdFlow.first() ?: throw Exception("Not logged in")
    }
    
    /**
     * Get user's playlists
     */
    suspend fun getMyPlaylists(): Result<List<Playlist>> {
        return try {
            val uid = getCurrentUserId()
            val response = playlistApi.getMyPlaylists(uid)
            if (response.isSuccess() && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get playlist details with songs
     */
    suspend fun getPlaylistDetail(pid: Int): Result<PlaylistDetailResponse> {
        return try {
            val response = playlistApi.getPlaylistDetail(pid)
            if (response.isSuccess() && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Create new playlist
     */
    suspend fun createPlaylist(name: String, description: String? = null): Result<Playlist> {
        return try {
            val uid = getCurrentUserId()
            val response = playlistApi.createPlaylist(uid, name, description)
            if (response.isSuccess() && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete playlist
     */
    suspend fun deletePlaylist(pid: Int): Result<Unit> {
        return try {
            val uid = getCurrentUserId()
            val response = playlistApi.deletePlaylist(pid, uid)
            if (response.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add song to playlist
     */
    suspend fun addSongToPlaylist(pid: Int, mid: Int): Result<Unit> {
        return try {
            val uid = getCurrentUserId()
            val response = playlistApi.addSong(uid, PlaylistAddSongRequest(pid, mid))
            if (response.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Remove song from playlist
     */
    suspend fun removeSongFromPlaylist(pid: Int, mid: Int): Result<Unit> {
        return try {
            val uid = getCurrentUserId()
            val response = playlistApi.removeSong(pid, mid, uid)
            if (response.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
