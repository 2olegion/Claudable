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

data class DetailUiState(
    val isLoading: Boolean = false,
    val item: MediaItem? = null,
    val seasons: List<MediaItem> = emptyList(),
    val episodes: List<MediaItem> = emptyList(),
    val selectedSeasonId: String? = null,
    val error: String? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: JellyfinRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val itemId: String = savedStateHandle["itemId"] ?: ""

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    val serverUrl get() = sessionManager.serverUrl

    init { loadDetail() }

    private fun loadDetail() {
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: return@launch
            _uiState.update { it.copy(isLoading = true) }

            when (val result = repository.getItem(userId, itemId)) {
                is Result.Success -> {
                    val item = result.data
                    _uiState.update { it.copy(isLoading = false, item = item) }
                    if (item.type == "Series") loadSeasons(item.id, userId)
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    private fun loadSeasons(seriesId: String, userId: String) {
        viewModelScope.launch {
            when (val result = repository.getSeasons(seriesId, userId)) {
                is Result.Success -> {
                    val seasons = result.data
                    val firstSeason = seasons.firstOrNull()
                    _uiState.update { it.copy(seasons = seasons, selectedSeasonId = firstSeason?.id) }
                    firstSeason?.let { loadEpisodes(seriesId, userId, it.id) }
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun selectSeason(seasonId: String) {
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: return@launch
            val seriesId = _uiState.value.item?.id ?: return@launch
            _uiState.update { it.copy(selectedSeasonId = seasonId) }
            loadEpisodes(seriesId, userId, seasonId)
        }
    }

    private fun loadEpisodes(seriesId: String, userId: String, seasonId: String) {
        viewModelScope.launch {
            when (val result = repository.getEpisodes(seriesId, userId, seasonId)) {
                is Result.Success -> _uiState.update { it.copy(episodes = result.data) }
                is Result.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun toggleFavorite() {
        val item = _uiState.value.item ?: return
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: return@launch
            val isFav = item.userData?.isFavorite == true
            when (val result = repository.toggleFavorite(userId, item.id, !isFav)) {
                is Result.Success -> {
                    val updatedItem = item.copy(userData = result.data)
                    _uiState.update { it.copy(item = updatedItem) }
                }
                is Result.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
