package com.example.ticketizz.ui.tickets

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.R
import com.example.ticketizz.adapter.TicketAdapter
import com.example.ticketizz.api.EventsApiClient
import com.example.ticketizz.data.EventMapper
import com.example.ticketizz.data.FakeDataStore
import com.example.ticketizz.data.TicketManager
import com.example.ticketizz.model.EventTicket
import com.example.ticketizz.model.Ticket
import com.example.ticketizz.model.TransportTicket
import com.example.ticketizz.PurchasedTicketActivity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * My Tickets Fragment - Displays user's purchased tickets
 * Currently uses dummy data (in real app, would load from database)
 * Clicking a ticket navigates to PurchasedTicketActivity
 */
class MyTicketsFragment : Fragment() {

    // UI Components
    private lateinit var rvMyTickets: RecyclerView
    private lateinit var ticketAdapter: TicketAdapter
    private lateinit var searchViewTickets: SearchView
    private lateinit var btnAllTickets: MaterialButton
    private lateinit var btnEventTickets: MaterialButton
    private lateinit var btnTransportTickets: MaterialButton
    private lateinit var tvTicketCount: TextView
    private lateinit var llEmptyState: LinearLayout
    
    // Data
    private var allTickets: List<Ticket> = emptyList() // <-------------------- LIST
    private var filteredTickets: List<Ticket> = emptyList()
    private var currentFilter: TicketFilter = TicketFilter.ALL

    enum class TicketFilter {
        ALL, EVENT, TRANSPORT
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_my_tickets, container, false)

        // Initialize UI components
        rvMyTickets = view.findViewById(R.id.rvMyTickets)
        searchViewTickets = view.findViewById(R.id.searchViewTickets)
        btnAllTickets = view.findViewById(R.id.btnAllTickets)
        btnEventTickets = view.findViewById(R.id.btnEventTickets)
        btnTransportTickets = view.findViewById(R.id.btnTransportTickets)
        tvTicketCount = view.findViewById(R.id.tvTicketCount)
        llEmptyState = view.findViewById(R.id.llEmptyState)

        // Initialize adapter with empty list (will be updated when tickets load)
        ticketAdapter = TicketAdapter(
            emptyList(),
            onItemClick = { ticket ->
                navigateToTicketDetails(ticket)
            },
            onShareClick = { ticket ->
                shareTicket(ticket)
            }
        )

        // Setup RecyclerView
        rvMyTickets.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ticketAdapter
        }

        // Setup filter buttons
        setupFilterButtons()

        // Setup search
        setupSearch()

        // Load tickets from database
        loadTicketsFromDatabase()

        return view
    }

    private fun setupFilterButtons() {
        btnAllTickets.setOnClickListener { filterTickets(TicketFilter.ALL) }
        btnEventTickets.setOnClickListener { filterTickets(TicketFilter.EVENT) }
        btnTransportTickets.setOnClickListener { filterTickets(TicketFilter.TRANSPORT) }
    }

    private fun setupSearch() {
        searchViewTickets.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterTickets(currentFilter, newText)
                return true
            }
        })
    }

    private fun filterTickets(filter: TicketFilter, searchQuery: String? = null) {
        currentFilter = filter

        // Apply filter
        filteredTickets = when (filter) {
            TicketFilter.ALL -> allTickets
            TicketFilter.EVENT -> allTickets.filterIsInstance<EventTicket>()
            TicketFilter.TRANSPORT -> allTickets.filterIsInstance<TransportTicket>()
        }

        // Apply search query
        if (!searchQuery.isNullOrBlank()) {
            filteredTickets = filteredTickets.filter { ticket ->
                when (ticket) {
                    is EventTicket -> {
                        ticket.event.title.contains(searchQuery, ignoreCase = true) ||
                        ticket.ticketId.contains(searchQuery, ignoreCase = true) ||
                        ticket.seatInfo.contains(searchQuery, ignoreCase = true)
                    }
                    is TransportTicket -> {
                        ticket.transportType.contains(searchQuery, ignoreCase = true) ||
                        ticket.from.contains(searchQuery, ignoreCase = true) ||
                        ticket.to.contains(searchQuery, ignoreCase = true) ||
                        ticket.ticketId.contains(searchQuery, ignoreCase = true)
                    }
                }
            }
        }

        // Update button states
        updateFilterButtonStates()

        // Update adapter
        ticketAdapter.updateTickets(filteredTickets)

        // Update UI
        updateTicketCount()
        updateEmptyState()
    }

    private fun updateFilterButtonStates() {
        val context = requireContext()
        
        // Update All Tickets button
        if (currentFilter == TicketFilter.ALL) {
            btnAllTickets.backgroundTintList = context.getColorStateList(R.color.accent)
            btnAllTickets.setTextColor(context.getColorStateList(R.color.white))
            btnAllTickets.strokeWidth = 0
        } else {
            btnAllTickets.backgroundTintList = context.getColorStateList(R.color.background_white)
            btnAllTickets.setTextColor(context.getColorStateList(R.color.text_secondary))
            btnAllTickets.strokeWidth = 1
        }

        // Update Event Tickets button
        if (currentFilter == TicketFilter.EVENT) {
            btnEventTickets.backgroundTintList = context.getColorStateList(R.color.accent)
            btnEventTickets.setTextColor(context.getColorStateList(R.color.white))
            btnEventTickets.strokeWidth = 0
        } else {
            btnEventTickets.backgroundTintList = context.getColorStateList(R.color.background_white)
            btnEventTickets.setTextColor(context.getColorStateList(R.color.text_secondary))
            btnEventTickets.strokeWidth = 1
        }

        // Update Transport Tickets button
        if (currentFilter == TicketFilter.TRANSPORT) {
            btnTransportTickets.backgroundTintList = context.getColorStateList(R.color.accent)
            btnTransportTickets.setTextColor(context.getColorStateList(R.color.white))
            btnTransportTickets.strokeWidth = 0
        } else {
            btnTransportTickets.backgroundTintList = context.getColorStateList(R.color.background_white)
            btnTransportTickets.setTextColor(context.getColorStateList(R.color.text_secondary))
            btnTransportTickets.strokeWidth = 1
        }
    }

    private fun updateTicketCount() {
        val count = filteredTickets.size
        tvTicketCount.text = "$count ${if (count == 1) "ticket" else "tickets"}"
    }

    private fun updateEmptyState() {
        llEmptyState.visibility = if (filteredTickets.isEmpty()) View.VISIBLE else View.GONE
        rvMyTickets.visibility = if (filteredTickets.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun navigateToTicketDetails(ticket: Ticket) {
        val intent = Intent(activity, PurchasedTicketActivity::class.java)
        
        // Pass the ticket as Parcelable for full data access
        intent.putExtra("TICKET_EXTRA", ticket)
        
        // Also pass individual fields for compatibility
        when (ticket) {
            is EventTicket -> {
                // Event ticket: pass event details
                intent.putExtra("eventTitle", ticket.event.title)
                intent.putExtra("eventDate", "${ticket.event.date} at ${ticket.event.time}")
                intent.putExtra("ticketInfo", "Seat: ${ticket.seatInfo}\nTicket ID: ${ticket.ticketId}")
                intent.putExtra("seatInfo", ticket.seatInfo)
                intent.putExtra("ticketId", ticket.ticketId)
                intent.putExtra("qrCodeText", ticket.qrCodeText)
                intent.putExtra("eventId", ticket.event.id)
                intent.putExtra("eventPoster", ticket.event.posterImage)
                intent.putExtra("eventLocation", ticket.event.location)
                intent.putExtra("purchaseDate", ticket.purchaseDate)
                intent.putExtra("ticketType", "EVENT")
            }
            is TransportTicket -> {
                // Transport ticket: pass transport details
                intent.putExtra("eventTitle", "${ticket.transportType} Ticket")
                intent.putExtra("eventDate", ticket.purchaseDate)
                intent.putExtra("ticketInfo", "From: ${ticket.from}\nTo: ${ticket.to}\nTicket ID: ${ticket.ticketId}")
                intent.putExtra("ticketId", ticket.ticketId)
                intent.putExtra("fromLocation", ticket.from)
                intent.putExtra("toLocation", ticket.to)
                intent.putExtra("transportType", ticket.transportType)
                intent.putExtra("purchaseDate", ticket.purchaseDate)
                intent.putExtra("ticketType", "TRANSPORT")
            }
        }
        
        startActivity(intent)
    }

    private fun shareTicket(ticket: Ticket) {
        val shareText = when (ticket) {
            is EventTicket -> {
                "Check out my ticket for ${ticket.event.title}!\n" +
                "Date: ${ticket.event.date} at ${ticket.event.time}\n" +
                "Seat: ${ticket.seatInfo}\n" +
                "Ticket ID: ${ticket.ticketId}"
            }
            is TransportTicket -> {
                "${ticket.transportType} Ticket\n" +
                "From: ${ticket.from}\n" +
                "To: ${ticket.to}\n" +
                "Ticket ID: ${ticket.ticketId}"
            }
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Ticket"))
    }

    /**
     * Load tickets from database for current user
     */
    private fun loadTicketsFromDatabase() {
        if (context == null) return
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Fetch events from API (needed to reconstruct EventTicket objects)
                val response = EventsApiClient.apiService.getAllEvents()
                
                withContext(Dispatchers.Main) {
                    if (context == null) return@withContext
                    
                    if (response.isSuccessful && response.body() != null) {
                        try {
                            // Convert API DTOs to domain models
                            val eventDtos = response.body()!!
                            val allEvents = EventMapper.toEventList(eventDtos)
                            
                            // Load tickets from database
                            context?.let { ctx ->
                                allTickets = TicketManager.loadTicketsFromDatabase(ctx, allEvents)
                                filteredTickets = allTickets
                                
                                // POLYMORPHISM DEMONSTRATION:
                                // List contains Ticket references, but actual objects are EventTicket and TransportTicket
                                // Calling getTicketDescription() on Ticket references - behavior depends on runtime type
                                if (allTickets.isNotEmpty()) {
                                    allTickets.forEach { ticket ->
                                        val description = ticket.getTicketDescription() // Calls EventTicket or TransportTicket version
                                        android.util.Log.d("Polymorphism", description)
                                    }
                                }
                                
                                // Update adapter with loaded tickets
                                ticketAdapter.updateTickets(filteredTickets)
                                
                                // Update UI
                                updateTicketCount()
                                updateEmptyState()
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("MyTicketsFragment", "Error loading tickets: ${e.message}", e)
                            showError("Error loading tickets: ${e.message}")
                            initializeEmptyState()
                        }
                    } else {
                        showError("Failed to load tickets. Please check your connection.")
                        initializeEmptyState()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (context == null) return@withContext
                    showError("No internet connection. Cannot load tickets.")
                    initializeEmptyState()
                }
            }
        }
    }
    
    /**
     * Initialize empty state when tickets cannot be loaded
     */
    private fun initializeEmptyState() {
        allTickets = emptyList()
        filteredTickets = emptyList()
        
        ticketAdapter.updateTickets(emptyList())
        updateTicketCount()
        updateEmptyState()
    }
    
    /**
     * Show error message
     */
    private fun showError(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
    
    override fun onResume() {
        super.onResume()
        // Reload tickets when fragment becomes visible
        loadTicketsFromDatabase()
    }
}
