package com.example.ticketizz.ui.mytickets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.R
import com.example.ticketizz.adapter.TicketAdapter
import com.example.ticketizz.data.FakeDataStore
import com.example.ticketizz.model.EventTicket
import com.example.ticketizz.model.Ticket
import java.util.UUID

class MyTicketsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_my_tickets, container, false)
        val recyclerView: RecyclerView = view.findViewById(R.id.rvMyTickets) // Corrected ID

        // This dummy data would come from the DatabaseHelper in a real app
        val myTickets = createDummyTicketList()

        val ticketAdapter = TicketAdapter(myTickets) { ticket ->
            Toast.makeText(context, "${ticket.getTicketType()} with ID ${ticket.ticketId} clicked!", Toast.LENGTH_SHORT).show()
            // TODO: Navigate to PurchasedTicketDetailsActivity if needed
        }

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = ticketAdapter

        return view
    }

    private fun createDummyTicketList(): List<Ticket> {
        val event1 = FakeDataStore.getEventById("1")!!
        val event3 = FakeDataStore.getEventById("3")!!

        return listOf(
            EventTicket(
                ticketId = UUID.randomUUID().toString().substring(0, 8).uppercase(),
                purchaseDate = "2024-07-20",
                event = event1,
                seatInfo = "Section C, Row 14, Seat 5",
                qrCodeText = "TICKET-1-C14-5"
            ),
            EventTicket(
                ticketId = UUID.randomUUID().toString().substring(0, 8).uppercase(),
                purchaseDate = "2024-07-22",
                event = event3,
                seatInfo = "General Admission",
                qrCodeText = "TICKET-3-GA-1"
            )
        )
    }
}
