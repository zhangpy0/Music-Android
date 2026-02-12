package top.zhangpy.music.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.zhangpy.music.data.preferences.PreferencesManager
import top.zhangpy.music.data.repository.UserRepository
import javax.inject.Inject

sealed class SplashState {
    object Loading : SplashState()
    object NavigateToHome : SplashState()
    object NavigateToLogin : SplashState()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Loading)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkLoginState()
    }

    private fun checkLoginState() {
        viewModelScope.launch {
            // Add a small delay for better UX (so splash doesn't flash too quickly)
            val startTime = System.currentTimeMillis()
            
            val isLoggedIn = preferencesManager.isLoggedInFlow.first()
            
            if (isLoggedIn) {
                // Token exists, check if user profile is loadable (or just trust token)
                // We'll trust token for now, or could try getProfile()
                 _state.value = SplashState.NavigateToHome
            } else {
                // No token, try auto-login with credentials
                val result = userRepository.autoLogin()
                if (result.isSuccess) {
                    _state.value = SplashState.NavigateToHome
                } else {
                    _state.value = SplashState.NavigateToLogin
                }
            }
            
            // Ensure splash shows for at least 1 second
            val endTime = System.currentTimeMillis()
            val diff = endTime - startTime
            if (diff < 1000) {
                delay(1000 - diff)
            }
        }
    }
}
