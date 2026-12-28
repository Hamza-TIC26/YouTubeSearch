package com.example.youtubesearch

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.youtubesearch.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: SearchViewModel by viewModels()
    private val adapter = VideoAdapter { openVideo(it) }

    // Same order as the arrays in strings.xml
    private val orders = listOf("relevance", "date", "viewCount", "rating")
    private val durations = listOf("any", "short", "medium", "long")
    private val days = listOf(0, 1, 7, 30, 365)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recycler.adapter = adapter
        binding.searchButton.setOnClickListener { startSearch() }
        binding.queryInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                startSearch()
                true
            } else false
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { render(it) }
            }
        }
    }

    private fun startSearch() {
        getSystemService(InputMethodManager::class.java)
            .hideSoftInputFromWindow(binding.root.windowToken, 0)
        viewModel.search(
            query = binding.queryInput.text.toString(),
            order = orders[binding.orderSpinner.selectedItemPosition],
            duration = durations[binding.durationSpinner.selectedItemPosition],
            daysBack = days[binding.dateSpinner.selectedItemPosition]
        )
    }

    private fun render(state: UiState) {
        binding.progress.isVisible = state is UiState.Loading
        binding.recycler.isVisible = state is UiState.Success
        binding.message.isVisible = state is UiState.Idle || state is UiState.Error

        when (state) {
            is UiState.Success -> adapter.submitList(state.videos) {
                binding.recycler.scrollToPosition(0)
            }
            is UiState.Error -> binding.message.setText(state.messageRes)
            is UiState.Idle -> binding.message.setText(R.string.start_message)
            is UiState.Loading -> Unit
        }
    }

    private fun openVideo(video: Video) {
        val uri = Uri.parse("https://www.youtube.com/watch?v=${video.id}")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_open, Toast.LENGTH_SHORT).show()
        }
    }
}
