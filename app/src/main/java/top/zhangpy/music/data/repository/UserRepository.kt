package top.zhangpy.music.data.repository

import kotlinx.coroutines.flow.first
import top.zhangpy.music.data.api.UserApi
import top.zhangpy.music.data.model.User
import top.zhangpy.music.data.model.request.LoginRequest
import top.zhangpy.music.data.model.request.RegisterRequest
import top.zhangpy.music.data.preferences.PreferencesManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for user-related operations
 * Handles authentication and profile management
 */
@Singleton
class UserRepository @Inject constructor(
    private val userApi: UserApi,
    private val preferencesManager: PreferencesManager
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
     * Logout and clear auth data
     */
    suspend fun logout() {
        preferencesManager.clearAuthData()
    }
}

