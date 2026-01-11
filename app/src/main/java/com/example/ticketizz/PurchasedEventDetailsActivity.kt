package com.example.ticketizz

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketizz.data.FakeDataStore
import com.example.ticketizz.model.EventTicket
import java.util.UUID

class PurchasedEventDetailsActivity : AppCompatActivity() {

    private var currentTicket: EventTicket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchased_event_details)

        // --- Find Views by ID ---
        val eventTitle: TextView = findViewById(R.id.eventTitle)
        val eventDateTime: TextView = findViewById(R.id.eventDate)
        val qrCode: ImageView = findViewById(R.id.ivQRCode)
        val qrCodeText: TextView = findViewById(R.id.tvQRCodeText)
        val btnBack: ImageView = findViewById(R.id.ivClose)

        // --- Get Ticket from Intent ---
        @SuppressLint("NewApi")
        currentTicket = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("TICKET_EXTRA", EventTicket::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<EventTicket>("TICKET_EXTRA")
        }

        // Fallback: Create dummy ticket for testing if none provided
        if (currentTicket == null) {
            val dummyEvent = FakeDataStore.getEventById("1") ?: FakeDataStore.getAllEvents().firstOrNull()
            if (dummyEvent != null) {
                currentTicket = EventTicket(
                    ticketId = UUID.randomUUID().toString().substring(0, 8).uppercase(),
                    purchaseDate = "2024-12-28",
                    event = dummyEvent,
                    seatInfo = "Section A, Row 10, Seat 5",
                    qrCodeText = "TICKET-${UUID.randomUUID().toString().substring(0, 8).uppercase()}"
                )
            }
        }

        if (currentTicket == null) {
            finish()
            return
        }

        // --- Populate UI with Ticket Data ---
        currentTicket?.let { ticket ->
            val event = ticket.event
            @SuppressLint("DiscouragedApi")
            val imageResId = resources.getIdentifier(event.posterImage, "drawable", packageName)
            val eventImage: ImageView? = findViewById(R.id.eventImage)
            if (eventImage != null) {
                if (imageResId != 0) {
                    eventImage.setImageResource(imageResId)
                } else {
                    eventImage.setImageResource(R.drawable.ic_lock)
                }
            }

            eventTitle.text = event.title
            eventDateTime.text = "${event.date} at ${event.time}"
            qrCodeText.text = ticket.qrCodeText

            qrCode.setImageResource(R.drawable.ic_qr_code)
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
