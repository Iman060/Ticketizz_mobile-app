package com.example.ticketizz

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Event(
    val id: String,
    val title: String,
    val date: String,
    val time: String,
    val location: String,
    val description: String,
    val category: String,
    val posterImage: String,
    val price: Double
) : Parcelable
