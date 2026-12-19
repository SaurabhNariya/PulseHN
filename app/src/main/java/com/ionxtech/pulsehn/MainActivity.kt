package com.ionxtech.pulsehn

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.ionxtech.pulsehn.MainViewModel.UiState
import com.ionxtech.pulsehn.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private val storyAdapter = StoryAdapter(onStoryClick = ::openStory)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind status/nav bars and handle padding manually via insets below.
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarAppearance()
        applyWindowInsets()

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        binding.storiesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = storyAdapter
            setHasFixedSize(false)
        }

        binding.refreshButton.setOnClickListener { viewModel.loadStories() }
        binding.retryButton.setOnClickListener { viewModel.loadStories() }

        viewModel.uiState.observe(this, ::renderState)
    }

    private fun renderState(state: UiState) {
        when (state) {
            is UiState.Loading -> {
                binding.loadingState.isVisible = true
                binding.storiesRecyclerView.isVisible = false
                binding.errorState.isVisible = false
                binding.countBadge.isVisible = false
                binding.refreshButton.isEnabled = false
                binding.refreshButton.alpha = 0.45f
            }

            is UiState.Success -> {
                binding.loadingState.isVisible = false
                binding.refreshButton.isEnabled = true
                binding.refreshButton.alpha = 1f

                if (state.stories.isEmpty()) {
                    binding.storiesRecyclerView.isVisible = false
                    binding.countBadge.isVisible = false
                    binding.errorState.isVisible = true
                    binding.errorTitleText.setText(R.string.empty_title)
                    binding.errorMessageText.setText(R.string.empty_message)
                } else {
                    binding.errorState.isVisible = false
                    binding.storiesRecyclerView.isVisible = true
                    binding.countBadge.isVisible = true
                    binding.countBadge.text =
                        getString(R.string.story_count_format, state.stories.size)
                    storyAdapter.submitList(state.stories)
                }
            }

            is UiState.Error -> {
                binding.loadingState.isVisible = false
                binding.storiesRecyclerView.isVisible = false
                binding.countBadge.isVisible = false
                binding.refreshButton.isEnabled = true
                binding.refreshButton.alpha = 1f
                binding.errorState.isVisible = true
                binding.errorTitleText.setText(R.string.error_title)
                binding.errorMessageText.text = state.message
            }
        }
    }

    private fun openStory(story: Story) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(story.url))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Snackbar.make(binding.root, R.string.open_link_error, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun applySystemBarAppearance() {
        val isDarkMode = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDarkMode
            isAppearanceLightNavigationBars = !isDarkMode
        }
    }

    private fun applyWindowInsets() {
        val headerBaseTop = binding.headerContainer.paddingTop
        val listBaseBottom = binding.storiesRecyclerView.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.headerContainer.updatePadding(top = headerBaseTop + bars.top)
            binding.storiesRecyclerView.updatePadding(bottom = listBaseBottom + bars.bottom)
            binding.errorState.updatePadding(bottom = bars.bottom)
            binding.loadingState.updatePadding(bottom = bars.bottom)
            insets
        }
    }
}
