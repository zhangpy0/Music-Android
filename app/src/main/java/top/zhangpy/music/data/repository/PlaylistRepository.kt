package top.zhangpy.music.data.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import top.zhangpy.music.data.api.PlaylistApi
import top.zhangpy.music.data.model.Playlist
import top.zhangpy.music.data.model.request.PlaylistAddSongRequest
import top.zhangpy.music.data.model.response.PlaylistDetailResponse
import top.zhangpy.music.data.preferences.PreferencesManager
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for playlist-related operations
 */
@Singleton
class PlaylistRepository @Inject constructor(
    private val playlistApi: PlaylistApi,
    private val preferencesManager: PreferencesManager,
    @ApplicationContext private val context: Context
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
     * Create new playlist with optional cover image
     * @param name Playlist name
     * @param description Optional description
     * @param coverUri Optional Uri to cropped cover image
     */
    suspend fun createPlaylist(
        name: String, 
        description: String? = null,
        coverUri: Uri? = null
    ): Result<Playlist> {
        return try {
            val uid = getCurrentUserId()
            
            // Convert Uri to MultipartBody.Part if provided
            val coverPart = coverUri?.let { uri ->
                uriToMultipartPart(uri, "cover")
            }
            
            val response = playlistApi.createPlaylist(uid, name, description, coverPart)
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
     * Convert Uri to MultipartBody.Part for file upload
     */
    private fun uriToMultipartPart(uri: Uri, partName: String): MultipartBody.Part {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw Exception("Cannot open image file")
        
        val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        FileOutputStream(tempFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        inputStream.close()
        
        val requestBody = tempFile.asRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData(partName, tempFile.name, requestBody)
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
