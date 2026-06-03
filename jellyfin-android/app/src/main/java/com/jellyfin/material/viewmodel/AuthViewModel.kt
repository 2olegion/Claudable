package com.jellyfin.material.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellyfin.material.repository.JellyfinRepository
import com.jellyfin.material.repository.Result
import com.jellyfin.material.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val serverConnected: Boolean = false,
    val serverName: String? = null,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: JellyfinRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn = sessionManager.isLoggedIn

    private var currentServerUrl: String = ""

    fun checkServer(url: String) {
        val normalizedUrl = if (url.startsWith("http")) url else "http://$url"
        currentServerUrl = normalizedUrl
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val tempApi = com.jellyfin.material.api.ApiClient.create(normalizedUrl)
                val response = tempApi.getPublicServerInfo()
                if (response.isSuccessful) {
                    val info = response.body()!!
                    _uiState.update { it.copy(isLoading = false, serverConnected = true, serverName = info.name) }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "Cannot connect to server") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Connection failed: ${e.message}") }
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.authenticate(currentServerUrl, username, password)) {
                is Result.Success -> {
                    sessionManager.saveSession(
                        serverUrl = currentServerUrl,
                        token = result.data.accessToken,
                        userId = result.data.user.id,
                        userName = result.data.user.name,
                        serverName = _uiState.value.serverName ?: "Jellyfin"
                    )
                    _uiState.update { it.copy(isLoading = false) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
