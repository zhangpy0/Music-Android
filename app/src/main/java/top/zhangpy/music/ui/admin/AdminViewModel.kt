package top.zhangpy.music.ui.admin

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import top.zhangpy.music.data.repository.AdminRepository
import javax.inject.Inject

data class AdminUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }

    fun banUser(uid: Int) {
        viewModelScope.launch {
            adminRepository.banUser(uid)
                .onStart { _uiState.value = _uiState.value.copy(isLoading = true, error = null, successMessage = null) }
                .catch { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to ban user: ${e.message}")
                }
                .collect { result ->
                    if (result.isSuccess) {
                        _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "User banned successfully")
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
                    }
                }
        }
    }

    fun deleteMusic(mid: Int) {
        viewModelScope.launch {
            adminRepository.deleteMusic(mid)
                .onStart { _uiState.value = _uiState.value.copy(isLoading = true, error = null, successMessage = null) }
                .catch { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to delete music: ${e.message}")
                }
                .collect { result ->
                    if (result.isSuccess) {
                        _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Music deleted successfully")
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
                    }
                }
        }
    }

    fun uploadMusic(
        title: String,
        artist: String,
        album: String?,
        fileUri: Uri,
        coverUri: Uri?,
        lyricUri: Uri?
    ) {
        viewModelScope.launch {
            adminRepository.uploadMusic(title, artist, album, fileUri, coverUri, lyricUri)
                .onStart { _uiState.value = _uiState.value.copy(isLoading = true, error = null, successMessage = null) }
                .catch { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to upload music: ${e.message}")
                }
                .collect { result ->
                    if (result.isSuccess) {
                        _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Music uploaded successfully")
                    } else {
                        _uiState.value = _uiState.value.copy(isLoading = false, error = result.exceptionOrNull()?.message)
                    }
                }
        }
    }
}
