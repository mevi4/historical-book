package com.example.historicalbook.data.model

data class HistoricalEvent(
    val year: String,
    val category: String,
    val description: String,
    val funFact: String? = null
)