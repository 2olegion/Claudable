package com.jellyfin.material.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.jellyfin.material.databinding.FragmentSettingsBinding
import com.jellyfin.material.ui.auth.ServerActivity
import com.jellyfin.material.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignOut.setOnClickListener {
            viewModel.signOut()
            startActivity(Intent(requireContext(), ServerActivity::class.java))
            requireActivity().finish()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.userName.collectLatest { name ->
                binding.tvUserName.text = name ?: "User"
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.serverName.collectLatest { name ->
                binding.tvServerName.text = name ?: "Jellyfin Server"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
