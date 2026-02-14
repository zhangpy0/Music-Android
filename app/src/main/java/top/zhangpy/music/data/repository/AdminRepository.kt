package top.zhangpy.music.data.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import top.zhangpy.music.data.api.AdminApi
import top.zhangpy.music.data.api.MusicApi
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.util.FileUtils
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepository @Inject constructor(
    private val adminApi: AdminApi,
    private val musicApi: MusicApi,
    @ApplicationContext private val context: Context
) {

    suspend fun banUser(uid: Int): Flow<Result<String>> = flow {
        try {
            val response = adminApi.banUser(uid)
            if (response.code == 200L) {
                emit(Result.success(response.data ?: "User banned successfully"))
            } else {
                emit(Result.failure(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun deleteMusic(mid: Int): Flow<Result<String>> = flow {
        try {
            val response = musicApi.deleteMusic(mid)
            if (response.code == 200L) {
                emit(Result.success(response.data ?: "Music deleted successfully"))
            } else {
                emit(Result.failure(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun uploadMusic(
        title: String,
        artist: String,
        album: String?,
        fileUri: Uri,
        coverUri: Uri?,
        lyricUri: Uri?
    ): Flow<Result<Music>> = flow {
        var audioFile: File? = null
        var coverFile: File? = null
        var lyricFile: File? = null

        try {
            audioFile = FileUtils.getFileFromUri(context, fileUri)
            if (audioFile == null) {
                emit(Result.failure(Exception("Cannot read audio file")))
                return@flow
            }
            
            val requestFile = audioFile.asRequestBody("audio/*".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", audioFile.name, requestFile)

            var coverPart: MultipartBody.Part? = null
            if (coverUri != null) {
                coverFile = FileUtils.getFileFromUri(context, coverUri)
                if (coverFile != null) {
                    val requestCover = coverFile.asRequestBody("image/*".toMediaTypeOrNull())
                    coverPart = MultipartBody.Part.createFormData("cover", coverFile.name, requestCover)
                }
            }

            var lyricPart: MultipartBody.Part? = null
            if (lyricUri != null) {
                lyricFile = FileUtils.getFileFromUri(context, lyricUri)
                if (lyricFile != null) {
                    val requestLyric = lyricFile.asRequestBody("text/plain".toMediaTypeOrNull())
                    lyricPart = MultipartBody.Part.createFormData("lyric", lyricFile.name, requestLyric)
                }
            }

            val response = musicApi.addMusic(title, artist, album, filePart, coverPart, lyricPart)
            
            if (response.code == 200L && response.data != null) {
                emit(Result.success(response.data))
            } else {
                emit(Result.failure(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        } finally {
            try {
                audioFile?.delete()
                coverFile?.delete()
                lyricFile?.delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }.flowOn(Dispatchers.IO)
}
