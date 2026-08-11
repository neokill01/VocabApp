package com.vocabapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vocabapp.data.local.TokenManager
import com.vocabapp.data.model.User
import com.vocabapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val codeSent: Boolean = false,
    val countdown: Int = 0,
    // "phone" or "email"
    val loginMode: String = "phone",
)

@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val tokenManager: TokenManager,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(AuthUiState())
        val uiState: StateFlow<AuthUiState> = _uiState

        init {
            checkLoginStatus()
        }

        private fun checkLoginStatus() {
            viewModelScope.launch {
                val token = tokenManager.token.firstOrNull()
                _uiState.value = _uiState.value.copy(isLoggedIn = token != null)
            }
        }

        fun login(
            email: String,
            password: String,
        ) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.login(email, password)
                result.fold(
                    onSuccess = { response ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = response.user,
                            )
                    },
                    onFailure = { e ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                error = e.message ?: "登录失败",
                            )
                    },
                )
            }
        }

        fun register(
            username: String,
            email: String,
            password: String,
        ) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.register(username, email, password)
                result.fold(
                    onSuccess = { response ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = response.user,
                            )
                    },
                    onFailure = { e ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                error = e.message ?: "注册失败",
                            )
                    },
                )
            }
        }

        fun logout() {
            viewModelScope.launch {
                authRepository.logout()
                _uiState.value = AuthUiState(isLoggedIn = false)
            }
        }

        fun sendCode(phone: String) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.sendCode(phone)
                result.fold(
                    onSuccess = {
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                codeSent = true,
                                countdown = 60,
                            )
                        // 启动倒计时
                        startCountdown()
                    },
                    onFailure = { e ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                error = e.message ?: "发送验证码失败",
                            )
                    },
                )
            }
        }

        private fun startCountdown() {
            viewModelScope.launch {
                while (_uiState.value.countdown > 0) {
                    delay(1000)
                    _uiState.value =
                        _uiState.value.copy(
                            countdown = _uiState.value.countdown - 1,
                        )
                }
            }
        }

        fun phoneLogin(
            phone: String,
            code: String,
        ) {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val result = authRepository.phoneLogin(phone, code)
                result.fold(
                    onSuccess = { response ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = response.user,
                            )
                    },
                    onFailure = { e ->
                        _uiState.value =
                            _uiState.value.copy(
                                isLoading = false,
                                error = e.message ?: "登录失败",
                            )
                    },
                )
            }
        }

        fun switchLoginMode(mode: String) {
            _uiState.value =
                _uiState.value.copy(
                    loginMode = mode,
                    error = null,
                    codeSent = false,
                    countdown = 0,
                )
        }

        fun clearError() {
            _uiState.value = _uiState.value.copy(error = null)
        }
    }
