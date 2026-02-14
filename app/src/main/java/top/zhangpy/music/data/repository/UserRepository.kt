package top.zhangpy.music.data.repository

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import top.zhangpy.music.data.api.UserApi
import top.zhangpy.music.data.model.User
import top.zhangpy.music.data.model.request.LoginRequest
import top.zhangpy.music.data.model.request.RegisterRequest
import top.zhangpy.music.data.preferences.PreferencesManager
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for user-related operations
 * Handles authentication and profile management
 */
@Singleton
class UserRepository @Inject constructor(
    private val userApi: UserApi,
    private val preferencesManager: PreferencesManager,
    @ApplicationContext private val context: Context
) {
    
    val isLoggedIn = preferencesManager.isLoggedInFlow
    val userId = preferencesManager.userIdFlow
    val userRole = preferencesManager.userRoleFlow
    
    /**
     * Login and save auth data
     * @return User object on success, null on failure
     */
    suspend fun login(username: String, password: String): Result<User> {
        return try {
            val response = userApi.login(LoginRequest(username, password))
            if (response.isSuccess() && response.data != null) {
                val loginResponse = response.data
                // Save auth data directly from login response
                preferencesManager.saveAuthData(
                    token = loginResponse.token,
                    userId = loginResponse.uid,
                    role = loginResponse.role,
                    nickname = loginResponse.nickname
                )
                // Save credentials for auto-login
                preferencesManager.saveCredentials(username, password)
                
                // Convert LoginResponse to User
                Result.success(loginResponse.toUser())
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Auto login using saved credentials
     */
    suspend fun autoLogin(): Result<User> {
        val (username, password) = preferencesManager.credentialsFlow.first()
        if (username.isNullOrBlank() || password.isNullOrBlank()) {
            return Result.failure(Exception("No saved credentials"))
        }
        return login(username, password)
    }
    
    /**
     * Register new user
     */
    suspend fun register(username: String, password: String, nickname: String): Result<User> {
        return try {
            val response = userApi.register(RegisterRequest(username, password, nickname))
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
     * Get current user profile
     */
    suspend fun getProfile(): Result<User> {
        return try {
            val uid = preferencesManager.userIdFlow.first()
            if (uid == null) {
                return Result.failure(Exception("Not logged in"))
            }
            val response = userApi.getProfile(uid)
            if (response.isSuccess() && response.data != null) {
                // Update cached user info
                preferencesManager.updateUserInfo(
                    nickname = response.data.nickname,
                    role = response.data.role
                )
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Upload user avatar
     * @param avatarUri Uri to the cropped avatar image
     * @return URL of the uploaded avatar on success
     */
    suspend fun uploadAvatar(avatarUri: Uri): Result<String> {
        var tempFile: File? = null
        return try {
            val filePart = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                tempFile = createTempFileFromUri(avatarUri)
                val requestBody = tempFile!!.asRequestBody("image/jpeg".toMediaType())
                MultipartBody.Part.createFormData("file", tempFile!!.name, requestBody)
            }

            val response = userApi.uploadAvatar(filePart)
            if (response.isSuccess() && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            // Clean up the temporary file
            try {
                tempFile?.delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Update user nickname
     */
    suspend fun updateNickname(nickname: String): Result<String> {
        return try {
            val uid = preferencesManager.userIdFlow.first()
                ?: return Result.failure(Exception("Not logged in"))

            val response = userApi.updateProfile(uid, nickname = nickname)
            if (response.isSuccess()) {
                // Update local cache
                preferencesManager.updateUserInfo(nickname = nickname, role = null)
                Result.success("Nickname updated")
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Create a temporary file from Uri
     */
    private fun createTempFileFromUri(uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw Exception("Cannot open image file")
        
        val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
        FileOutputStream(tempFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        inputStream.close()
        return tempFile
    }
    
    /**
     * Logout and clear auth data
     */
    suspend fun logout() {
        preferencesManager.clearAuthData()
    }
}
