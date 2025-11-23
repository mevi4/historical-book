package com.example.historicalbook.data.network

import com.example.historicalbook.data.model.HistoricalEvent
import java.util.Calendar
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface WikipediaApi {
    @GET("feed/v1/wikipedia/en/onthisday/events/{month}/{day}")
    suspend fun getEvents(
        @Path("month") month: Int,
        @Path("day") day: Int
    ): WikipediaResponse
}

data class WikipediaResponse(
    val events: List<WikipediaEvent> = emptyList()
)

data class WikipediaEvent(
    val text: String = "",
    val year: String = "",
    val pages: List<WikipediaPage> = emptyList()
)

data class WikipediaPage(
    val title: String = ""
)

class HistoryApiService {

    suspend fun getTodayEvents(): List<HistoricalEvent> {
        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Добавьте эту строку - возвращаем результат из getEventsFromWikipedia
        return getEventsFromWikipedia(month, day)
    }

    private suspend fun getEventsFromWikipedia(month: Int, day: Int): List<HistoricalEvent> {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "HistoricalBookApp/1.0")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.wikimedia.org/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WikipediaApi::class.java)
        val response = api.getEvents(month, day)
        return parseWikipediaResponse(response)
    }

    private fun parseWikipediaResponse(response: WikipediaResponse): List<HistoricalEvent> {
        return response.events.take(10).mapNotNull { event ->
            try {
                if (event.year.isNotBlank() && event.text.isNotBlank()) {
                    HistoricalEvent(
                        year = event.year,
                        category = determineCategory(event.text),
                        description = cleanDescription(event.text),
                        funFact = event.pages.firstOrNull()?.title ?: "Wikipedia"
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun determineCategory(text: String): String {
        val lowerText = text.lowercase()
        return when {
            lowerText.contains("born") || lowerText.contains("birth") -> "Birth"
            lowerText.contains("died") || lowerText.contains("death") -> "Death"
            lowerText.contains("war") || lowerText.contains("battle") -> "War"
            lowerText.contains("invented") || lowerText.contains("discovered") -> "Science"
            lowerText.contains("elected") || lowerText.contains("president") -> "Politics"
            lowerText.contains("film") || lowerText.contains("music") -> "Culture"
            lowerText.contains("sport") || lowerText.contains("olympic") -> "Sports"
            lowerText.contains("computer") || lowerText.contains("internet") -> "Technology"
            lowerText.contains("space") || lowerText.contains("moon") -> "Space"
            else -> "Event"
        }
    }

    private fun cleanDescription(text: String): String {
        return text.replace(Regex("\\([^)]*\\)"), "")
            .replace(Regex("\\[[^]]*\\]"), "")
            .trim()
    }

}