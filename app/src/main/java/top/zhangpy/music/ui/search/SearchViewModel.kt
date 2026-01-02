package top.zhangpy.music.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import top.zhangpy.music.data.local.entity.SearchHistoryEntity
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.repository.MusicRepository
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Music> = emptyList(),
    val history: List<SearchHistoryEntity> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        // Load search history
        viewModelScope.launch {
            musicRepository.recentSearches.collect { history ->
                _uiState.value = _uiState.value.copy(history = history)
            }
        }

        // Setup debounced search
        setupDebouncedSearch()
    }

    @OptIn(FlowPreview::class)
    private fun setupDebouncedSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .filter { it.isNotBlank() }
                .distinctUntilChanged()
                .collect { query ->
                    performSearch(query)
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        _searchQuery.value = query
    }

    fun search(query: String = _uiState.value.query) {
        if (query.isBlank()) return
        performSearch(query)
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = musicRepository.searchMusic(query)

            result.fold(
                onSuccess = { musicList ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        results = musicList,
                        hasSearched = true
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "搜索失败",
                        hasSearched = true
                    )
                }
            )
        }
    }

    fun searchFromHistory(keyword: String) {
        _uiState.value = _uiState.value.copy(query = keyword)
        search(keyword)
    }

    fun clearHistory() {
        viewModelScope.launch {
            musicRepository.clearSearchHistory()
        }
    }

    fun deleteHistoryItem(keyword: String) {
        viewModelScope.launch {
            musicRepository.deleteSearchHistoryItem(keyword)
        }
    }

    fun clearSearch() {
        _uiState.value = SearchUiState(history = _uiState.value.history)
    }
}
