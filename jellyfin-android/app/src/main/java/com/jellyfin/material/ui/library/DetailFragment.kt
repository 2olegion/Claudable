package com.jellyfin.material.ui.library

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.jellyfin.material.databinding.FragmentDetailBinding
import com.jellyfin.material.ui.player.PlayerActivity
import com.jellyfin.material.util.ImageUtils.getBackdropUrl
import com.jellyfin.material.util.ImageUtils.getPrimaryImageUrl
import com.jellyfin.material.util.ImageUtils.loadImage
import com.jellyfin.material.viewmodel.DetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DetailViewModel by viewModels()

    private lateinit var episodeAdapter: EpisodeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        episodeAdapter = EpisodeAdapter { episode ->
            launchPlayer(episode.id, episode.mediaSources?.firstOrNull()?.id)
        }
        binding.rvEpisodes.adapter = episodeAdapter

        binding.btnPlay.setOnClickListener {
            val item = viewModel.uiState.value.item ?: return@setOnClickListener
            launchPlayer(item.id, item.mediaSources?.firstOrNull()?.id)
        }

        binding.btnFavorite.setOnClickListener { viewModel.toggleFavorite() }
        binding.toolbar.setNavigationOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }

        observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            val serverUrl = viewModel.serverUrl.first() ?: ""
            viewModel.uiState.collectLatest { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.contentGroup.isVisible = !state.isLoading && state.item != null

                state.item?.let { item ->
                    binding.toolbar.title = item.name
                    binding.tvTitle.text = item.name
                    binding.tvYear.text = buildString {
                        item.year?.let { append(it) }
                        item.officialRating?.let { append(" • $it") }
                        if (item.durationMinutes > 0) append(" • ${item.durationMinutes}m")
                    }
                    binding.tvOverview.text = item.overview ?: ""
                    binding.ratingBar.isVisible = item.rating != null
                    item.rating?.let { binding.ratingBar.rating = it / 2f }

                    binding.ivBackdrop.loadImage(item.getBackdropUrl(serverUrl))
                    binding.ivPoster.loadImage(item.getPrimaryImageUrl(serverUrl))

                    val isFav = item.userData?.isFavorite == true
                    binding.btnFavorite.setIconResource(
                        if (isFav) com.jellyfin.material.R.drawable.ic_favorite_filled
                        else com.jellyfin.material.R.drawable.ic_favorite_outline
                    )

                    binding.chipGroupGenres.removeAllViews()
                    item.genres?.forEach { genre ->
                        val chip = Chip(requireContext()).apply { text = genre; isCheckable = false }
                        binding.chipGroupGenres.addView(chip)
                    }

                    binding.sectionEpisodes.isVisible = item.type == "Series"
                    binding.btnPlay.isVisible = item.type != "Series"
                }

                if (state.seasons.isNotEmpty()) {
                    binding.chipGroupSeasons.removeAllViews()
                    state.seasons.forEach { season ->
                        val chip = Chip(requireContext()).apply {
                            text = season.name
                            isCheckable = true
                            isChecked = season.id == state.selectedSeasonId
                            setOnClickListener { viewModel.selectSeason(season.id) }
                        }
                        binding.chipGroupSeasons.addView(chip)
                    }
                }

                episodeAdapter.submitList(state.episodes, serverUrl)

                state.error?.let {
                    Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                    viewModel.clearError()
                }
            }
        }
    }

    private fun launchPlayer(itemId: String, mediaSourceId: String?) {
        val intent = Intent(requireContext(), PlayerActivity::class.java).apply {
            putExtra(PlayerActivity.EXTRA_ITEM_ID, itemId)
            putExtra(PlayerActivity.EXTRA_MEDIA_SOURCE_ID, mediaSourceId)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
