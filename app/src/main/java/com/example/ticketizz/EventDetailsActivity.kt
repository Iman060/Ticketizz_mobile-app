package com.example.ticketizz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketizz.data.FakeDataStore
import com.example.ticketizz.model.Event
import java.util.Locale

/**
 * Event Details Activity - Displays full details of a selected event
 * Receives Event from Intent (from HomeFragment)
 * Allows navigation to PurchaseActivity to buy tickets
 */
class EventDetailsActivity : AppCompatActivity() {

    // Current event being displayed
    private var currentEvent: Event? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_details)

        // --- Find Views by ID ---
        val eventImage: ImageView = findViewById(R.id.eventImage)
        val eventTitle: TextView = findViewById(R.id.eventTitle)
        val eventDate: TextView = findViewById(R.id.eventDate)
        val eventLocation: TextView = findViewById(R.id.eventLocation)
        val eventPrice: TextView = findViewById(R.id.eventPrice)
        val bottomPrice: TextView = findViewById(R.id.bottomPrice)
        val eventDescription: TextView = findViewById(R.id.eventDescription)
        val eventCategory: TextView = findViewById(R.id.eventCategory)
        val eventOrganizer: TextView = findViewById(R.id.eventOrganizer)
        val eventAgeRestriction: TextView = findViewById(R.id.eventAgeRestriction)
        val eventDuration: TextView = findViewById(R.id.eventDuration)
        val buyTicketButton: Button = findViewById(R.id.buyTicketButton)
        val backButton: ImageView = findViewById(R.id.btnBack)
        val btnShare: ImageView = findViewById(R.id.btnShare)
        val btnFavorite: ImageView = findViewById(R.id.btnFavorite)

        // --- Get Event from Intent ---
        // Support both EVENT_ID (legacy) and EVENT_EXTRA (Parcelable)
        val eventId = intent.getStringExtra("EVENT_ID")
        currentEvent = if (eventId != null) {
            // Legacy: fetch from FakeDataStore by ID
            FakeDataStore.getEventById(eventId)
        } else {
            // New: get Parcelable Event from Intent
            // Handle API level compatibility (API 33+ uses new method, older uses deprecated)
            try {
                @SuppressLint("NewApi")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra("EVENT_EXTRA", Event::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra<Event>("EVENT_EXTRA")
                }
            } catch (e: Exception) {
                // If Parcelable fails, try to get event ID from extras
                val fallbackId = intent.getStringExtra("eventId") ?: intent.getStringExtra("EVENT_ID")
                fallbackId?.let { FakeDataStore.getEventById(it) }
            }
        }

        // Validate event exists - if not, try to get first event as fallback for testing
        if (currentEvent == null) {
            // Try to get first event from FakeDataStore as fallback
            val allEvents = FakeDataStore.getAllEvents()
            if (allEvents.isNotEmpty()) {
                currentEvent = allEvents.first()
                Toast.makeText(this, "Using default event", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, getString(R.string.event_not_found), Toast.LENGTH_SHORT).show()
                finish()
                return
            }
        }

        // --- Populate UI with Event Data ---
        currentEvent?.let { event ->
            // Load event poster image (dynamic resource loading)
            @SuppressLint("DiscouragedApi")
            val imageResId = resources.getIdentifier(event.posterImage, "drawable", packageName)
            if (imageResId != 0) {
                eventImage.setImageResource(imageResId)
            } else {
                // Fallback image if poster not found
                eventImage.setImageResource(R.drawable.ic_lock)
            }
            
            // Display event information
            eventTitle.text = event.title
            eventDate.text = getString(R.string.event_date_time, event.date, event.time)
            eventLocation.text = event.location
            val priceText = String.format(Locale.getDefault(), getString(R.string.event_price_format), event.price)
            eventPrice.text = priceText
            bottomPrice.text = priceText
            eventDescription.text = event.description
            
            // Display category
            eventCategory.text = event.category.name
            
            // Set default values for additional info (can be enhanced with actual data)
            eventOrganizer.text = "Event Organizer"
            eventAgeRestriction.text = "All Ages"
            eventDuration.text = "2 hours"
        }

        // --- Click Listeners ---
        
        // Buy Ticket button - navigates to PurchaseActivity
        buyTicketButton.setOnClickListener {
            currentEvent?.let { event ->
                val intent = Intent(this, PurchaseActivity::class.java)
                intent.putExtra("EVENT_EXTRA", event)
                // Also pass event ID as fallback
                intent.putExtra("EVENT_ID", event.id)
                startActivity(intent)
            }
        }

        // Back button
        backButton.setOnClickListener {
            finish()
        }

        // Share button
        btnShare.setOnClickListener {
            currentEvent?.let { event ->
                val shareText = "Check out this event: ${event.title}\n" +
                        "Date: ${event.date} at ${event.time}\n" +
                        "Location: ${event.location}\n" +
                        "Price: ${String.format(Locale.getDefault(), getString(R.string.event_price_format), event.price)}"
                
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                startActivity(Intent.createChooser(shareIntent, "Share Event"))
            }
        }

        // Favorite button
        var isFavorite = false
        btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            // TODO: Implement favorite functionality with database
            // For now, just show toast
            Toast.makeText(
                this,
                if (isFavorite) "Added to favorites" else "Removed from favorites",
                Toast.LENGTH_SHORT
            ).show()
            
            // Update icon (you can add different icons for favorite/unfavorite)
            // btnFavorite.setImageResource(if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite)
        }
    }
}
