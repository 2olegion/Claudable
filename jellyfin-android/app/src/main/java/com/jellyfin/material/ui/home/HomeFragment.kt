package com.jellyfin.material.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.jellyfin.material.R
import com.jellyfin.material.databinding.FragmentHomeBinding
import com.jellyfin.material.ui.library.MediaAdapter
import com.jellyfin.material.viewmodel.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    private lateinit var continueAdapter: MediaAdapter
    private lateinit var latestMoviesAdapter: MediaAdapter
    private lateinit var latestShowsAdapter: MediaAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapters()
        observeState()

        binding.swipeRefresh.setOnRefreshListener { viewModel.loadHome() }
    }

    private fun setupAdapters() {
        continueAdapter = MediaAdapter(showProgress = true) { item ->
            findNavController().navigate(R.id.action_home_to_detail, Bundle().apply {
                putString("itemId", item.id)
                putString("itemType", item.type)
            })
        }
        latestMoviesAdapter = MediaAdapter { item ->
            findNavController().navigate(R.id.action_home_to_detail, Bundle().apply {
                putString("itemId", item.id)
                putString("itemType", item.type)
            })
        }
        latestShowsAdapter = MediaAdapter { item ->
            findNavController().navigate(R.id.action_home_to_detail, Bundle().apply {
                putString("itemId", item.id)
                putString("itemType", item.type)
            })
        }

        binding.rvContinueWatching.adapter = continueAdapter
        binding.rvLatestMovies.adapter = latestMoviesAdapter
        binding.rvLatestShows.adapter = latestShowsAdapter
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            val serverUrl = viewModel.serverUrl.first() ?: ""

            viewModel.uiState.collectLatest { state ->
                binding.swipeRefresh.isRefreshing = false
                binding.progressBar.isVisible = state.isLoading && state.continueWatching.isEmpty()

                continueAdapter.submitList(state.continueWatching, serverUrl)
                latestMoviesAdapter.submitList(state.latestMovies, serverUrl)
                latestShowsAdapter.submitList(state.latestShows, serverUrl)

                binding.sectionContinue.isVisible = state.continueWatching.isNotEmpty()
                binding.sectionLatestMovies.isVisible = state.latestMovies.isNotEmpty()
                binding.sectionLatestShows.isVisible = state.latestShows.isNotEmpty()

                state.error?.let {
                    Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                    viewModel.clearError()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
