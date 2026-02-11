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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import top.zhangpy.music.data.local.dao.PlayQueueDao
import top.zhangpy.music.data.local.dao.RecentPlayDao
import top.zhangpy.music.data.local.entity.PlayQueueEntity
import top.zhangpy.music.data.local.entity.RecentPlayEntity
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.model.PlayMode
import top.zhangpy.music.data.preferences.PreferencesManager
import top.zhangpy.music.data.repository.RecommendationRepository
import top.zhangpy.music.player.LyricManager
import top.zhangpy.music.player.MusicPlayerService
import top.zhangpy.music.util.Constants
import top.zhangpy.music.util.LyricLine
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val application: Application,
    private val playQueueDao: PlayQueueDao,
    private val recentPlayDao: RecentPlayDao,
    private val lyricManager: LyricManager,
    private val preferencesManager: PreferencesManager,
    private val recommendationRepository: RecommendationRepository
) : ViewModel() {

    // --- MediaController & Player State ---
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val controller: MediaController?
        get() = if (controllerFuture?.isDone == true) controllerFuture?.get() else null

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // --- Play Mode ---
    private val _playMode = MutableStateFlow(PlayMode.SEQUENCE)
    val playMode: StateFlow<PlayMode> = _playMode.asStateFlow()

    // --- Playlist Queue ---
    val playQueue: StateFlow<List<PlayQueueEntity>> = playQueueDao.getPlayQueue()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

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

    // --- Heartbeat Mode ---
    private val _isHeartbeatMode = MutableStateFlow(false)
    val isHeartbeatMode: StateFlow<Boolean> = _isHeartbeatMode.asStateFlow()

    /**
     * Pre-fetched next song for heartbeat mode.
     * Written by NavGraph when RecommendationViewModel gets a new recommendation.
     * Read by onMediaItemTransition when current song ends.
     */
    private val _nextHeartbeatSong = MutableStateFlow<Music?>(null)
    val nextHeartbeatSong: StateFlow<Music?> = _nextHeartbeatSong.asStateFlow()

    fun setNextHeartbeatSong(music: Music?) {
        _nextHeartbeatSong.value = music
    }

    // --- Play Tracking (for recent history) ---
    private var currentSongStartTime: Long = 0L
    private var currentSongMid: Int? = null
    private var currentSongTitle: String? = null
    private var currentSongArtist: String? = null
    
    // Helper to map state for simplified access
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
        loadPlayMode()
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
            
            // Sync initial state from Dao to Player if Player is empty
            viewModelScope.launch {
                if (player.mediaItemCount == 0) {
                    val savedQueue = playQueueDao.getPlayQueueList()
                    if (savedQueue.isNotEmpty()) {
                        setPlayerQueue(player, savedQueue)
                        // Restore current playing item
                        val current = playQueueDao.getCurrentPlaying()
                        if (current != null) {
                            val index = savedQueue.indexOfFirst { it.mid == current.mid }
                            if (index != -1) {
                                player.seekTo(index, 0)
                            }
                        }
                    }
                }
                // Apply saved play mode
                applyPlayModeToPlayer(player, _playMode.value)
            }

            player.addListener(object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    updatePlayerState(player)
                }
                
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    // ① Save previous song's play duration BEFORE updatePlayerState
                    saveCurrentSongHistory()
                    
                    // ② Update state (this changes _currentMusic to the NEW song)
                    updatePlayerState(player)
                    
                    // ③ Record new song start: insert immediately with duration=0
                    val newMid = mediaItem?.mediaMetadata?.extras?.getInt("mid")
                    val newTitle = mediaItem?.mediaMetadata?.title?.toString()
                    val newArtist = mediaItem?.mediaMetadata?.artist?.toString()
                    currentSongMid = newMid
                    currentSongTitle = newTitle
                    currentSongArtist = newArtist
                    currentSongStartTime = System.currentTimeMillis()
                    
                    if (newMid != null && newTitle != null && newArtist != null) {
                        viewModelScope.launch {
                            recentPlayDao.insertOrUpdateKeepDuration(
                                mid = newMid,
                                title = newTitle,
                                artist = newArtist,
                                playedAt = System.currentTimeMillis()
                            )
                        }
                    }
                    
                    // Update Room isPlaying status
                    newMid?.let { mid ->
                        viewModelScope.launch {
                            playQueueDao.clearCurrentPlaying()
                            playQueueDao.setCurrentPlaying(mid)
                        }
                    }

                    // Load lyrics when song changes
                    mediaItem?.mediaMetadata?.extras?.getString("lyricUrl")?.let {
                        viewModelScope.launch { lyricManager.loadLyric(it) }
                    } ?: lyricManager.clear()
                    
                    // Heartbeat mode: auto-play pre-fetched recommendation when song ends
                    if (_isHeartbeatMode.value && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                        val nextSong = _nextHeartbeatSong.value
                        if (nextSong != null) {
                            _nextHeartbeatSong.value = null
                            insertAndPlay(nextSong)
                        } else {
                            // No pre-fetched song available — disable heartbeat mode
                            _isHeartbeatMode.value = false
                        }
                    }
                }
            })
            updatePlayerState(player)
        }, MoreExecutors.directExecutor())
    }

    private fun loadPlayMode() {
        viewModelScope.launch {
            preferencesManager.playModeFlow.collect { mode ->
                if (mode != null) {
                    try {
                        _playMode.value = PlayMode.valueOf(mode)
                        controller?.let { applyPlayModeToPlayer(it, _playMode.value) }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun applyPlayModeToPlayer(player: Player, mode: PlayMode) {
        when (mode) {
            PlayMode.SEQUENCE -> {
                player.repeatMode = Player.REPEAT_MODE_OFF
                player.shuffleModeEnabled = false
            }
            PlayMode.LOOP -> {
                player.repeatMode = Player.REPEAT_MODE_ALL
                player.shuffleModeEnabled = false
            }
            PlayMode.SHUFFLE -> {
                player.repeatMode = Player.REPEAT_MODE_ALL
                player.shuffleModeEnabled = true
            }
            PlayMode.SINGLE_LOOP -> {
                player.repeatMode = Player.REPEAT_MODE_ONE
                player.shuffleModeEnabled = false
            }
        }
    }

    fun togglePlayMode() {
        val newMode = when (_playMode.value) {
            PlayMode.SEQUENCE -> PlayMode.LOOP
            PlayMode.LOOP -> PlayMode.SHUFFLE
            PlayMode.SHUFFLE -> PlayMode.SINGLE_LOOP
            PlayMode.SINGLE_LOOP -> PlayMode.SEQUENCE
        }
        _playMode.value = newMode
        viewModelScope.launch {
            preferencesManager.savePlayMode(newMode.name)
        }
        controller?.let { applyPlayModeToPlayer(it, newMode) }
    }

    private fun updatePlayerState(player: Player) {
        val mediaItem = player.currentMediaItem
        val currentHeadMusic = mediaItem?.toMusic()

        // Update the backing property directly
        _currentMusic.value = currentHeadMusic

        _playerState.value = _playerState.value.copy(
            isPlaying = player.isPlaying,
            currentPosition = player.currentPosition,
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
                delay(100) 
            }
        }
    }

    /**
     * Insert song after current playing and play it immediately
     */
    fun insertAndPlay(music: Music) {
        val player = controller ?: return
        
        viewModelScope.launch {
            val newItem = music.toPlayQueueEntity()
            
            // Check if already in queue
            // Ideally we should just move it, but for simplicity we treat logic based on task
            // "相当于点击后列表增加了一首歌曲" -> We just update database
            
            val currentIndex = player.currentMediaItemIndex
            
            // Update DB
            playQueueDao.insertAfterCurrent(newItem)
            
            // Update Player
            val mediaItem = music.toMediaItem()
            
            // If play queue was empty, simply set it
            if (player.mediaItemCount == 0) {
                player.setMediaItem(mediaItem)
            } else {
                // Determine insertion index
                // Note: If shuffle is on, indices are mapped. We insert in the 'logical' list (timeline).
                // But for simplicity with 'insert after current playing', we insert at currentIndex + 1
                val insertIndex = if (currentIndex < player.mediaItemCount) currentIndex + 1 else player.mediaItemCount
                player.addMediaItem(insertIndex, mediaItem)
                
                // Play the inserted item
                player.seekTo(insertIndex, 0)
            }
            
            player.prepare()
            player.play()
        }
    }

    /**
     * Add song to the end of the queue
     * Returns true if added, false if already exists
     */
    fun addToQueue(music: Music): Boolean {
        val player = controller ?: return false
        
        // Check if exists in current queue (Room)
        // Since playQueue is a flow, we can check the current value if we collected it,
        // or query DAO. Querying DAO is safer for single source of truth, but we need synchronous result?
        // Actually we can check player or local list.
        // Let's use player to check existence for consistency with playback logic
        for (i in 0 until player.mediaItemCount) {
             val itemMid = player.getMediaItemAt(i).mediaMetadata.extras?.getInt("mid")
             if (itemMid == music.mid) {
                 return false // Already exists
             }
        }
        
        viewModelScope.launch {
            // Get max sort order
            val maxOrder = playQueueDao.getMaxSortOrder() ?: -1
            val newItem = music.toPlayQueueEntity(sortOrder = maxOrder + 1)
            
            // Add to DB
            playQueueDao.insert(newItem)
            
            // Add to Player
            player.addMediaItem(music.toMediaItem())
        }
        return true
    }

    /**
     * Replace the entire playlist
     */
    fun replacePlaylist(playlist: List<Music>) {
        val player = controller ?: return
        
        viewModelScope.launch {
            val entities = playlist.mapIndexed { index, music ->
                music.toPlayQueueEntity(sortOrder = index, isPlaying = index == 0)
            }
            
            // Update DB
            playQueueDao.replaceQueue(entities)
            
            // Update Player
            val mediaItems = playlist.map { it.toMediaItem() }
            player.setMediaItems(mediaItems)
            player.prepare()
            player.play()
        }
    }

    fun removeSongFromQueue(entity: PlayQueueEntity) {
        val player = controller ?: return
        viewModelScope.launch {
            playQueueDao.deleteByMid(entity.mid)
            
            // Sync with Player
            // We need to find the index in Player timeline
            for (i in 0 until player.mediaItemCount) {
                val itemMid = player.getMediaItemAt(i).mediaMetadata.extras?.getInt("mid")
                if (itemMid == entity.mid) {
                    player.removeMediaItem(i)
                    break
                }
            }
        }
    }

    fun reorderQueue(fromMid: Int, toMid: Int) {
        val player = controller ?: return
        viewModelScope.launch {
            playQueueDao.reorderItems(fromMid, toMid)
            
            // Sync with Player
            var fromIndex = -1
            var toIndex = -1
            
            for (i in 0 until player.mediaItemCount) {
                val mid = player.getMediaItemAt(i).mediaMetadata.extras?.getInt("mid")
                if (mid == fromMid) fromIndex = i
                if (mid == toMid) toIndex = i
            }
            
            if (fromIndex != -1 && toIndex != -1) {
                player.moveMediaItem(fromIndex, toIndex)
            }
        }
    }

    // --- Media Control Wrappers ---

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
    
    fun skipToItem(mid: Int) {
        val player = controller ?: return
        for (i in 0 until player.mediaItemCount) {
             val itemMid = player.getMediaItemAt(i).mediaMetadata.extras?.getInt("mid")
             if (itemMid == mid) {
                 player.seekTo(i, 0)
                 player.play()
                 return
             }
        }
    }
    
    fun getCoverUrl(music: Music): String? {
         return music.coverUrl?.let { 
             if (it.startsWith("http")) it else Constants.BASE_URL + it 
         }
    }

    /**
     * Save the current song's play duration to recent_play.
     * Called on song transition and onCleared (App exit).
     */
    private fun saveCurrentSongHistory() {
        val mid = currentSongMid ?: return
        val title = currentSongTitle ?: return
        val artist = currentSongArtist ?: return
        val playDuration = System.currentTimeMillis() - currentSongStartTime
        
        viewModelScope.launch {
            recentPlayDao.insertOrUpdate(
                RecentPlayEntity(
                    mid = mid,
                    title = title,
                    artist = artist,
                    playedAt = System.currentTimeMillis(),
                    playDuration = playDuration
                )
            )
        }
    }

    override fun onCleared() {
        // Flush current song's play record before ViewModel is destroyed
        saveCurrentSongHistory()
        super.onCleared()
        controllerFuture?.let { MediaController.releaseFuture(it) }
    }

    // --- Mappers ---

    private fun setPlayerQueue(player: Player, queue: List<PlayQueueEntity>) {
        val mediaItems = queue.map { it.toMediaItem() }
        player.setMediaItems(mediaItems)
        player.prepare()
    }

    private fun PlayQueueEntity.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setExtras(android.os.Bundle().apply {
                putInt("mid", mid)
                putString("coverUrl", coverUri)
                val finalLyricUrl = lyricUri?.let {
                    if (it.startsWith("http") || it.startsWith("file") || it.startsWith("/")) it else Constants.BASE_URL + it
                }
                putString("lyricUrl", finalLyricUrl)
            })
            .build()

        // Handle local vs remote URI
        val uri = if (fileUri.startsWith("/")) "file://$fileUri" else Constants.BASE_URL + fileUri
        
        return MediaItem.Builder()
            .setUri(uri)
            .setMediaMetadata(metadata)
            .build()
    }
    
    // Helper used for Music -> MediaItem logic
    private fun Music.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setExtras(android.os.Bundle().apply {
                putInt("mid", mid)
                putString("coverUrl", coverUrl)
                val finalLyricUrl = lyricUrl?.let {
                    if (it.startsWith("http") || it.startsWith("file") || it.startsWith("/")) it else Constants.BASE_URL + it
                }
                putString("lyricUrl", finalLyricUrl)
            })
            .build()

        return MediaItem.Builder()
            .setUri(Constants.BASE_URL + fileUrl)
            .setMediaMetadata(metadata)
            .build()
    }

    private fun MediaItem.toMusic(): Music {
        val extras = mediaMetadata.extras
        return Music(
            mid = extras?.getInt("mid") ?: 0,
            title = mediaMetadata.title.toString(),
            artist = mediaMetadata.artist.toString(),
            album = null,
            duration = 0, // Not available directly in metadata usually
            fileUrl = "", 
            coverUrl = extras?.getString("coverUrl"),
            lyricUrl = extras?.getString("lyricUrl"),
            playCount = 0,
            createTime = null,
            updateTime = null
        )
    }
    
    private fun Music.toPlayQueueEntity(sortOrder: Int = 0, isPlaying: Boolean = false): PlayQueueEntity {
        return PlayQueueEntity(
            mid = mid,
            title = title,
            artist = artist,
            coverUri = coverUrl,
            fileUri = fileUrl,
            lyricUri = lyricUrl,
            duration = (duration ?: 0) * 1000L,
            sortOrder = sortOrder,
            isPlaying = isPlaying
        )
    }

    // --- Heartbeat Mode ---

    /**
     * Toggle heartbeat mode off only.
     * To start heartbeat mode, use startHeartbeatWithSong() from NavGraph.
     */
    fun disableHeartbeatMode() {
        _isHeartbeatMode.value = false
        _nextHeartbeatSong.value = null
    }

    /**
     * Start heartbeat mode with a specific song (the current recommendation).
     * Called by NavGraph which reads the song from RecommendationViewModel.
     * 
     * Flow: clear queue → play given song → heartbeat flag on → wait for pre-fetch
     */
    fun startHeartbeatWithSong(music: Music) {
        viewModelScope.launch {
            _isHeartbeatMode.value = true
            _nextHeartbeatSong.value = null
            insertAndPlay(music)
        }
    }
}


data class PlayerState(
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val currentHeadMusic: Music? = null
)
