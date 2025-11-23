package com.example.historicalbook.ui.events

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.historicalbook.R
import com.example.historicalbook.data.model.Category
import com.example.historicalbook.data.model.HistoricalEvent
import com.example.historicalbook.databinding.FragmentEventsBinding
import com.example.historicalbook.ui.events.adapter.EventsAdapter
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import com.google.android.material.chip.Chip

class EventsFragment : Fragment(R.layout.fragment_events) {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EventsViewModel by viewModels()
    private lateinit var adapter: EventsAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEventsBinding.bind(view)

        setupAdapter()
        setupClickListeners()
        setupObservers()
    }

    private fun setupAdapter() {
        adapter = EventsAdapter()
        binding.viewPager.adapter = adapter

        binding.viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateShareButtonVisibility()
            }
        })

        binding.viewPager.setPageTransformer { page, position ->
            when {
                position < -1 -> page.alpha = 0f
                position <= 0 -> {
                    page.alpha = 1 + position
                    page.translationX = -page.width * position
                    page.scaleX = 1 - 0.1f * -position
                    page.scaleY = 1 - 0.1f * -position
                }
                position <= 1 -> {
                    page.alpha = 1 - position
                    page.translationX = -page.width * position
                    page.scaleX = 1 - 0.1f * position
                    page.scaleY = 1 - 0.1f * position
                }
                else -> page.alpha = 0f
            }
        }
    }

    private fun setupClickListeners() {
        binding.retryButton.setOnClickListener {
            viewModel.retry()
        }

        binding.shareButton.setOnClickListener {
            shareCurrentEvent()
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is EventsState.Loading -> showLoading()
                    is EventsState.Success -> {
                        showEvents(state.events)
                        setupCategories(state.categories, state.selectedCategory)
                        updateShareButtonVisibility()
                    }
                    is EventsState.Error -> showError(state.message)
                }
            }
        }
    }

    private fun setupCategories(categories: List<Category>, selectedCategory: String) {
        binding.chipGroupCategories.removeAllViews()

        categories.forEach { category ->
            val chip = Chip(requireContext()).apply {
                text = "${category.icon} ${category.displayName}"
                isCheckable = true
                isChecked = category.name == selectedCategory

                setOnClickListener {
                    viewModel.selectCategory(category.name)
                }
            }
            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun updateShareButtonVisibility() {
        val currentState = viewModel.state.value
        if (currentState is EventsState.Success && currentState.events.isNotEmpty()) {
            binding.shareButton.visibility = View.VISIBLE
        } else {
            binding.shareButton.visibility = View.GONE
        }
    }

    private fun shareCurrentEvent() {
        val currentState = viewModel.state.value
        if (currentState is EventsState.Success && currentState.events.isNotEmpty()) {
            val currentPosition = binding.viewPager.currentItem
            val event = currentState.events[currentPosition]

            val shareText = buildShareText(event)

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }

            val shareChooser = Intent.createChooser(shareIntent, "Share Historical Event")
            startActivity(shareChooser)
        }
    }

    private fun buildShareText(event: HistoricalEvent): String {
        return """
            Historical Event
            Year: ${event.year}
            Category: ${event.category}
            Event: ${event.description}
            ${event.funFact?.let { "Fun Fact: $it" } ?: ""}
            
            Shared via Historical Book App
        """.trimIndent()
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.viewPager.visibility = View.GONE
        binding.chipGroupCategories.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
        binding.shareButton.visibility = View.GONE
        binding.emptyStateText.visibility = View.GONE
    }

    private fun showEvents(events: List<HistoricalEvent>) {
        binding.progressBar.visibility = View.GONE
        binding.errorLayout.visibility = View.GONE
        binding.emptyStateText.visibility = View.GONE

        if (events.isEmpty()) {
            binding.viewPager.visibility = View.GONE
            binding.chipGroupCategories.visibility = View.GONE
            binding.shareButton.visibility = View.GONE
            binding.emptyStateText.visibility = View.VISIBLE
        } else {
            binding.viewPager.visibility = View.VISIBLE
            binding.chipGroupCategories.visibility = View.VISIBLE
            adapter.submitList(events)
            updateShareButtonVisibility()
        }
    }

    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.viewPager.visibility = View.GONE
        binding.chipGroupCategories.visibility = View.GONE
        binding.errorLayout.visibility = View.VISIBLE
        binding.shareButton.visibility = View.GONE

        binding.errorText.text = message
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}