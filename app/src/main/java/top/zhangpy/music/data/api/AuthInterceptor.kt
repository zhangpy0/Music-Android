package top.zhangpy.music.data.api

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import top.zhangpy.music.data.preferences.PreferencesManager
import javax.inject.Inject

/**
 * OkHttp Interceptor that adds Authorization header to requests
 */
class AuthInterceptor @Inject constructor(
    private val preferencesManager: PreferencesManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Get token synchronously (this runs on OkHttp's thread pool)
        val token = runBlocking { preferencesManager.tokenFlow.first() }
        
        val request = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }
        
        return chain.proceed(request)
    }
}
