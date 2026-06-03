package com.jellyfin.material.ui.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jellyfin.material.api.models.MediaItem
import com.jellyfin.material.databinding.ItemMediaCardBinding
import com.jellyfin.material.util.ImageUtils.getPrimaryImageUrl
import com.jellyfin.material.util.ImageUtils.loadImage

class MediaAdapter(
    private val showProgress: Boolean = false,
    private val onItemClick: (MediaItem) -> Unit
) : ListAdapter<MediaItem, MediaAdapter.ViewHolder>(DiffCallback) {

    private var serverUrl: String = ""

    fun submitList(items: List<MediaItem>, serverUrl: String) {
        this.serverUrl = serverUrl
        submitList(items)
    }

    inner class ViewHolder(private val binding: ItemMediaCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MediaItem) {
            binding.tvTitle.text = item.displayTitle
            binding.tvSubtitle.text = when (item.type) {
                "Episode" -> "S${item.seasonNumber}E${item.episodeNumber} • ${item.name}"
                "Movie" -> item.year?.toString() ?: ""
                "Series" -> item.year?.toString() ?: ""
                else -> item.type
            }

            val progress = item.userData?.let { ud ->
                if (ud.positionTicks > 0 && item.runTimeTicks != null && item.runTimeTicks > 0) {
                    (ud.positionTicks.toFloat() / item.runTimeTicks * 100).toInt()
                } else null
            }

            binding.progressBar.isVisible = showProgress && progress != null
            progress?.let { binding.progressBar.progress = it }

            binding.ivPoster.loadImage(item.getPrimaryImageUrl(serverUrl))

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMediaCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<MediaItem>() {
        override fun areItemsTheSame(old: MediaItem, new: MediaItem) = old.id == new.id
        override fun areContentsTheSame(old: MediaItem, new: MediaItem) = old == new
    }
}
