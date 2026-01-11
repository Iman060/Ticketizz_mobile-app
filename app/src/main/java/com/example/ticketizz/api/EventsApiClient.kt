package com.example.ticketizz.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Retrofit client for Events API
 * 
 * IMPORTANT: Update BASE_URL with your actual API endpoint before running the app.
 * 
 * The API should return JSON in this format:
 * [
 *   {
 *     "id": "1",
 *     "title": "Event Title",
 *     "date": "2024-08-15",
 *     "time": "20:00",
 *     "location": "Location Name",
 *     "description": "Event description",
 *     "category": "Music",
 *     "posterImage": "image_name",
 *     "price": 50.00
 *   }
 * ]
 */
object EventsApiClient {
    
    // Configuration: Set USE_MOCK to true to use mock data (for testing/development)
    // Set to false and update BASE_URL to use real API
    private const val USE_MOCK = true
    
    // TODO: Replace with your actual API base URL when USE_MOCK = false
    // Example: "https://your-api-domain.com/api/"
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/" // REPLACE THIS with actual API URL
    
    // Configure Retrofit with Gson converter for JSON parsing
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    // Return mock service for testing or real Retrofit service for production
    val apiService: EventsApiService = if (USE_MOCK) {
        // Use mock service (returns hardcoded data)
        MockEventsApiService()
    } else {
        // Use real Retrofit service (calls actual API)
        retrofit.create(EventsApiService::class.java)
    }
}
