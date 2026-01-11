package com.example.ticketizz.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.EventDetailsActivity
import com.example.ticketizz.R
import com.example.ticketizz.adapter.EventAdapter
import com.example.ticketizz.api.EventsApiClient
import com.example.ticketizz.data.EventMapper
import com.example.ticketizz.data.UserSession
import com.example.ticketizz.model.Event
import com.example.ticketizz.model.EventCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Home Fragment - Displays events fetched from remote API
 * Features: Search, category filtering, navigation to event details
 */
class HomeFragment : Fragment() {

    // UI Components
    private lateinit var searchView: SearchView
    private lateinit var rvEvents: RecyclerView
    private lateinit var eventAdapter: EventAdapter
    private lateinit var tvWelcome: TextView
    private lateinit var tvWelcomeSubtitle: TextView
    private lateinit var tvEventCount: TextView
    private lateinit var tvCategoryCount: TextView
    private lateinit var tvEventCountBadge: TextView
    private lateinit var ivNotification: ImageView
    private lateinit var btnPromo: Button
    
    // Data: All events from API (used for filtering)
    private var allEvents: List<Event> = listOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Initialize UserSession if needed
        context?.let { UserSession.initialize(it) }

        // Initialize UI components
        findViews(view)
        setupRecyclerView()
        setupSearchView()
        setupCategoryButtons(view)

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Fetch events from API when view is created
        fetchEventsFromApi()
    }

    /**
     * Fetches events from remote API using Retrofit
     * Uses coroutines for asynchronous network call
     */
    private fun fetchEventsFromApi() {
        CoroutineScope(Dispatchers.IO).launch {
            try {                                         //<-------------------ERROR HANDLING
                // Make API call on background thread
                val response = EventsApiClient.apiService.getAllEvents() // <-------------------------------- API CALL
                
                // Switch to main thread for UI updates
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        // Convert API DTOs to domain models
                        val eventDtos = response.body()!!
                        allEvents = EventMapper.toEventList(eventDtos)
                        eventAdapter.updateEvents(allEvents)
                        updateEventCounts()
                    } else {
                        // API returned error response
                        showError("Failed to load events. Please try again.")
                        allEvents = emptyList()
                        eventAdapter.updateEvents(emptyList())
                        updateEventCounts()
                    }
                }
            } catch (e: Exception) {
                // Network error or exception
                withContext(Dispatchers.Main) {
                    showError("No internet connection. Please check your network.")
                    allEvents = emptyList()
                    eventAdapter.updateEvents(emptyList())
                    updateEventCounts()
                }
            }
        }
    }

    /**
     * Display error message to user
     */
    private fun showError(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    /**
     * Find and initialize view references
     */
    private fun findViews(view: View) {
        searchView = view.findViewById(R.id.searchView)
        rvEvents = view.findViewById(R.id.rvEvents)
        tvWelcome = view.findViewById(R.id.tvWelcome)
        tvWelcomeSubtitle = view.findViewById(R.id.tvWelcomeSubtitle)
        tvEventCount = view.findViewById(R.id.tvEventCount)
        tvCategoryCount = view.findViewById(R.id.tvCategoryCount)
        tvEventCountBadge = view.findViewById(R.id.tvEventCountBadge)
        ivNotification = view.findViewById(R.id.ivNotification)
        btnPromo = view.findViewById(R.id.btnPromo)
        
        // Setup welcome message with user name if available
        setupWelcomeMessage()
        
        // Setup notification icon click
        ivNotification.setOnClickListener {
            Toast.makeText(context, "Notifications coming soon!", Toast.LENGTH_SHORT).show()
        }
        
        // Setup promo button click
        btnPromo.setOnClickListener {
            Toast.makeText(context, "Promo code: SAVE10", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * Setup welcome message with user name
     */
    private fun setupWelcomeMessage() {
        val userName = UserSession.getCurrentUser()?.name
        if (userName != null) {
            tvWelcome.text = "Welcome back, $userName!"
        } else {
            tvWelcome.text = getString(R.string.welcome_back)
        }
    }
    
    /**
     * Update event count displays
     */
    private fun updateEventCounts() {
        val eventCount = allEvents.size
        tvEventCount.text = eventCount.toString()
        tvEventCountBadge.text = eventCount.toString()
        
        // Count unique categories
        val uniqueCategories = allEvents.map { it.category }.distinct().size
        tvCategoryCount.text = uniqueCategories.toString()
    }

    /**
     * Setup RecyclerView with adapter and click listener
     * Clicking an event navigates to EventDetailsActivity
     */
    private fun setupRecyclerView() {
        eventAdapter = EventAdapter(listOf()) { event ->
            // Navigate to event details when item clicked
            val intent = Intent(activity, EventDetailsActivity::class.java).apply {
                putExtra("EVENT_EXTRA", event)
                // Also pass event ID as fallback
                putExtra("EVENT_ID", event.id)
            }
            startActivity(intent)
        }
        rvEvents.layoutManager = LinearLayoutManager(context)
        rvEvents.adapter = eventAdapter
    }

    /**
     * Setup search functionality
     * Filters events as user types
     */
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterEvents(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Filter in real-time as user types
                filterEvents(newText)
                return true
            }
        })
    }

    /**
     * Filter events by search query (title or location)
     */
    private fun filterEvents(query: String?) {
        val filteredList = if (query.isNullOrBlank()) {
            // Show all events if search is empty
            allEvents
        } else {
            // Filter by title or location (case-insensitive)
            allEvents.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.location.contains(query, ignoreCase = true)
            }
        }
        eventAdapter.updateEvents(filteredList)
        // Update badge with filtered count
        tvEventCountBadge.text = filteredList.size.toString()
    }

    /**
     * Setup category filter buttons
     */
    private fun setupCategoryButtons(view: View) {
        val btnAllEvents: Button = view.findViewById(R.id.btnAllEvents)
        val btnFootball: Button = view.findViewById(R.id.btnFootball)
        val btnBasketball: Button = view.findViewById(R.id.btnBasketball)
        val btnMusic: Button = view.findViewById(R.id.btnMusic)
        val btnTheatre: Button = view.findViewById(R.id.btnTheatre)
        val btnSports: Button = view.findViewById(R.id.btnSports)

        // Set click listeners for each category button
        btnAllEvents.setOnClickListener { filterByCategory(null) }
        btnFootball.setOnClickListener { filterByCategory(EventCategory.FOOTBALL) }
        btnBasketball.setOnClickListener { filterByCategory(EventCategory.BASKETBALL) }
        btnMusic.setOnClickListener { filterByCategory(EventCategory.MUSIC) }
        btnTheatre.setOnClickListener { filterByCategory(EventCategory.THEATRE) }
        btnSports.setOnClickListener { filterByCategory(EventCategory.SPORTS) }
    }

    /**
     * Filter events by category
     */
    private fun filterByCategory(category: EventCategory?) {
        val filteredList = if (category == null) {
            // Show all events
            allEvents
        } else {
            // Filter by specific category enum
            allEvents.filter { it.category == category }
        }
        eventAdapter.updateEvents(filteredList)
        // Update badge with filtered count
        tvEventCountBadge.text = filteredList.size.toString()
    }
}
