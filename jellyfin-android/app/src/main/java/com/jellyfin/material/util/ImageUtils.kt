package com.jellyfin.material.util

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.jellyfin.material.R
import com.jellyfin.material.api.models.MediaItem

object ImageUtils {

    fun buildImageUrl(serverUrl: String, itemId: String, imageType: String = "Primary", tag: String? = null, width: Int = 400): String {
        val base = "${serverUrl.trimEnd('/')}/Items/$itemId/Images/$imageType"
        return if (tag != null) "$base?tag=$tag&maxWidth=$width" else "$base?maxWidth=$width"
    }

    fun buildBackdropUrl(serverUrl: String, itemId: String, tag: String? = null, width: Int = 1280): String {
        return buildImageUrl(serverUrl, itemId, "Backdrop", tag, width)
    }

    fun buildLogoUrl(serverUrl: String, itemId: String, tag: String? = null): String {
        return buildImageUrl(serverUrl, itemId, "Logo", tag, 400)
    }

    fun MediaItem.getPrimaryImageUrl(serverUrl: String, width: Int = 400): String? {
        val tag = imageTags?.primary ?: return null
        return buildImageUrl(serverUrl, id, "Primary", tag, width)
    }

    fun MediaItem.getBackdropUrl(serverUrl: String, width: Int = 1280): String? {
        val tag = backdropImageTags?.firstOrNull() ?: return null
        return buildBackdropUrl(serverUrl, id, tag, width)
    }

    fun ImageView.loadImage(url: String?, placeholder: Int = R.drawable.bg_item_placeholder) {
        Glide.with(this)
            .load(url)
            .placeholder(placeholder)
            .error(placeholder)
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(this)
    }
}
