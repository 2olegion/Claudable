package com.jellyfin.material.api.models

import com.google.gson.annotations.SerializedName

data class MediaItem(
    @SerializedName("Id") val id: String,
    @SerializedName("Name") val name: String,
    @SerializedName("Type") val type: String,
    @SerializedName("Overview") val overview: String? = null,
    @SerializedName("ProductionYear") val year: Int? = null,
    @SerializedName("RunTimeTicks") val runTimeTicks: Long? = null,
    @SerializedName("CommunityRating") val rating: Float? = null,
    @SerializedName("OfficialRating") val officialRating: String? = null,
    @SerializedName("Genres") val genres: List<String>? = null,
    @SerializedName("IndexNumber") val episodeNumber: Int? = null,
    @SerializedName("ParentIndexNumber") val seasonNumber: Int? = null,
    @SerializedName("SeriesName") val seriesName: String? = null,
    @SerializedName("SeriesId") val seriesId: String? = null,
    @SerializedName("SeasonId") val seasonId: String? = null,
    @SerializedName("UserData") val userData: UserData? = null,
    @SerializedName("ImageTags") val imageTags: ImageTags? = null,
    @SerializedName("BackdropImageTags") val backdropImageTags: List<String>? = null,
    @SerializedName("MediaSources") val mediaSources: List<MediaSource>? = null,
    @SerializedName("VideoType") val videoType: String? = null,
    @SerializedName("IsFolder") val isFolder: Boolean = false,
    @SerializedName("CollectionType") val collectionType: String? = null
) {
    val durationMinutes: Int get() = runTimeTicks?.let { (it / 600_000_000).toInt() } ?: 0
    val displayTitle: String get() = when {
        type == "Episode" && seriesName != null -> seriesName
        else -> name
    }
}

data class UserData(
    @SerializedName("PlaybackPositionTicks") val positionTicks: Long = 0,
    @SerializedName("PlayCount") val playCount: Int = 0,
    @SerializedName("IsFavorite") val isFavorite: Boolean = false,
    @SerializedName("Played") val played: Boolean = false,
    @SerializedName("UnplayedItemCount") val unplayedCount: Int? = null
)

data class ImageTags(
    @SerializedName("Primary") val primary: String? = null,
    @SerializedName("Backdrop") val backdrop: String? = null,
    @SerializedName("Logo") val logo: String? = null,
    @SerializedName("Thumb") val thumb: String? = null
)

data class MediaSource(
    @SerializedName("Id") val id: String,
    @SerializedName("Name") val name: String,
    @SerializedName("Protocol") val protocol: String,
    @SerializedName("Path") val path: String? = null,
    @SerializedName("SupportsDirectPlay") val supportsDirectPlay: Boolean = false,
    @SerializedName("SupportsDirectStream") val supportsDirectStream: Boolean = false,
    @SerializedName("SupportsTranscoding") val supportsTranscoding: Boolean = false,
    @SerializedName("Bitrate") val bitrate: Int? = null,
    @SerializedName("MediaStreams") val mediaStreams: List<MediaStream>? = null
)

data class MediaStream(
    @SerializedName("Index") val index: Int,
    @SerializedName("Type") val type: String,
    @SerializedName("Codec") val codec: String? = null,
    @SerializedName("Language") val language: String? = null,
    @SerializedName("DisplayTitle") val displayTitle: String? = null,
    @SerializedName("IsDefault") val isDefault: Boolean = false
)
