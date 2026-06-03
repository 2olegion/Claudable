package com.jellyfin.material.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.jellyfin.material.R
import com.jellyfin.material.databinding.FragmentSearchBinding
import com.jellyfin.material.ui.library.MediaGridAdapter
import com.jellyfin.material.viewmodel.SearchViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by viewModels()
    private lateinit var adapter: MediaGridAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MediaGridAdapter { item ->
            findNavController().navigate(R.id.action_search_to_detail, Bundle().apply {
                putString("itemId", item.id)
                putString("itemType", item.type)
            })
        }
        binding.rvResults.adapter = adapter

        binding.searchBar.addTextChangedListener { text ->
            viewModel.search(text?.toString() ?: "")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val serverUrl = viewModel.serverUrl.first() ?: ""
            viewModel.results.collectLatest { items ->
                adapter.submitList(items, serverUrl)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
