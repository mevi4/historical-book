package com.example.historicalbook.data.network.model

import com.google.gson.annotations.SerializedName

data class ApiResponse(
    @SerializedName("date") val date: String,
    @SerializedName("data") val data: ApiData
)

data class ApiData(
    @SerializedName("Events") val events: List<ApiEvent>,
    @SerializedName("Births") val births: List<ApiEvent>,
    @SerializedName("Deaths") val deaths: List<ApiEvent>
)

data class ApiEvent(
    @SerializedName("year") val year: String,
    @SerializedName("text") val text: String,
    @SerializedName("links") val links: List<ApiLink>
)

data class ApiLink(
    @SerializedName("title") val title: String,
    @SerializedName("link") val link: String
)