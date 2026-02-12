package top.zhangpy.music.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "music_preferences")

/**
 * Manages app preferences using DataStore
 * Stores auth token, user info, and app settings
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_NICKNAME = stringPreferencesKey("nickname")
        private val KEY_PLAY_MODE = stringPreferencesKey("play_mode")
        private val KEY_BASE_URL = stringPreferencesKey("base_url")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_PASSWORD = stringPreferencesKey("password")
    }
    
    // Play Mode Flow
    val playModeFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_PLAY_MODE]
    }
    
    // Save play mode
    suspend fun savePlayMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_PLAY_MODE] = mode
        }
    }

    // Token Flow
    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_TOKEN]
    }

    
    // User ID Flow
    val userIdFlow: Flow<Int?> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_ID]
    }
    
    // User Role Flow
    val userRoleFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_ROLE]
    }
    
    // Nickname Flow
    val nicknameFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_NICKNAME]
    }
    
    // Check if user is logged in
    val isLoggedInFlow: Flow<Boolean> = tokenFlow.map { token ->
        !token.isNullOrBlank()
    }
    
    // Save auth data after login
    suspend fun saveAuthData(token: String, userId: Int, role: String, nickname: String?) {
        context.dataStore.edit { preferences ->
            preferences[KEY_TOKEN] = token
            preferences[KEY_USER_ID] = userId
            preferences[KEY_USER_ROLE] = role
            nickname?.let { preferences[KEY_NICKNAME] = it }
        }
    }
    
    // Update user info
    suspend fun updateUserInfo(nickname: String?, role: String?) {
        context.dataStore.edit { preferences ->
            nickname?.let { preferences[KEY_NICKNAME] = it }
            role?.let { preferences[KEY_USER_ROLE] = it }
        }
    }
    
    // Clear auth data (logout)
    suspend fun clearAuthData(clearCredentials: Boolean = true) {
        context.dataStore.edit { preferences ->
            preferences.remove(KEY_TOKEN)
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USER_ROLE)
            preferences.remove(KEY_NICKNAME)
            if (clearCredentials) {
                preferences.remove(KEY_USERNAME)
                preferences.remove(KEY_PASSWORD)
            }
        }
    }

    // Save Credentials
    suspend fun saveCredentials(username: String, password: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_USERNAME] = username
            preferences[KEY_PASSWORD] = password
        }
    }

    // Get Credentials
    val credentialsFlow: Flow<Pair<String?, String?>> = context.dataStore.data.map { preferences ->
        Pair(preferences[KEY_USERNAME], preferences[KEY_PASSWORD])
    }

    // Base URL Flow
    val baseUrlFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_BASE_URL]
    }

    // Save Base URL
    suspend fun saveBaseUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_BASE_URL] = url
        }
    }
}
