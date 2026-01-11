package com.example.ticketizz.api
// Read-only API for fetching events

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit API service interface for Events API (read-only)
 */
interface EventsApiService {
    
    /**
     * Fetch all events from the API
     */
    @GET("events")
    suspend fun getAllEvents(): Response<List<EventDto>>
    
    /**
     * Fetch a single event by ID
     */
    @GET("events/{id}")
    suspend fun getEventById(@Path("id") id: String): Response<EventDto>
}
