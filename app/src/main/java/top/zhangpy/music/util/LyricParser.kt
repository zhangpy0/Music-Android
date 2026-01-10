package top.zhangpy.music.util

import java.io.BufferedReader
import java.io.StringReader
import java.util.regex.Pattern

data class LyricLine(
    val time: Long,
    val text: String
)

object LyricParser {
    // Pattern to match individual timestamps: [mm:ss.xx] or [mm:ss:xx] or [mm:ss]
    private val PATTERN_TIME = Pattern.compile("\\[(\\d{1,2}):(\\d{2})([.:](\\d{1,3}))?]")
    
    // Pattern to match metadata lines like [ti:], [ar:], [al:], [by:], [offset:]
    private val PATTERN_METADATA = Pattern.compile("^\\[(ti|ar|al|by|offset|re|ve|length):", Pattern.CASE_INSENSITIVE)

    /**
     * Parse LRC format lyrics content into a list of LyricLine objects.
     * Supports:
     * - Multiple timestamps per line: [00:01.00][00:15.00]歌词
     * - Different time formats: [mm:ss.xx], [mm:ss:xx], [mm:ss]
     * - Variable millisecond precision: .x, .xx, .xxx
     * - Metadata line filtering
     */
    fun parse(lrcContent: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        val reader = BufferedReader(StringReader(lrcContent))
        
        reader.forEachLine { line ->
            val trimmedLine = line.trim()
            
            // Skip empty lines
            if (trimmedLine.isEmpty()) {
                return@forEachLine
            }
            
            // Skip metadata lines
            if (PATTERN_METADATA.matcher(trimmedLine).find()) {
                return@forEachLine
            }
            
            // Find all timestamps in the line
            val timeMatcher = PATTERN_TIME.matcher(trimmedLine)
            val timestamps = mutableListOf<Long>()
            var lastMatchEnd = 0
            
            while (timeMatcher.find()) {
                val min = timeMatcher.group(1)?.toLongOrNull() ?: 0L
                val sec = timeMatcher.group(2)?.toLongOrNull() ?: 0L
                val milStr = timeMatcher.group(4) ?: ""
                
                // Handle different millisecond formats: .x, .xx, .xxx
                val mil = when (milStr.length) {
                    0 -> 0L
                    1 -> milStr.toLong() * 100  // .x -> x00
                    2 -> milStr.toLong() * 10   // .xx -> xx0
                    else -> milStr.take(3).toLong() // .xxx or more
                }
                
                val time = min * 60 * 1000 + sec * 1000 + mil
                timestamps.add(time)
                lastMatchEnd = timeMatcher.end()
            }
            
            // Extract the lyric text (everything after the last timestamp)
            val text = if (lastMatchEnd > 0 && lastMatchEnd < trimmedLine.length) {
                trimmedLine.substring(lastMatchEnd).trim()
            } else if (timestamps.isEmpty()) {
                // No timestamps found, might be a comment or invalid line
                return@forEachLine
            } else {
                ""
            }
            
            // Add a LyricLine for each timestamp
            timestamps.forEach { time ->
                lines.add(LyricLine(time, text))
            }
        }
        
        return lines.sortedBy { it.time }
    }
}
