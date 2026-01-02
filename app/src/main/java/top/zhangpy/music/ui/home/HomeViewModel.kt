package top.zhangpy.music.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.repository.MusicRepository
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val musicList: List<Music> = emptyList(),
    val error: String? = null,
    val currentPage: Int = 1,
    val hasMore: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadMusicList()
    }

    fun loadMusicList(refresh: Boolean = false) {
        if (refresh) {
            _uiState.value = _uiState.value.copy(
                isRefreshing = true,
                currentPage = 1
            )
        } else {
            _uiState.value = _uiState.value.copy(isLoading = true)
        }

        viewModelScope.launch {
            val result = musicRepository.getMusicList(page = 1)
            
            result.fold(
                onSuccess = { musicList ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        musicList = musicList,
                        error = null,
                        currentPage = 1,
                        hasMore = musicList.size >= 20
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = exception.message ?: "加载失败"
                    )
                }
            )
        }
    }

    fun loadMore() {
        if (_uiState.value.isLoading || !_uiState.value.hasMore) return

        val nextPage = _uiState.value.currentPage + 1
        
        viewModelScope.launch {
            val result = musicRepository.getMusicList(page = nextPage)
            
            result.fold(
                onSuccess = { newMusic ->
                    _uiState.value = _uiState.value.copy(
                        musicList = _uiState.value.musicList + newMusic,
                        currentPage = nextPage,
                        hasMore = newMusic.size >= 20
                    )
                },
                onFailure = { /* Silently fail for load more */ }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
