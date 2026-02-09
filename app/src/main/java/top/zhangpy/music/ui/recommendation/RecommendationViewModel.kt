package top.zhangpy.music.ui.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import top.zhangpy.music.data.model.RecommendationResponse
import top.zhangpy.music.data.repository.RecommendationRepository
import javax.inject.Inject

/**
 * ViewModel for recommendation floating window and heartbeat mode.
 */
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

    /**
     * Fetch recommendation based on recent play history.
     * Called periodically during playback.
     */
    fun fetchRecommendation() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = recommendationRepository.getDailyRecommendation()

            result.fold(
                onSuccess = { response ->
                    _recommendation.value = response
                    _isLoading.value = false
                    _isVisible.value = true
                },
                onFailure = { exception ->
                    _error.value = exception.message ?: "获取推荐失败"
                    _isLoading.value = false
                    _isVisible.value = false
                }
            )
        }
    }

    /**
     * Toggle floating window visibility
     */
    fun toggleVisibility() {
        _isVisible.value = !_isVisible.value
    }

    /**
     * Show the floating window
     */
    fun show() {
        _isVisible.value = true
    }

    /**
     * Hide the floating window
     */
    fun hide() {
        _isVisible.value = false
    }

    /**
     * Toggle expanded/collapsed state
     */
    fun toggleExpanded() {
        _isExpanded.value = !_isExpanded.value
    }

    /**
     * Dismiss the current recommendation
     */
    fun dismiss() {
        _recommendation.value = null
        _isVisible.value = false
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _error.value = null
    }
}
