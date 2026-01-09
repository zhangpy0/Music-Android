package top.zhangpy.music.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import top.zhangpy.music.util.LyricLine
import top.zhangpy.music.util.LyricParser
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricManager @Inject constructor() {
    private val client = OkHttpClient()

    private val _lyrics = MutableStateFlow<List<LyricLine>>(emptyList())
    val lyrics: StateFlow<List<LyricLine>> = _lyrics.asStateFlow()

    suspend fun loadLyric(url: String?) {
        if (url.isNullOrEmpty()) {
            _lyrics.value = emptyList()
            return
        }

        withContext(Dispatchers.IO) {
            try {
                // Since this is network op, assume url is valid http/https
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                val content = response.body?.string()
                
                if (response.isSuccessful && !content.isNullOrEmpty()) {
                    val parsed = LyricParser.parse(content)
                    _lyrics.value = parsed
                } else {
                    _lyrics.value = emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _lyrics.value = emptyList()
            }
        }
    }

    fun clear() {
        _lyrics.value = emptyList()
    }
}
