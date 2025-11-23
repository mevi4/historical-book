import com.example.historicalbook.data.model.Category
import com.example.historicalbook.data.model.HistoricalEvent

sealed class EventsState {
    object Loading : EventsState()
    data class Success(
        val events: List<HistoricalEvent>,
        val categories: List<Category>,
        val selectedCategory: String
    ) : EventsState()
    data class Error(val message: String) : EventsState()
}