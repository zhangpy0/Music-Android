package top.zhangpy.music.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import top.zhangpy.music.data.local.entity.SearchHistoryEntity
import top.zhangpy.music.data.model.Music
import top.zhangpy.music.data.model.SearchResultItem
import top.zhangpy.music.data.repository.MusicRepository
import top.zhangpy.music.data.repository.RecommendationRepository
import javax.inject.Inject

/**
 * Search mode enum for switching between normal and smart search
 */
enum class SearchMode {
    NORMAL,  // Traditional keyword search
    SMART    // Natural language AI-powered search
}

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Music> = emptyList(),
    val history: List<SearchHistoryEntity> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false,
    // Smart search specific state
    val searchMode: SearchMode = SearchMode.NORMAL,
    val isSmartSearchLoading: Boolean = false,
    val smartSearchResults: List<SearchResultItem> = emptyList(),
    val smartSearchError: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val recommendationRepository: RecommendationRepository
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
                    // Only auto-search for normal mode
                    if (_uiState.value.searchMode == SearchMode.NORMAL) {
                        performSearch(query)
                    }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
        _searchQuery.value = query
    }

    /**
     * Switch between normal and smart search modes
     */
    fun setSearchMode(mode: SearchMode) {
        _uiState.value = _uiState.value.copy(
            searchMode = mode,
            // Clear results when switching modes
            results = emptyList(),
            smartSearchResults = emptyList(),
            error = null,
            smartSearchError = null,
            hasSearched = false
        )
    }

    fun search(query: String = _uiState.value.query) {
        if (query.isBlank()) return
        
        when (_uiState.value.searchMode) {
            SearchMode.NORMAL -> performSearch(query)
            SearchMode.SMART -> performSmartSearch(query)
        }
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

    /**
     * Perform smart (natural language) search using AI service.
     * Note: This may take several seconds due to LLM processing.
     */
    private fun performSmartSearch(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSmartSearchLoading = true,
                smartSearchError = null
            )

            // Save smart search history
            musicRepository.saveSmartSearchHistory(query)

            val result = recommendationRepository.naturalSearch(query)

            result.fold(
                onSuccess = { response ->
                    _uiState.value = _uiState.value.copy(
                        isSmartSearchLoading = false,
                        smartSearchResults = response.results,
                        // Also populate normal results for compatibility
                        results = response.results.map { it.music },
                        hasSearched = true
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isSmartSearchLoading = false,
                        smartSearchError = exception.message ?: "智能搜索失败",
                        hasSearched = true
                    )
                }
            )
        }
    }

    fun searchFromHistory(keyword: String, isSmartSearch: Boolean = false) {
        if (isSmartSearch) {
            _uiState.value = _uiState.value.copy(query = keyword, searchMode = SearchMode.SMART)
        } else {
            _uiState.value = _uiState.value.copy(query = keyword, searchMode = SearchMode.NORMAL)
        }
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
        _uiState.value = SearchUiState(
            history = _uiState.value.history,
            searchMode = _uiState.value.searchMode
        )
    }
}

