package com.jellyfin.material.ui.library

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jellyfin.material.api.models.MediaItem
import com.jellyfin.material.databinding.ItemMediaGridBinding
import com.jellyfin.material.util.ImageUtils.getPrimaryImageUrl
import com.jellyfin.material.util.ImageUtils.loadImage

class MediaGridAdapter(
    private val onItemClick: (MediaItem) -> Unit
) : ListAdapter<MediaItem, MediaGridAdapter.ViewHolder>(DiffCallback) {

    private var serverUrl: String = ""

    fun submitList(items: List<MediaItem>, serverUrl: String) {
        this.serverUrl = serverUrl
        submitList(items)
    }

    inner class ViewHolder(private val binding: ItemMediaGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MediaItem) {
            binding.tvTitle.text = item.name
            binding.tvYear.text = item.year?.toString() ?: ""
            binding.ivPoster.loadImage(item.getPrimaryImageUrl(serverUrl))
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMediaGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    companion object DiffCallback : DiffUtil.ItemCallback<MediaItem>() {
        override fun areItemsTheSame(old: MediaItem, new: MediaItem) = old.id == new.id
        override fun areContentsTheSame(old: MediaItem, new: MediaItem) = old == new
    }
}
