package top.zhangpy.music.ui.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import top.zhangpy.music.data.model.RecommendationResponse
import top.zhangpy.music.data.repository.RecommendationRepository
import javax.inject.Inject

/**
 * ViewModel for recommendation floating window.
 * Observes recent play history changes and triggers recommendation fetches.
 * 
 * Design:
 * - recentMidsFlow changes → debounce 2s → distinctUntilChanged → fetch if no request in flight
 * - Exposes recommendation for both floating window display and heartbeat mode pre-fetch
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class RecommendationViewModel @Inject constructor(
    private val recommendationRepository: RecommendationRepository
) : ViewModel() {

    private val _recommendation = MutableStateFlow<RecommendationResponse?>(null)
    val recommendation: StateFlow<RecommendationResponse?> = _recommendation.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private val _isExpanded = MutableStateFlow(true)
    val isExpanded: StateFlow<Boolean> = _isExpanded.asStateFlow()

    /** Prevents concurrent API requests */
    private var isFetching = false

    /** Current playing song mid — injected by NavGraph from PlayerViewModel */
    private var _currentPlayingMid: Int? = null

    /**
     * Called by NavGraph when PlayerViewModel.currentMusic changes.
     * Ensures recommendation request includes current song.
     */
    fun setCurrentPlayingMid(mid: Int?) {
        _currentPlayingMid = mid
    }

    init {
        observeRecentPlayChanges()
    }

    /**
     * Observe recent play history changes.
     * When the recent_play table changes (debounced 2s to avoid spam),
     * trigger a new recommendation fetch.
     * 
     * debounce(2000): User may play/skip multiple songs rapidly — wait for stability
     * isFetching guard: Prevents concurrent API requests (see fetchRecommendation)
     * 
     * NOTE: We deliberately do NOT use distinctUntilChanged here.
     * Reason: If user loops the same songs (A→B→C→A→B→C), the mid list
     * repeats after each cycle ([C,B,A] → [A,C,B] → [B,A,C] → [C,B,A]...),
     * and distinctUntilChanged would block all re-recommendations after the
     * first full cycle. Room Flow re-emits on any table write, and debounce
     * + isFetching are sufficient to prevent API spam.
     */
    private fun observeRecentPlayChanges() {
        viewModelScope.launch {
            recommendationRepository.recentMidsFlow
                .debounce(2000L)
                .collect { mids ->
                    if (mids.isNotEmpty()) {
                        fetchRecommendation()
                    }
                }
        }
    }

    /**
     * Fetch recommendation based on recent play history.
     * Guarded by isFetching to prevent concurrent requests (API is slow ~2-5s).
     */
    fun fetchRecommendation() {
        if (isFetching) return
        
        viewModelScope.launch {
            isFetching = true
            _isLoading.value = true
            _error.value = null

            val result = recommendationRepository.getDailyRecommendation(
                currentPlayingMid = _currentPlayingMid
            )

            result.fold(
                onSuccess = { response ->
                    _recommendation.value = response
                    _isVisible.value = true
                    _isLoading.value = false
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "获取推荐失败"
                    _isLoading.value = false
                    // Don't hide window on error — show error state instead
                }
            )
            isFetching = false
        }
    }

    fun show() {
        _isVisible.value = true
    }

    fun hide() {
        _isVisible.value = false
    }

    fun toggleExpanded() {
        _isExpanded.value = !_isExpanded.value
    }

    /**
     * Dismiss: clear recommendation and hide
     */
    fun dismiss() {
        _recommendation.value = null
        _isVisible.value = false
    }

    fun clearError() {
        _error.value = null
    }
}
