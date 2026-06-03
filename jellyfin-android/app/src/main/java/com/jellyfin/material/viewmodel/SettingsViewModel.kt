package com.jellyfin.material.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellyfin.material.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    val userName = sessionManager.userName
    val serverName = sessionManager.serverUrl

    fun signOut() {
        viewModelScope.launch { sessionManager.clearSession() }
    }
}
