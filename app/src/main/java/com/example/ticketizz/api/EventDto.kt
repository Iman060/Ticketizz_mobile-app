package com.example.ticketizz.api

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object for Event from API
 * Separate from domain model (Event) to follow clean architecture
 */
data class EventDto(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("date")
    val date: String,
    
    @SerializedName("time")
    val time: String,
    
    @SerializedName("location")
    val location: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("category")
    val category: String,
    
    @SerializedName("posterImage")
    val posterImage: String,
    
    @SerializedName("price")
    val price: Double
)
