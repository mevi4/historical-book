package com.example.historicalbook.data.repository

import com.example.historicalbook.data.model.HistoricalEvent
import com.example.historicalbook.data.network.HistoryApiService

class HistoryRepository(
    private val apiService: HistoryApiService
) {

    suspend fun getTodayEvents(): List<HistoricalEvent> {
        return apiService.getTodayEvents()
    }
}