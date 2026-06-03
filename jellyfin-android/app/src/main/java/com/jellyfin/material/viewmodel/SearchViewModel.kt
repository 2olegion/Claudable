package com.jellyfin.material.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellyfin.material.api.models.MediaItem
import com.jellyfin.material.repository.JellyfinRepository
import com.jellyfin.material.repository.Result
import com.jellyfin.material.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
@OptIn(FlowPreview::class)
class SearchViewModel @Inject constructor(
    private val repository: JellyfinRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val serverUrl get() = sessionManager.serverUrl

    val results: StateFlow<List<MediaItem>> = _query
        .debounce(400)
        .distinctUntilChanged()
        .filter { it.length >= 2 }
        .flatMapLatest { _ ->
            flow {
                val userId = sessionManager.userId.first() ?: run { emit(emptyList()); return@flow }
                val result = repository.getItems(
                    userId,
                    includeTypes = "Movie,Series,Episode",
                    sortBy = "SortName",
                    recursive = true,
                    limit = 40
                )
                emit((result as? Result.Success)?.data?.items ?: emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun search(query: String) { _query.value = query }
}
