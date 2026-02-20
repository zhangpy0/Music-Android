package top.zhangpy.music.ui.playlist

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.model.Playlist
import top.zhangpy.music.data.repository.PlaylistRepository
import javax.inject.Inject

data class PlaylistUiState(
    val isLoading: Boolean = false,
    val playlists: List<Playlist> = emptyList(),
    val error: String? = null
)

data class PlaylistDetailUiState(
    val isLoading: Boolean = false,
    val playlist: Playlist? = null,
    val songs: List<Music> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class PlaylistViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaylistUiState())
    val uiState: StateFlow<PlaylistUiState> = _uiState.asStateFlow()

    private val _detailState = MutableStateFlow(PlaylistDetailUiState())
    val detailState: StateFlow<PlaylistDetailUiState> = _detailState.asStateFlow()

    init {
        loadPlaylists()
    }

    fun loadPlaylists() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = playlistRepository.getMyPlaylists()

            result.fold(
                onSuccess = { playlists ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        playlists = playlists
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "加载失败"
                    )
                }
            )
        }
    }

    fun loadPlaylistDetail(pid: Int) {
        viewModelScope.launch {
            _detailState.value = _detailState.value.copy(isLoading = true, error = null)

            val result = playlistRepository.getPlaylistDetail(pid)

            result.fold(
                onSuccess = { detail ->
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        playlist = detail.playlist,
                        songs = detail.songs
                    )
                },
                onFailure = { exception ->
                    _detailState.value = _detailState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "加载失败"
                    )
                }
            )
        }
    }

    /**
     * Create playlist with optional cover image
     */
    fun createPlaylist(name: String, description: String?, coverUri: Uri? = null) {
        viewModelScope.launch {
            val result = playlistRepository.createPlaylist(name, description, coverUri)
            result.onSuccess {
                loadPlaylists() // Refresh list
            }
        }
    }

    fun deletePlaylist(pid: Int) {
        viewModelScope.launch {
            val result = playlistRepository.deletePlaylist(pid)
            result.onSuccess {
                loadPlaylists() // Refresh list
            }
        }
    }

    fun removeSongFromPlaylist(pid: Int, mid: Int) {
        viewModelScope.launch {
            val result = playlistRepository.removeSongFromPlaylist(pid, mid)
            result.onSuccess {
                loadPlaylistDetail(pid) // Refresh detail
            }
        }
    }

    /**
     * Add song to playlist
     * @return Result indicating success or failure with message
     */
    fun addSongToPlaylist(pid: Int, mid: Int, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = playlistRepository.addSongToPlaylist(pid, mid)
            result.fold(
                onSuccess = {
                    loadPlaylists() // Refresh list to update song count in UI
                    onResult(true, "已添加到歌单")
                },
                onFailure = { exception ->
                    onResult(false, exception.message ?: "添加失败")
                }
            )
        }
    }
}
