package com.example.ticketizz.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketizz.R
import com.example.ticketizz.model.EventTicket
import com.example.ticketizz.model.Ticket
import com.example.ticketizz.model.TransportTicket

class TicketDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ticket_details)

        // Get ticket from Intent with API compatibility
        @SuppressLint("NewApi")
        val ticket = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("TICKET_EXTRA", Ticket::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Ticket>("TICKET_EXTRA")
        }

        if (ticket == null) {
            Toast.makeText(this, "Ticket not found!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val tvTicketInfo = findViewById<TextView>(R.id.tvTicketInfo)
        val btnShare = findViewById<Button>(R.id.btnShare)

        val ticketDetailsText = when (ticket) {
            is EventTicket -> {
                "Type: ${ticket.getTicketType()}\nEvent: ${ticket.event.title}\nSeat: ${ticket.seatInfo}"
            }
            is TransportTicket -> {
                "Type: ${ticket.getTicketType()}\nFrom: ${ticket.from}\nTo: ${ticket.to}\nTransport: ${ticket.transportType}"
            }
            else -> {
                "Ticket details unavailable"
            }
        }

        tvTicketInfo.text = ticketDetailsText

        btnShare.setOnClickListener {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Check out my ticket!\n\n$ticketDetailsText")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share Ticket via"))
        }
    }
}
