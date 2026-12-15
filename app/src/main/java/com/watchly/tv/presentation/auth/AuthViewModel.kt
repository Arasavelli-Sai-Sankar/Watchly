
package com.watchly.tv.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.watchly.tv.data.remote.ApiClient
import com.watchly.tv.data.remote.AuthResponse
import com.watchly.tv.data.remote.LoginRequest
import com.watchly.tv.data.remote.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val authResponse: AuthResponse? = null,
    val sessionChecked: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state = _state.asStateFlow()

    fun checkSession(token: String?) {
        if (token.isNullOrBlank()) {
            _state.value = AuthUiState(sessionChecked = true)
        } else {
            restoreSession(token)
        }
    }

    fun restoreSession(token: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            try {
                val response = ApiClient.authApi.getCurrentUser(
                    "Bearer $token"
                )

                if (response.isSuccessful) {
                    _state.value = AuthUiState(
                        authResponse = response.body()?.copy(token = token),
                        sessionChecked = true
                    )
                } else if (
                    response.code() == 401 ||
                    response.code() == 403
                ) {
                    _state.value = AuthUiState(
                        errorMessage = "Session expired. Please log in again.",
                        sessionChecked = true
                    )
                } else {
                    _state.value = AuthUiState(
                        errorMessage = "Unable to verify your session. Please check your connection.",
                        sessionChecked = true
                    )
                }
            } catch (e: Exception) {
                _state.value = AuthUiState(
                    errorMessage = "Unable to verify your session. Please check your connection.",
                    sessionChecked = true
                )
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            try {
                val response = ApiClient.authApi.login(
                    LoginRequest(email, password)
                )

                if (response.isSuccessful && response.body()?.token != null) {
                    _state.value = AuthUiState(
                        authResponse = response.body(),
                        sessionChecked = true
                    )
                } else {
                    _state.value = AuthUiState(
                        errorMessage = response.body()?.message
                            ?: "Login failed. Please check your details.",
                        sessionChecked = true
                    )
                }
            } catch (e: Exception) {
                _state.value = AuthUiState(
                    errorMessage = e.message ?: "Unable to connect to server.",
                    sessionChecked = true
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            try {
                val response = ApiClient.authApi.register(
                    RegisterRequest(name, email, password)
                )

                if (response.isSuccessful && response.body()?.token != null) {
                    _state.value = AuthUiState(
                        authResponse = response.body(),
                        sessionChecked = true
                    )
                } else {
                    _state.value = AuthUiState(
                        errorMessage = response.body()?.message
                            ?: "Registration failed. Please try again.",
                        sessionChecked = true
                    )
                }
            } catch (e: Exception) {
                _state.value = AuthUiState(
                    errorMessage = e.message ?: "Unable to connect to server.",
                    sessionChecked = true
                )
            }
        }
    }

    fun clearResult() {
        _state.value = AuthUiState()
    }
}
