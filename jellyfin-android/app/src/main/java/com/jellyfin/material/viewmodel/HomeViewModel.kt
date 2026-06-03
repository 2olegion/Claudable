package com.jellyfin.material.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellyfin.material.api.models.MediaItem
import com.jellyfin.material.repository.JellyfinRepository
import com.jellyfin.material.repository.Result
import com.jellyfin.material.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val continueWatching: List<MediaItem> = emptyList(),
    val nextUp: List<MediaItem> = emptyList(),
    val latestMovies: List<MediaItem> = emptyList(),
    val latestShows: List<MediaItem> = emptyList(),
    val libraries: List<MediaItem> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: JellyfinRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val serverUrl get() = sessionManager.serverUrl

    init {
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: return@launch
            _uiState.update { it.copy(isLoading = true, error = null) }

            val continueResult = repository.getContinueWatching(userId)
            val latestResult = repository.getLatestMedia(userId)
            val librariesResult = repository.getLibraries(userId)

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    continueWatching = (continueResult as? Result.Success)?.data ?: emptyList(),
                    latestMovies = (latestResult as? Result.Success)?.data?.filter { it.type == "Movie" } ?: emptyList(),
                    latestShows = (latestResult as? Result.Success)?.data?.filter { it.type == "Series" } ?: emptyList(),
                    libraries = (librariesResult as? Result.Success)?.data ?: emptyList(),
                    error = (continueResult as? Result.Error)?.message
                )
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
