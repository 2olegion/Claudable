package com.jellyfin.material.api

import com.jellyfin.material.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface JellyfinApi {

    @GET("System/Info/Public")
    suspend fun getPublicServerInfo(): Response<PublicServerInfo>

    @POST("Users/AuthenticateByName")
    suspend fun authenticate(
        @Body request: AuthRequest,
        @Header("X-Emby-Authorization") authorization: String
    ): Response<AuthResponse>

    @GET("Users/{userId}/Items")
    suspend fun getItems(
        @Path("userId") userId: String,
        @Query("ParentId") parentId: String? = null,
        @Query("IncludeItemTypes") includeTypes: String? = null,
        @Query("Fields") fields: String = "Overview,Genres,MediaSources,UserData,ImageTags,BackdropImageTags",
        @Query("SortBy") sortBy: String = "SortName",
        @Query("SortOrder") sortOrder: String = "Ascending",
        @Query("Recursive") recursive: Boolean = false,
        @Query("Limit") limit: Int = 50,
        @Query("StartIndex") startIndex: Int = 0
    ): Response<ItemsResponse<MediaItem>>

    @GET("Users/{userId}/Items/Resume")
    suspend fun getContinueWatching(
        @Path("userId") userId: String,
        @Query("Limit") limit: Int = 12,
        @Query("Fields") fields: String = "Overview,UserData,ImageTags,BackdropImageTags"
    ): Response<ItemsResponse<MediaItem>>

    @GET("Users/{userId}/Items/Latest")
    suspend fun getLatestMedia(
        @Path("userId") userId: String,
        @Query("ParentId") parentId: String? = null,
        @Query("Limit") limit: Int = 16,
        @Query("Fields") fields: String = "Overview,UserData,ImageTags,BackdropImageTags"
    ): Response<List<MediaItem>>

    @GET("Users/{userId}/Items/{itemId}")
    suspend fun getItem(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String,
        @Query("Fields") fields: String = "Overview,Genres,MediaSources,UserData,ImageTags,BackdropImageTags,People,Studios"
    ): Response<MediaItem>

    @GET("Shows/{seriesId}/Seasons")
    suspend fun getSeasons(
        @Path("seriesId") seriesId: String,
        @Query("UserId") userId: String,
        @Query("Fields") fields: String = "UserData,ImageTags"
    ): Response<ItemsResponse<MediaItem>>

    @GET("Shows/{seriesId}/Episodes")
    suspend fun getEpisodes(
        @Path("seriesId") seriesId: String,
        @Query("UserId") userId: String,
        @Query("SeasonId") seasonId: String? = null,
        @Query("Fields") fields: String = "Overview,UserData,ImageTags,MediaSources"
    ): Response<ItemsResponse<MediaItem>>

    @GET("Users/{userId}/Views")
    suspend fun getLibraries(
        @Path("userId") userId: String
    ): Response<ItemsResponse<MediaItem>>

    @POST("Users/{userId}/PlayedItems/{itemId}")
    suspend fun markAsPlayed(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String
    ): Response<UserData>

    @DELETE("Users/{userId}/PlayedItems/{itemId}")
    suspend fun markAsUnplayed(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String
    ): Response<UserData>

    @POST("Users/{userId}/FavoriteItems/{itemId}")
    suspend fun markAsFavorite(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String
    ): Response<UserData>

    @DELETE("Users/{userId}/FavoriteItems/{itemId}")
    suspend fun unmarkAsFavorite(
        @Path("userId") userId: String,
        @Path("itemId") itemId: String
    ): Response<UserData>

    @POST("Sessions/Playing")
    suspend fun reportPlaybackStart(@Body info: PlaybackInfo): Response<Unit>

    @POST("Sessions/Playing/Progress")
    suspend fun reportPlaybackProgress(@Body info: PlaybackInfo): Response<Unit>

    @POST("Sessions/Playing/Stopped")
    suspend fun reportPlaybackStop(@Body info: PlaybackInfo): Response<Unit>
}

data class PlaybackInfo(
    @com.google.gson.annotations.SerializedName("ItemId") val itemId: String,
    @com.google.gson.annotations.SerializedName("PositionTicks") val positionTicks: Long = 0,
    @com.google.gson.annotations.SerializedName("IsPaused") val isPaused: Boolean = false,
    @com.google.gson.annotations.SerializedName("PlayMethod") val playMethod: String = "DirectPlay",
    @com.google.gson.annotations.SerializedName("MediaSourceId") val mediaSourceId: String? = null
)
