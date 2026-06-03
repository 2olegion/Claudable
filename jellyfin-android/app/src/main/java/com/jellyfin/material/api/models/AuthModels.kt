package com.jellyfin.material.api.models

import com.google.gson.annotations.SerializedName

data class AuthRequest(
    @SerializedName("Username") val username: String,
    @SerializedName("Pw") val password: String
)

data class AuthResponse(
    @SerializedName("AccessToken") val accessToken: String,
    @SerializedName("ServerId") val serverId: String,
    @SerializedName("User") val user: UserInfo
)

data class UserInfo(
    @SerializedName("Id") val id: String,
    @SerializedName("Name") val name: String,
    @SerializedName("ServerId") val serverId: String,
    @SerializedName("HasPassword") val hasPassword: Boolean = true,
    @SerializedName("Configuration") val configuration: UserConfiguration? = null
)

data class UserConfiguration(
    @SerializedName("PlayDefaultAudioTrack") val playDefaultAudioTrack: Boolean = true,
    @SerializedName("SubtitleLanguagePreference") val subtitleLanguage: String? = null
)

data class PublicServerInfo(
    @SerializedName("ServerName") val name: String,
    @SerializedName("Version") val version: String,
    @SerializedName("Id") val id: String,
    @SerializedName("LocalAddress") val localAddress: String? = null
)

data class ItemsResponse<T>(
    @SerializedName("Items") val items: List<T>,
    @SerializedName("TotalRecordCount") val totalCount: Int,
    @SerializedName("StartIndex") val startIndex: Int = 0
)
