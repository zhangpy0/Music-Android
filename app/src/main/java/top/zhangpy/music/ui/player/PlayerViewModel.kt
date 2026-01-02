package top.zhangpy.music.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import top.zhangpy.music.data.local.dao.PlayQueueDao
import top.zhangpy.music.data.local.entity.PlayQueueEntity
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.util.Constants
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playQueueDao: PlayQueueDao
) : ViewModel() {

    private val _currentMusic = MutableStateFlow<Music?>(null)
    val currentMusic: StateFlow<Music?> = _currentMusic.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _playQueue = MutableStateFlow<List<Music>>(emptyList())
    val playQueue: StateFlow<List<Music>> = _playQueue.asStateFlow()

    private var currentIndex = 0

    fun playMusic(music: Music) {
        _currentMusic.value = music
        _isPlaying.value = true
        _currentPosition.value = 0L
        _duration.value = (music.duration ?: 0) * 1000L

        // Save to play queue
        viewModelScope.launch {
            playQueueDao.clearCurrentPlaying()
            playQueueDao.insert(
                PlayQueueEntity(
                    mid = music.mid,
                    title = music.title,
                    artist = music.artist,
                    coverUri = music.coverUrl?.let { Constants.BASE_URL + it },
                    fileUri = Constants.BASE_URL + music.fileUrl,
                    duration = (music.duration ?: 0) * 1000L,
                    sortOrder = 0,
                    isPlaying = true
                )
            )
        }
    }

    fun playPlaylist(playlist: List<Music>, startIndex: Int = 0) {
        _playQueue.value = playlist
        currentIndex = startIndex
        if (playlist.isNotEmpty()) {
            playMusic(playlist[startIndex])
        }
    }

    fun togglePlayPause() {
        _isPlaying.value = !_isPlaying.value
    }

    fun seekTo(position: Long) {
        _currentPosition.value = position
    }

    fun updatePosition(position: Long) {
        _currentPosition.value = position
    }

    fun playNext() {
        val queue = _playQueue.value
        if (queue.isNotEmpty() && currentIndex < queue.size - 1) {
            currentIndex++
            playMusic(queue[currentIndex])
        }
    }

    fun playPrevious() {
        val queue = _playQueue.value
        if (queue.isNotEmpty() && currentIndex > 0) {
            currentIndex--
            playMusic(queue[currentIndex])
        }
    }

    fun getFileUrl(music: Music): String {
        return Constants.BASE_URL + music.fileUrl
    }

    fun getCoverUrl(music: Music): String? {
        return music.coverUrl?.let { Constants.BASE_URL + it }
    }

    fun getLyricUrl(music: Music): String? {
        return music.lyricUrl?.let { Constants.BASE_URL + it }
    }
}
