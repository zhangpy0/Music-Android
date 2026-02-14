package top.zhangpy.music.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import top.zhangpy.music.data.model.User
import top.zhangpy.music.data.preferences.PreferencesManager
import top.zhangpy.music.data.repository.UserRepository
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val isLoggedOut: Boolean = false,
    val baseUrl: String = ""
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
        viewModelScope.launch {
            preferencesManager.baseUrlFlow.collect { url ->
                _uiState.value = _uiState.value.copy(
                    baseUrl = url ?: top.zhangpy.music.util.Constants.BASE_URL
                )
            }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val result = userRepository.getProfile()

            result.fold(
                onSuccess = { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        user = user
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
            )
        }
    }

    /**
     * Upload new avatar image
     */
    fun uploadAvatar(avatarUri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true)

            val result = userRepository.uploadAvatar(avatarUri)

            result.fold(
                onSuccess = { _ ->
                    _uiState.value = _uiState.value.copy(isUploading = false)
                    // Refresh profile to get updated avatar URL
                    loadProfile()
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        error = exception.message
                    )
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
            _uiState.value = _uiState.value.copy(isLoggedOut = true)
        }
    }

    fun updateBaseUrl(url: String) {
        viewModelScope.launch {
            preferencesManager.saveBaseUrl(url)
        }
    }

    fun updateNickname(nickname: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = userRepository.updateNickname(nickname)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    loadProfile() // Refresh UI
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
            )
        }
    }

    fun validateBaseUrl(url: String) = top.zhangpy.music.util.InputValidator.validateBaseUrl(url)
}

