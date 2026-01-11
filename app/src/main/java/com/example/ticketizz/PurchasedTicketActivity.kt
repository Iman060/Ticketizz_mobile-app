package com.example.ticketizz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketizz.model.EventTicket
import com.example.ticketizz.model.Ticket
import com.example.ticketizz.model.TransportTicket

class PurchasedTicketActivity : AppCompatActivity() {
    
    private var currentTicket: Ticket? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchased_ticket)

        // Find views
        val title = findViewById<TextView>(R.id.eventTitle)
        val date = findViewById<TextView>(R.id.eventDate)
        val ticketInfo = findViewById<TextView>(R.id.ticketInfo)
        val ticketId = findViewById<TextView>(R.id.ticketId)
        val eventImage = findViewById<ImageView>(R.id.eventImage)
        val ticketStatus = findViewById<TextView>(R.id.ticketStatus)
        val eventLocation = findViewById<TextView>(R.id.eventLocation)
        val purchaseDate = findViewById<TextView>(R.id.purchaseDate)
        val cardSeatInfo = findViewById<androidx.cardview.widget.CardView>(R.id.cardSeatInfo)
        val close = findViewById<ImageView>(R.id.ivClose)
        val btnDownload = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDownloadTicket)
        val btnShare = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnShareTicket)

        // Try to get ticket as Parcelable first
        currentTicket = try {
            @SuppressLint("NewApi")
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra("TICKET_EXTRA", Ticket::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra<Ticket>("TICKET_EXTRA")
            }
        } catch (e: Exception) {
            null
        }

        // If Parcelable failed, reconstruct from extras
        if (currentTicket == null) {
            val ticketType = intent.getStringExtra("ticketType")
            if (ticketType == "EVENT") {
                // Try to reconstruct EventTicket (would need event object, simplified for now)
                // For now, just use the string extras
            }
        }

        // Display ticket information
        when (val ticket = currentTicket) {
            is EventTicket -> {
                // Display EventTicket information
                title.text = ticket.event.title
                date.text = "${ticket.event.date} at ${ticket.event.time}"
                eventLocation.text = ticket.event.location
                ticketInfo.text = "Seat: ${ticket.seatInfo}"
                ticketId.text = ticket.ticketId
                purchaseDate.text = ticket.purchaseDate
                ticketStatus.text = getString(R.string.valid_ticket)
                cardSeatInfo.visibility = android.view.View.VISIBLE
                
                // Load event poster image
                @SuppressLint("DiscouragedApi")
                val imageResId = resources.getIdentifier(ticket.event.posterImage, "drawable", packageName)
                if (imageResId != 0) {
                    eventImage.setImageResource(imageResId)
                } else {
                    eventImage.setImageResource(R.drawable.ic_ticket)
                }
            }
            is TransportTicket -> {
                // Display TransportTicket information
                title.text = "${ticket.transportType} Ticket"
                date.text = ticket.purchaseDate
                eventLocation.text = "${ticket.from} → ${ticket.to}"
                ticketInfo.text = "From: ${ticket.from}\nTo: ${ticket.to}"
                ticketId.text = ticket.ticketId
                purchaseDate.text = ticket.purchaseDate
                ticketStatus.text = getString(R.string.valid_ticket)
                // Hide seat info card for transport tickets
                cardSeatInfo.visibility = android.view.View.GONE
                eventImage.setImageResource(R.drawable.ic_ticket)
            }
            null -> {
                // Fallback to string extras if Parcelable failed
                title.text = intent.getStringExtra("eventTitle") ?: "Ticket Details"
                date.text = intent.getStringExtra("eventDate") ?: "Date not available"
                eventLocation.text = intent.getStringExtra("eventLocation") ?: ""
                val ticketInfoText = intent.getStringExtra("ticketInfo") ?: ""
                ticketInfo.text = ticketInfoText
                ticketId.text = intent.getStringExtra("ticketId") ?: "N/A"
                purchaseDate.text = intent.getStringExtra("purchaseDate") ?: ""
                ticketStatus.text = getString(R.string.valid_ticket)
                
                // Show/hide seat info based on ticket type
                val ticketType = intent.getStringExtra("ticketType")
                cardSeatInfo.visibility = if (ticketType == "EVENT") android.view.View.VISIBLE else android.view.View.GONE
                
                // Try to load event poster if available
                val eventPoster = intent.getStringExtra("eventPoster")
                if (eventPoster != null) {
                    @SuppressLint("DiscouragedApi")
                    val imageResId = resources.getIdentifier(eventPoster, "drawable", packageName)
                    if (imageResId != 0) {
                        eventImage.setImageResource(imageResId)
                    }
                }
            }
        }

        // Close button
        close.setOnClickListener { finish() }

        // Download button
        btnDownload.setOnClickListener {
            Toast.makeText(this, "Download feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Share button
        btnShare.setOnClickListener {
            shareTicket()
        }
    }
    
    private fun shareTicket() {
        val shareText = when (val ticket = currentTicket) {
            is EventTicket -> {
                "Check out my ticket for ${ticket.event.title}!\n" +
                "Date: ${ticket.event.date} at ${ticket.event.time}\n" +
                "Location: ${ticket.event.location}\n" +
                "Seat: ${ticket.seatInfo}\n" +
                "Ticket ID: ${ticket.ticketId}"
            }
            is TransportTicket -> {
                "${ticket.transportType} Ticket\n" +
                "From: ${ticket.from}\n" +
                "To: ${ticket.to}\n" +
                "Ticket ID: ${ticket.ticketId}"
            }
            null -> {
                // Fallback
                "My Ticket\n" +
                intent.getStringExtra("eventTitle") + "\n" +
                intent.getStringExtra("ticketInfo")
            }
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Ticket"))
    }
}


