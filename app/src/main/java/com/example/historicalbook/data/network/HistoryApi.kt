package com.example.historicalbook.data.network

import com.example.historicalbook.data.network.model.ApiResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface HistoryApi {

    @GET("date/{month}/{day}")
    suspend fun getEventsByDate(
        @Path("month") month: Int,
        @Path("day") day: Int
    ): ApiResponse
}