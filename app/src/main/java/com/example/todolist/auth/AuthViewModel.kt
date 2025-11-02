package com.example.todolist.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AuthMode { SignIn, SignUp }

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val mode: AuthMode = AuthMode.SignIn
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = LocalAuthRepository(app.applicationContext)

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = repo.isLoggedIn.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )

    fun updateEmail(t: String) { _ui.update { it.copy(email = t, error = null) } }
    fun updatePassword(t: String) { _ui.update { it.copy(password = t, error = null) } }
    fun toggleMode() { _ui.update { it.copy(mode = if (it.mode==AuthMode.SignIn) AuthMode.SignUp else AuthMode.SignIn, error = null) } }

    fun submit() = viewModelScope.launch {
        val s = _ui.value
        if (s.email.isBlank() || s.password.length < 6) {
            _ui.update { it.copy(error = "Email hợp lệ và mật khẩu ≥ 6 kí tự") }
            return@launch
        }
        _ui.update { it.copy(isLoading = true, error = null) }
        try {
            if (s.mode == AuthMode.SignIn) repo.signIn(s.email, s.password)
            else repo.signUp(s.email, s.password)
        } catch (e: Exception) {
            _ui.update { it.copy(error = e.message ?: "Đã có lỗi") }
        } finally {
            _ui.update { it.copy(isLoading = false) }
        }
    }

    fun signOut() = viewModelScope.launch { repo.signOut() }
}
