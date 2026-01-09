package top.zhangpy.music.ui.player

import android.app.Application
import android.content.ComponentName
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import top.zhangpy.music.data.local.dao.PlayQueueDao
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.player.LyricManager
import top.zhangpy.music.player.MusicPlayerService
import top.zhangpy.music.util.Constants
import top.zhangpy.music.util.LyricLine
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val application: Application,
    private val playQueueDao: PlayQueueDao,
    private val lyricManager: LyricManager
) : ViewModel() {

    // --- MediaController & Player State ---
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val controller: MediaController?
        get() = if (controllerFuture?.isDone == true) controllerFuture?.get() else null

    private val _playerState = MutableStateFlow<PlayerState>(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // --- Lyrics ---
    val lyrics: StateFlow<List<LyricLine>> = lyricManager.lyrics
    private val _currentLyricLine = MutableStateFlow<LyricLine?>(null)
    val currentLyricLine: StateFlow<LyricLine?> = _currentLyricLine.asStateFlow()

    // --- UI State Mapping (for compatibility with existing UI) ---
    private val _currentMusic = MutableStateFlow<Music?>(null)
    val currentMusic: StateFlow<Music?> = _currentMusic.asStateFlow()
    
    val isPlaying: StateFlow<Boolean>
        get() = _playerState.mapState { it.isPlaying }
    val currentPosition: StateFlow<Long>
        get() = _playerState.mapState { it.currentPosition }
    val duration: StateFlow<Long>
        get() = _playerState.mapState { it.duration }
    
    // Helper to map state for simplified access if needed
    private fun <T> StateFlow<PlayerState>.mapState(transform: (PlayerState) -> T): StateFlow<T> {
        val result = MutableStateFlow(transform(this.value))
        viewModelScope.launch {
            this@mapState.collect {
                result.value = transform(it)
            }
        }
        return result
    }

    init {
        initializeController()
        startPositionUpdater()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(
            application,
            ComponentName(application, MusicPlayerService::class.java)
        )
        controllerFuture = MediaController.Builder(application, sessionToken).buildAsync()
        controllerFuture?.addListener({
            val player = controller ?: return@addListener
            player.addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    updatePlayerState(player)
                }
                
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    updatePlayerState(player)
                    // Load lyrics when song changes
                    mediaItem?.mediaMetadata?.extras?.getString("lyricUrl")?.let {
                        viewModelScope.launch { lyricManager.loadLyric(it) }
                    } ?: lyricManager.clear()
                }
            })
            updatePlayerState(player)
        }, MoreExecutors.directExecutor())
    }

    private fun updatePlayerState(player: Player) {
        val mediaItem = player.currentMediaItem
        val currentHeadMusic = mediaItem?.let {
            val extras = it.mediaMetadata.extras
            Music(
                mid = extras?.getInt("mid") ?: 0,
                title = it.mediaMetadata.title.toString(),
                artist = it.mediaMetadata.artist.toString(),
                fileUrl = "", // Not needed for UI usually
                coverUrl = extras?.getString("coverUrl"),
                lyricUrl = extras?.getString("lyricUrl"),
                duration = (player.duration / 1000).toInt(),
                album = null,
                playCount = 0,
                createTime = null,
                updateTime = null
            )
        }

        // Update the backing property directly
        _currentMusic.value = currentHeadMusic

        _playerState.value = _playerState.value.copy(
            isPlaying = player.isPlaying,
            currentPosition = player.currentPosition, // Update position on state change (e.g. seek)
            duration = player.duration.coerceAtLeast(0),
            currentHeadMusic = currentHeadMusic
        )
    }

    private fun startPositionUpdater() {
        viewModelScope.launch {
            while (isActive) {
                val player = controller
                if (player != null && player.isPlaying) {
                    val currentPos = player.currentPosition
                    _playerState.value = _playerState.value.copy(currentPosition = currentPos)
                    
                    // Update current lyric
                    val lines = lyrics.value
                    if (lines.isNotEmpty()) {
                        val index = lines.indexOfLast { it.time <= currentPos }
                        if (index != -1) {
                            _currentLyricLine.value = lines[index]
                        }
                    }
                }
                delay(100) // Update every 100ms
            }
        }
    }

    fun playMusic(music: Music) {
        val player = controller ?: return
        
        val metadata = MediaMetadata.Builder()
            .setTitle(music.title)
            .setArtist(music.artist)
            .setExtras(android.os.Bundle().apply {
                putInt("mid", music.mid)
                putString("coverUrl", music.coverUrl?.let { Constants.BASE_URL + it })
                putString("lyricUrl", music.lyricUrl?.let { Constants.BASE_URL + it })
            })
            .build()

        val mediaItem = MediaItem.Builder()
            .setUri(Constants.BASE_URL + music.fileUrl)
            .setMediaMetadata(metadata)
            .build()

        player.setMediaItem(mediaItem)
        player.prepare()
        player.play()
    }

    fun playPlaylist(playlist: List<Music>, startIndex: Int = 0) {
        val player = controller ?: return
        
        val mediaItems = playlist.map { music ->
            val metadata = MediaMetadata.Builder()
                .setTitle(music.title)
                .setArtist(music.artist)
                .setExtras(android.os.Bundle().apply {
                    putInt("mid", music.mid)
                    putString("coverUrl", music.coverUrl?.let { Constants.BASE_URL + it })
                    putString("lyricUrl", music.lyricUrl?.let { Constants.BASE_URL + it })
                })
                .build()

            MediaItem.Builder()
                .setUri(Constants.BASE_URL + music.fileUrl)
                .setMediaMetadata(metadata)
                .build()
        }

        player.setMediaItems(mediaItems, startIndex, 0)
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun seekTo(position: Long) {
        controller?.seekTo(position)
    }

    fun playNext() {
        controller?.seekToNext()
    }

    fun playPrevious() {
        controller?.seekToPrevious()
    }
    
    fun getCoverUrl(music: Music): String? {
         return music.coverUrl?.let { 
             if (it.startsWith("http")) it else Constants.BASE_URL + it 
         }
    }

    override fun onCleared() {
        super.onCleared()
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }
}

data class PlayerState(
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val currentHeadMusic: Music? = null
)
