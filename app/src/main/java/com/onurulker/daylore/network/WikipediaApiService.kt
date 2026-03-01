package com.onurulker.daylore.network

import com.onurulker.daylore.network.model.OnThisDayResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface WikipediaApiService {

    // TR Selected — Wikipedia editörlerinin öne çıkardıkları, daha az ama kaliteli
    @GET("feed/v1/wikipedia/tr/onthisday/selected/{month}/{day}")
    suspend fun getSelectedEventsTR(
        @Path("month") month: String,
        @Path("day") day: String
    ): OnThisDayResponse

    // TR All — tüm TR olayları (selected yetmezse)
    @GET("feed/v1/wikipedia/tr/onthisday/all/{month}/{day}")
    suspend fun getAllEventsTR(
        @Path("month") month: String,
        @Path("day") day: String
    ): OnThisDayResponse

    // EN Selected — küresel öneme sahip editör seçimi
    @GET("feed/v1/wikipedia/en/onthisday/selected/{month}/{day}")
    suspend fun getSelectedEventsEN(
        @Path("month") month: String,
        @Path("day") day: String
    ): OnThisDayResponse

    // EN All — fallback
    @GET("feed/v1/wikipedia/en/onthisday/all/{month}/{day}")
    suspend fun getAllEventsEN(
        @Path("month") month: String,
        @Path("day") day: String
    ): OnThisDayResponse
}
