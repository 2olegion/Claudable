package com.jellyfin.material.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jellyfin_session")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_SERVER_URL = stringPreferencesKey("server_url")
        val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_SERVER_NAME = stringPreferencesKey("server_name")
    }

    val serverUrl: Flow<String?> = context.dataStore.data.map { it[KEY_SERVER_URL] }
    val accessToken: Flow<String?> = context.dataStore.data.map { it[KEY_ACCESS_TOKEN] }
    val userId: Flow<String?> = context.dataStore.data.map { it[KEY_USER_ID] }
    val userName: Flow<String?> = context.dataStore.data.map { it[KEY_USER_NAME] }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map {
        !it[KEY_ACCESS_TOKEN].isNullOrBlank() && !it[KEY_SERVER_URL].isNullOrBlank()
    }

    suspend fun saveSession(serverUrl: String, token: String, userId: String, userName: String, serverName: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SERVER_URL] = serverUrl
            prefs[KEY_ACCESS_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_NAME] = userName
            prefs[KEY_SERVER_NAME] = serverName
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun getServerUrl(): String? = context.dataStore.data.map { it[KEY_SERVER_URL] }.first()
    suspend fun getAccessToken(): String? = context.dataStore.data.map { it[KEY_ACCESS_TOKEN] }.first()
    suspend fun getUserId(): String? = context.dataStore.data.map { it[KEY_USER_ID] }.first()

    private suspend fun <T> Flow<T>.first(): T {
        var result: T? = null
        kotlinx.coroutines.flow.first(this) { result = it; true }
        return result!!
    }

    private suspend fun <T> kotlinx.coroutines.flow.first(flow: Flow<T>, predicate: suspend (T) -> Boolean): T {
        var result: T? = null
        try {
            flow.collect {
                if (predicate(it)) {
                    result = it
                    throw StopCollectionException()
                }
            }
        } catch (_: StopCollectionException) {}
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    private class StopCollectionException : Exception()
}
