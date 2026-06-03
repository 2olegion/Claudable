package com.jellyfin.material.repository

import com.jellyfin.material.api.JellyfinApi
import com.jellyfin.material.api.PlaybackInfo
import com.jellyfin.material.api.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
}

@Singleton
class JellyfinRepository @Inject constructor(private val api: JellyfinApi) {

    suspend fun authenticate(serverUrl: String, username: String, password: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            try {
                val tempApi = com.jellyfin.material.api.ApiClient.create(serverUrl)
                val response = tempApi.authenticate(
                    AuthRequest(username, password),
                    com.jellyfin.material.api.ApiClient.buildAuthHeader()
                )
                if (response.isSuccessful) Result.Success(response.body()!!)
                else Result.Error("Authentication failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error("Connection failed: ${e.message}", e)
            }
        }

    suspend fun getLibraries(userId: String): Result<List<MediaItem>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getLibraries(userId)
                if (response.isSuccessful) Result.Success(response.body()!!.items)
                else Result.Error("Failed to load libraries: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun getContinueWatching(userId: String): Result<List<MediaItem>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getContinueWatching(userId)
                if (response.isSuccessful) Result.Success(response.body()!!.items)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun getLatestMedia(userId: String, parentId: String? = null): Result<List<MediaItem>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getLatestMedia(userId, parentId)
                if (response.isSuccessful) Result.Success(response.body()!!)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun getItems(
        userId: String,
        parentId: String? = null,
        includeTypes: String? = null,
        sortBy: String = "SortName",
        recursive: Boolean = false,
        limit: Int = 50,
        startIndex: Int = 0
    ): Result<ItemsResponse<MediaItem>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getItems(userId, parentId, includeTypes, sortBy = sortBy, recursive = recursive, limit = limit, startIndex = startIndex)
                if (response.isSuccessful) Result.Success(response.body()!!)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun getItem(userId: String, itemId: String): Result<MediaItem> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getItem(userId, itemId)
                if (response.isSuccessful) Result.Success(response.body()!!)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun getSeasons(seriesId: String, userId: String): Result<List<MediaItem>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getSeasons(seriesId, userId)
                if (response.isSuccessful) Result.Success(response.body()!!.items)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun getEpisodes(seriesId: String, userId: String, seasonId: String?): Result<List<MediaItem>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getEpisodes(seriesId, userId, seasonId)
                if (response.isSuccessful) Result.Success(response.body()!!.items)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun toggleFavorite(userId: String, itemId: String, isFavorite: Boolean): Result<UserData> =
        withContext(Dispatchers.IO) {
            try {
                val response = if (isFavorite) api.markAsFavorite(userId, itemId) else api.unmarkAsFavorite(userId, itemId)
                if (response.isSuccessful) Result.Success(response.body()!!)
                else Result.Error("Failed: ${response.code()}")
            } catch (e: Exception) {
                Result.Error(e.message ?: "Unknown error", e)
            }
        }

    suspend fun reportPlaybackStart(itemId: String, mediaSourceId: String?) =
        withContext(Dispatchers.IO) {
            try { api.reportPlaybackStart(PlaybackInfo(itemId, mediaSourceId = mediaSourceId)) }
            catch (_: Exception) {}
        }

    suspend fun reportPlaybackProgress(itemId: String, positionTicks: Long, isPaused: Boolean, mediaSourceId: String?) =
        withContext(Dispatchers.IO) {
            try { api.reportPlaybackProgress(PlaybackInfo(itemId, positionTicks, isPaused, mediaSourceId = mediaSourceId)) }
            catch (_: Exception) {}
        }

    suspend fun reportPlaybackStop(itemId: String, positionTicks: Long, mediaSourceId: String?) =
        withContext(Dispatchers.IO) {
            try { api.reportPlaybackStop(PlaybackInfo(itemId, positionTicks, mediaSourceId = mediaSourceId)) }
            catch (_: Exception) {}
        }
}
