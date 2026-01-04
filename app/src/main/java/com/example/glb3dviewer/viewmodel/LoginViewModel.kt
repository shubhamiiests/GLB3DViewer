package com.example.glb3dviewer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.glb3dviewer.data.auth.AuthRepository
import com.example.glb3dviewer.domain.AuthRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val role: AuthRole? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state
    fun updateUsername(v: String) = _state.value.let { _state.value = it.copy(username = v, error = null) }
    fun updatePassword(v: String) = _state.value.let { _state.value = it.copy(password = v, error = null) }

    fun login() {
        val s = _state.value
        if (s.username.isBlank() || s.password.isBlank()) {
            _state.value = s.copy(error = "Enter username + password")
            return
        }

        viewModelScope.launch {
            _state.value = s.copy(isLoading = true, error = null, role = null)
            val role = authRepository.login(s.username, s.password)
            _state.value = if (role != null) {
                s.copy(isLoading = false, role = role, error = null)
            } else {
                s.copy(isLoading = false, role = null, error = "Invalid credentials")
            }
        }
    }
    fun consumeNavigation() {
        _state.value = _state.value.copy(role = null)
    }
}