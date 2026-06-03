package com.jellyfin.material.ui.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jellyfin.material.api.models.MediaItem
import com.jellyfin.material.databinding.ItemEpisodeBinding
import com.jellyfin.material.util.ImageUtils.getPrimaryImageUrl
import com.jellyfin.material.util.ImageUtils.loadImage

class EpisodeAdapter(
    private val onPlay: (MediaItem) -> Unit
) : ListAdapter<MediaItem, EpisodeAdapter.ViewHolder>(DiffCallback) {

    private var serverUrl: String = ""

    fun submitList(items: List<MediaItem>, serverUrl: String) {
        this.serverUrl = serverUrl
        submitList(items)
    }

    inner class ViewHolder(private val binding: ItemEpisodeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MediaItem) {
            binding.tvEpisodeTitle.text = "${item.episodeNumber}. ${item.name}"
            binding.tvOverview.text = item.overview ?: ""
            binding.tvDuration.text = if (item.durationMinutes > 0) "${item.durationMinutes}m" else ""

            val progress = item.userData?.let { ud ->
                if (ud.positionTicks > 0 && item.runTimeTicks != null && item.runTimeTicks > 0) {
                    (ud.positionTicks.toFloat() / item.runTimeTicks * 100).toInt()
                } else null
            }
            binding.progressBar.isVisible = progress != null
            progress?.let { binding.progressBar.progress = it }

            binding.ivThumbnail.loadImage(item.getPrimaryImageUrl(serverUrl, width = 320))
            binding.btnPlay.setOnClickListener { onPlay(item) }
            binding.root.setOnClickListener { onPlay(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEpisodeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object DiffCallback : DiffUtil.ItemCallback<MediaItem>() {
        override fun areItemsTheSame(old: MediaItem, new: MediaItem) = old.id == new.id
        override fun areContentsTheSame(old: MediaItem, new: MediaItem) = old == new
    }
}
