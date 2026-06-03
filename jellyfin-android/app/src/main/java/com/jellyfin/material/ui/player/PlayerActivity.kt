package com.jellyfin.material.ui.player

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.jellyfin.material.databinding.ActivityPlayerBinding
import com.jellyfin.material.viewmodel.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PlayerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ITEM_ID = "item_id"
        const val EXTRA_MEDIA_SOURCE_ID = "media_source_id"
    }

    private lateinit var binding: ActivityPlayerBinding
    private val viewModel: PlayerViewModel by viewModels()
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUi()

        val itemId = intent.getStringExtra(EXTRA_ITEM_ID) ?: run { finish(); return }
        val mediaSourceId = intent.getStringExtra(EXTRA_MEDIA_SOURCE_ID)

        viewModel.init(itemId, mediaSourceId)
        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.streamUrl.collectLatest { url ->
                url ?: return@collectLatest
                initializePlayer(url, viewModel.resumePositionMs)
            }
        }
    }

    private fun initializePlayer(streamUrl: String, resumeMs: Long) {
        player = ExoPlayer.Builder(this).build().also { exoPlayer ->
            binding.playerView.player = exoPlayer
            val mediaItem = MediaItem.fromUri(streamUrl)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            if (resumeMs > 0) exoPlayer.seekTo(resumeMs)
            exoPlayer.playWhenReady = true

            exoPlayer.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_ENDED) {
                        viewModel.onPlaybackStopped(exoPlayer.currentPosition)
                        finish()
                    }
                }
            })

            viewModel.onPlaybackStarted()
        }
    }

    private fun hideSystemUi() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }

    override fun onStop() {
        super.onStop()
        player?.let { viewModel.onPlaybackStopped(it.currentPosition) }
        player?.release()
        player = null
    }
}
