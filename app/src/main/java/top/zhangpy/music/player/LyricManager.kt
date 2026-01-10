package top.zhangpy.music.player

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.mozilla.universalchardet.UniversalDetector
import top.zhangpy.music.util.LyricLine
import top.zhangpy.music.util.LyricParser
import java.nio.charset.Charset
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
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                
                if (response.isSuccessful) {
                    // Read as bytes first to detect encoding
                    val bytes = response.body?.bytes()
                    if (bytes != null && bytes.isNotEmpty()) {
                        val content = decodeWithDetection(bytes)
                        val parsed = LyricParser.parse(content)
                        _lyrics.value = parsed
                    } else {
                        _lyrics.value = emptyList()
                    }
                } else {
                    _lyrics.value = emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _lyrics.value = emptyList()
            }
        }
    }

    /**
     * Detect charset from bytes and decode to String.
     * Uses Mozilla's UniversalDetector for automatic charset detection.
     * Falls back to heuristics if detection fails.
     */
    private fun decodeWithDetection(bytes: ByteArray): String {
        val detector = UniversalDetector(null)
        detector.handleData(bytes, 0, bytes.size)
        detector.dataEnd()
        
        val detectedCharset = detector.detectedCharset
        detector.reset()
        
        val charset = if (detectedCharset != null) {
            try {
                Charset.forName(detectedCharset)
            } catch (e: Exception) {
                Charsets.UTF_8
            }
        } else {
            // Fallback heuristic for Chinese encodings
            guessChineseEncoding(bytes)
        }
        
        return String(bytes, charset)
    }

    /**
     * Heuristic to guess Chinese encoding when detector fails.
     * Checks for BOM and validates UTF-8 structure.
     */
    private fun guessChineseEncoding(bytes: ByteArray): Charset {
        // Check for UTF-8 BOM (EF BB BF)
        if (bytes.size >= 3 && 
            bytes[0] == 0xEF.toByte() && 
            bytes[1] == 0xBB.toByte() && 
            bytes[2] == 0xBF.toByte()) {
            return Charsets.UTF_8
        }
        
        // Check for UTF-16 BOM
        if (bytes.size >= 2) {
            if (bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
                return Charsets.UTF_16BE
            }
            if (bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
                return Charsets.UTF_16LE
            }
        }
        
        // Try to validate as UTF-8
        if (isValidUtf8(bytes)) {
            return Charsets.UTF_8
        }
        
        // Likely GB2312/GBK for Chinese text
        return Charset.forName("GBK")
    }

    /**
     * Validates if byte array is valid UTF-8 encoding.
     * Returns false if invalid byte sequences are found.
     */
    private fun isValidUtf8(bytes: ByteArray): Boolean {
        var i = 0
        var hasHighBytes = false
        
        while (i < bytes.size) {
            val b = bytes[i].toInt() and 0xFF
            when {
                b <= 0x7F -> {
                    // ASCII - valid
                    i++
                }
                b in 0xC2..0xDF -> {
                    // 2-byte sequence
                    if (i + 1 >= bytes.size) return false
                    val b2 = bytes[i + 1].toInt() and 0xFF
                    if (b2 !in 0x80..0xBF) return false
                    hasHighBytes = true
                    i += 2
                }
                b in 0xE0..0xEF -> {
                    // 3-byte sequence (common for Chinese UTF-8)
                    if (i + 2 >= bytes.size) return false
                    val b2 = bytes[i + 1].toInt() and 0xFF
                    val b3 = bytes[i + 2].toInt() and 0xFF
                    if (b2 !in 0x80..0xBF || b3 !in 0x80..0xBF) return false
                    // Additional check for overlong encoding
                    if (b == 0xE0 && b2 < 0xA0) return false
                    hasHighBytes = true
                    i += 3
                }
                b in 0xF0..0xF4 -> {
                    // 4-byte sequence
                    if (i + 3 >= bytes.size) return false
                    val b2 = bytes[i + 1].toInt() and 0xFF
                    val b3 = bytes[i + 2].toInt() and 0xFF
                    val b4 = bytes[i + 3].toInt() and 0xFF
                    if (b2 !in 0x80..0xBF || b3 !in 0x80..0xBF || b4 !in 0x80..0xBF) return false
                    hasHighBytes = true
                    i += 4
                }
                else -> {
                    // Invalid UTF-8 leading byte
                    return false
                }
            }
        }
        
        // Return true only if we found non-ASCII characters
        // (pure ASCII is valid UTF-8 but could also be other encodings)
        return hasHighBytes || bytes.all { it.toInt() and 0xFF <= 0x7F }
    }

    fun clear() {
        _lyrics.value = emptyList()
    }
}
