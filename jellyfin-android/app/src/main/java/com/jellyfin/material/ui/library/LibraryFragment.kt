package com.jellyfin.material.ui.library

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.jellyfin.material.R
import com.jellyfin.material.databinding.FragmentLibraryBinding
import com.jellyfin.material.viewmodel.LibraryViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LibraryViewModel by viewModels()

    private lateinit var adapter: MediaGridAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MediaGridAdapter { item ->
            findNavController().navigate(R.id.action_library_to_detail, Bundle().apply {
                putString("itemId", item.id)
                putString("itemType", item.type)
            })
        }
        binding.rvItems.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }

        observeState()
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            val serverUrl = viewModel.serverUrl.first() ?: ""
            viewModel.uiState.collectLatest { state ->
                binding.swipeRefresh.isRefreshing = false
                binding.progressBar.isVisible = state.isLoading && state.items.isEmpty()
                binding.tvEmpty.isVisible = !state.isLoading && state.items.isEmpty()
                adapter.submitList(state.items, serverUrl)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
