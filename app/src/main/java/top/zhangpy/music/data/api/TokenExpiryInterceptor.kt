package top.zhangpy.music.data.api

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import top.zhangpy.music.data.preferences.PreferencesManager
import javax.inject.Inject

/**
 * Interceptor that checks for 401 Unauthorized responses
 * and clears the current session.
 */
class TokenExpiryInterceptor @Inject constructor(
    private val preferencesManager: PreferencesManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code == 401) {
            // Token expired or invalid
            runBlocking {
                // Clear session data but kept credentials for re-login attempt or manual login
                preferencesManager.clearAuthData(clearCredentials = false)
            }
        }

        return response
    }
}
