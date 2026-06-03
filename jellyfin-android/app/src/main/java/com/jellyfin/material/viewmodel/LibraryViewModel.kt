package com.jellyfin.material.viewmodel

import androidx.lifecycle.SavedStateHandle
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

data class LibraryUiState(
    val isLoading: Boolean = false,
    val items: List<MediaItem> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: JellyfinRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val parentId: String? = savedStateHandle["parentId"]
    private val includeTypes: String? = savedStateHandle["includeTypes"]

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    val serverUrl get() = sessionManager.serverUrl

    init { loadItems() }

    fun refresh() = loadItems()

    private fun loadItems() {
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: return@launch
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.getItems(userId, parentId, includeTypes, recursive = true)) {
                is Result.Success -> _uiState.update { it.copy(isLoading = false, items = result.data.items) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
