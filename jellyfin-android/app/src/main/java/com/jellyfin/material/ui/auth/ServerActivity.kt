package com.jellyfin.material.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.jellyfin.material.MainActivity
import com.jellyfin.material.databinding.ActivityServerBinding
import com.jellyfin.material.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ServerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityServerBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        var keepSplash = true
        splash.setKeepOnScreenCondition { keepSplash }

        binding = ActivityServerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            viewModel.isLoggedIn.collect { loggedIn ->
                keepSplash = false
                if (loggedIn) {
                    navigateToMain()
                }
            }
        }

        setupViews()
        observeState()
    }

    private fun setupViews() {
        binding.btnConnect.setOnClickListener {
            val url = binding.etServerUrl.text?.toString()?.trim() ?: return@setOnClickListener
            if (url.isEmpty()) {
                binding.tilServerUrl.error = "Enter server URL"
                return@setOnClickListener
            }
            binding.tilServerUrl.error = null
            viewModel.checkServer(url)
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text?.toString()?.trim() ?: return@setOnClickListener
            val password = binding.etPassword.text?.toString() ?: ""
            if (username.isEmpty()) {
                binding.tilUsername.error = "Enter username"
                return@setOnClickListener
            }
            binding.tilUsername.error = null
            viewModel.login(username, password)
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.btnConnect.isEnabled = !state.isLoading
                binding.btnLogin.isEnabled = !state.isLoading

                binding.loginSection.isVisible = state.serverConnected
                binding.serverInfoCard.isVisible = state.serverName != null
                state.serverName?.let { binding.tvServerName.text = it }

                state.error?.let { error ->
                    Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                    viewModel.clearError()
                }
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
