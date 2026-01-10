package top.zhangpy.music.data.model

/**
 * Play mode for the music player
 */
enum class PlayMode {
    /**
     * 顺序播放 - Play songs in order, stop after the last song
     */
    SEQUENCE,
    
    /**
     * 列表循环 - Play songs in loop, repeat the playlist
     */
    LOOP,
    
    /**
     * 随机播放 - Play songs in random order
     */
    SHUFFLE,
    
    /**
     * 单曲循环 - Repeat the current song
     */
    SINGLE_LOOP
}
