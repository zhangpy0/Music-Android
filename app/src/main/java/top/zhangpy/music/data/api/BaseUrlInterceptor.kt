package top.zhangpy.music.data.api

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import top.zhangpy.music.data.preferences.PreferencesManager
import top.zhangpy.music.util.Constants
import javax.inject.Inject

/**
 * Interceptor that replaces the Base URL based on user preferences
 */
class BaseUrlInterceptor @Inject constructor(
    private val preferencesManager: PreferencesManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Get configured Base URL from DataStore
        val configuredUrl = runBlocking { 
            preferencesManager.baseUrlFlow.first() 
        } ?: Constants.BASE_URL
        
        // Parse the configured URL
        val newHttpUrl = configuredUrl.toHttpUrlOrNull()
        
        val request = if (newHttpUrl != null) {
            val newUrl = originalRequest.url.newBuilder()
                .scheme(newHttpUrl.scheme)
                .host(newHttpUrl.host)
                .port(newHttpUrl.port)
                .build()
                
            originalRequest.newBuilder()
                .url(newUrl)
                .build()
        } else {
            originalRequest
        }
        
        return chain.proceed(request)
    }
}
