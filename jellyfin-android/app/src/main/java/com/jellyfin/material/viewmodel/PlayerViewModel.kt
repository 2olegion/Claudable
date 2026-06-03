package com.jellyfin.material.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellyfin.material.repository.JellyfinRepository
import com.jellyfin.material.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val repository: JellyfinRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _streamUrl = MutableStateFlow<String?>(null)
    val streamUrl: StateFlow<String?> = _streamUrl

    private var itemId: String = ""
    private var mediaSourceId: String? = null
    var resumePositionMs: Long = 0L
        private set

    fun init(itemId: String, mediaSourceId: String?) {
        this.itemId = itemId
        this.mediaSourceId = mediaSourceId
        buildStreamUrl()
    }

    private fun buildStreamUrl() {
        viewModelScope.launch {
            val serverUrl = sessionManager.serverUrl.first()?.trimEnd('/') ?: return@launch
            val token = sessionManager.accessToken.first() ?: return@launch
            val userId = sessionManager.userId.first() ?: return@launch

            val result = repository.getItem(userId, itemId)
            if (result is com.jellyfin.material.repository.Result.Success) {
                val item = result.data
                val userData = item.userData
                resumePositionMs = (userData?.positionTicks ?: 0) / 10_000

                val sourceId = mediaSourceId ?: item.mediaSources?.firstOrNull()?.id ?: itemId
                val url = "$serverUrl/Videos/$itemId/stream" +
                    "?MediaSourceId=$sourceId" +
                    "&api_key=$token" +
                    "&static=true"
                _streamUrl.value = url
            }
        }
    }

    fun onPlaybackStarted() {
        viewModelScope.launch {
            repository.reportPlaybackStart(itemId, mediaSourceId)
        }
    }

    fun onPlaybackStopped(positionMs: Long) {
        viewModelScope.launch {
            val positionTicks = positionMs * 10_000
            repository.reportPlaybackStop(itemId, positionTicks, mediaSourceId)
        }
    }
}
