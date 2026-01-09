package top.zhangpy.music.util

import java.io.BufferedReader
import java.io.StringReader
import java.util.regex.Pattern

data class LyricLine(
    val time: Long,
    val text: String
)

object LyricParser {
    private val PATTERN_LINE = Pattern.compile("^\\[(\\d{2}):(\\d{2})\\.(\\d{2,3})](.*)$")

    fun parse(lrcContent: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        val reader = BufferedReader(StringReader(lrcContent))
        
        reader.forEachLine { line ->
            val matcher = PATTERN_LINE.matcher(line)
            if (matcher.find()) {
                val min = matcher.group(1)?.toLongOrNull() ?: 0L
                val sec = matcher.group(2)?.toLongOrNull() ?: 0L
                val milStr = matcher.group(3) ?: "00"
                val mil = if (milStr.length == 2) {
                    milStr.toLong() * 10
                } else {
                    milStr.toLong()
                }
                
                val time = min * 60 * 1000 + sec * 1000 + mil
                val text = matcher.group(4)?.trim() ?: ""
                
                lines.add(LyricLine(time, text))
            }
        }
        
        return lines.sortedBy { it.time }
    }
}
