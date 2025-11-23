package com.example.historicalbook.ui.events

import EventsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.historicalbook.data.network.HistoryApiService
import com.example.historicalbook.data.model.Category
import com.example.historicalbook.data.model.HistoricalEvent

class EventsViewModel : ViewModel() {

    private val _state = MutableStateFlow<EventsState>(EventsState.Loading)
    val state: StateFlow<EventsState> = _state

    private val apiService = HistoryApiService()
    private var allEvents: List<HistoricalEvent> = emptyList()

    private val allCategories = listOf(
        Category("All", "All", "🌍"),
        Category("Science", "Science", "🔬"),
        Category("Technology", "Technology", "💻"),
        Category("Politics", "Politics", "🏛️"),
        Category("War", "War", "⚔️"),
        Category("Culture", "Culture", "🎭"),
        Category("Sports", "Sports", "⚽"),
        Category("Birth", "Birth", "👶"),
        Category("Death", "Death", "⚰️"),
        Category("Space", "Space", "🚀"),
        Category("Art", "Art", "🎨"),
        Category("Literature", "Literature", "📚"),
        Category("Medicine", "Medicine", "🏥"),
        Category("Event", "Event", "📅")
    )

    init {
        loadEvents()
    }

    private fun loadEvents() {
        viewModelScope.launch {
            _state.value = EventsState.Loading

            try {
                allEvents = apiService.getTodayEvents()
                val availableCategories = getAvailableCategories(allEvents)

                _state.value = EventsState.Success(
                    events = allEvents,
                    categories = availableCategories,
                    selectedCategory = "All"
                )
            } catch (e: Exception) {
                _state.value = EventsState.Error("Failed to load events: ${e.message}")
            }
        }
    }

    private fun getAvailableCategories(events: List<HistoricalEvent>): List<Category> {
        val availableCategories = events.map { it.category }.distinct()

        val baseCategories = listOf(
            Category("All", "All", "🌍")
        )

        val dynamicCategories = allCategories.filter {
            it.name != "All" && availableCategories.contains(it.name)
        }

        return baseCategories + dynamicCategories
    }

    fun selectCategory(category: String) {
        val currentState = _state.value
        if (currentState is EventsState.Success) {
            val filteredEvents = if (category == "All") {
                allEvents
            } else {
                allEvents.filter { it.category == category }
            }

            _state.value = currentState.copy(
                events = filteredEvents,
                selectedCategory = category
            )
        }
    }

    fun retry() {
        loadEvents()
    }
}