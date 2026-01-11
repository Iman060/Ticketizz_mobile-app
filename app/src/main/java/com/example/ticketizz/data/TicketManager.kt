package com.example.ticketizz.data

import android.content.Context
import com.example.ticketizz.model.EventTicket
import com.example.ticketizz.model.Ticket
import com.example.ticketizz.model.TransportTicket
import java.text.SimpleDateFormat
import java.util.*

/**
 * TicketManager - Manages purchased tickets
 * Stores tickets in SQLite database, one per user
 */
object TicketManager {
    
    /**
     * Save tickets from cart items to database
     * Converts CartItems to EventTickets and saves them
     */
    fun saveTicketsFromCart(context: Context, cartItems: List<com.example.ticketizz.model.CartItem>) {
        val userId = UserSession.getCurrentUserId() ?: return
        
        try {
            val dbHelper = DatabaseHelper(context)
            
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val purchaseDate = dateFormat.format(Date())
            
            cartItems.forEach { cartItem ->
                // Create one ticket per quantity
                repeat(cartItem.quantity) {
                    val ticketId = UUID.randomUUID().toString().substring(0, 8).uppercase()
                    val seatInfo = generateSeatInfo()
                    val qrCodeText = "TICKET-${cartItem.event.id}-$seatInfo"
                    
                    val success = dbHelper.saveTicket(
                        ticketId = ticketId,
                        userId = userId,
                        ticketType = "EVENT",
                        eventId = cartItem.event.id,
                        seatInfo = seatInfo,
                        qrCodeText = qrCodeText,
                        purchaseDate = purchaseDate
                    )
                    if (!success) {
                        android.util.Log.e("TicketManager", "Failed to save ticket: $ticketId")
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("TicketManager", "Error saving tickets from cart: ${e.message}", e)
        }
    }
    
    /**
     * Generate a random seat info (e.g., "A12", "B34")
     */
    private fun generateSeatInfo(): String {
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H")
        val seats = (1..50).random()
        return "${rows.random()}$seats"
    }
    
    /**
     * Load tickets from database for current user
     * Requires events list to reconstruct EventTicket objects
     */
    fun loadTicketsFromDatabase(context: Context, allEvents: List<com.example.ticketizz.model.Event>): List<Ticket> {
        val userId = UserSession.getCurrentUserId() ?: return emptyList()
        
        return try {
            val dbHelper = DatabaseHelper(context)
            
            val ticketDataList = dbHelper.getUserTickets(userId)
            val tickets = mutableListOf<Ticket>()
            
            ticketDataList.forEach { ticketData ->
                val ticketType = ticketData["ticketType"]
                val ticketId = ticketData["ticketId"]
                val purchaseDate = ticketData["purchaseDate"]
                
                if (ticketId == null || purchaseDate == null) {
                    android.util.Log.w("TicketManager", "Skipping ticket with missing data")
                    return@forEach
                }
                
                when (ticketType) {
                    "EVENT" -> {
                        val eventId = ticketData["eventId"]
                        val seatInfo = ticketData["seatInfo"]
                        val qrCodeText = ticketData["qrCodeText"]
                        
                        if (eventId != null && seatInfo != null && qrCodeText != null) {
                            val event = allEvents.find { it.id == eventId }
                            if (event != null) {
                                tickets.add(
                                    EventTicket(
                                        ticketId = ticketId,
                                        purchaseDate = purchaseDate,
                                        event = event,
                                        seatInfo = seatInfo,
                                        qrCodeText = qrCodeText
                                    )
                                )
                            }
                        }
                    }
                    "TRANSPORT" -> {
                        val from = ticketData["fromLocation"]
                        val to = ticketData["toLocation"]
                        val transportType = ticketData["transportType"]
                        
                        if (from != null && to != null && transportType != null) {
                            tickets.add(
                                TransportTicket(
                                    ticketId = ticketId,
                                    purchaseDate = purchaseDate,
                                    from = from,
                                    to = to,
                                    transportType = transportType
                                )
                            )
                        }
                    }
                }
            }
            
            tickets
        } catch (e: Exception) {
            android.util.Log.e("TicketManager", "Error loading tickets from database: ${e.message}", e)
            emptyList()
        }
    }
}

