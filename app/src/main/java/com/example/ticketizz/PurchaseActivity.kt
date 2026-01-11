package com.example.ticketizz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketizz.data.CartManager
import com.example.ticketizz.model.Event
import com.google.android.material.button.MaterialButton
import java.util.Locale

/**
 * Purchase Activity - Allows user to select quantity and add event to cart
 * Receives Event from Intent (from EventDetailsActivity)
 * Saves cart item to SQLite database via CartManager
 */
class PurchaseActivity : AppCompatActivity() {

    // Current event being purchased
    private var currentEvent: Event? = null
    // Selected quantity (default: 1)
    private var quantity = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_purchase)

        // --- Find Views by ID ---
        val eventImage: ImageView = findViewById(R.id.ivEventImage)
        val eventTitle: TextView = findViewById(R.id.tvEventName)
        val eventDate: TextView = findViewById(R.id.tvEventDate)
        val eventLocation: TextView = findViewById(R.id.tvEventLocation)
        val eventPrice: TextView = findViewById(R.id.tvPrice)
        val quantityText: TextView = findViewById(R.id.tvQuantity)
        val totalPriceText: TextView = findViewById(R.id.tvTotalPrice)
        val btnIncrease: MaterialButton = findViewById(R.id.btnIncrease)
        val btnDecrease: MaterialButton = findViewById(R.id.btnDecrease)
        val btnAddToCart: MaterialButton = findViewById(R.id.btnAddToCart)
        val btnBack: ImageView = findViewById(R.id.ivClose)

        // --- Get Event from Intent ---
        // Handle API level compatibility for getParcelableExtra
        try {
        @SuppressLint("NewApi")
        currentEvent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            // API 33+ uses new method
            intent.getParcelableExtra("EVENT_EXTRA", Event::class.java)
        } else {
            // Older APIs use deprecated method
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Event>("EVENT_EXTRA")
        }
        } catch (e: Exception) {
            // If Parcelable fails, try to get event ID from extras
            val eventId = intent.getStringExtra("EVENT_ID")
            currentEvent = eventId?.let { 
                com.example.ticketizz.data.FakeDataStore.getEventById(it) 
            }
        }
        
        // If still null, try to get from EVENT_ID directly
        if (currentEvent == null) {
            val eventId = intent.getStringExtra("EVENT_ID")
            currentEvent = eventId?.let { 
                com.example.ticketizz.data.FakeDataStore.getEventById(it) 
            }
        }

        // Validate event exists - if not, try to get first event as fallback for testing
        if (currentEvent == null) {
            // Try to get first event from FakeDataStore as fallback
            val allEvents = com.example.ticketizz.data.FakeDataStore.getAllEvents()
            if (allEvents.isNotEmpty()) {
                currentEvent = allEvents.first()
                Toast.makeText(this, "Using default event", Toast.LENGTH_SHORT).show()
            } else {
            Toast.makeText(this, "Event not found!", Toast.LENGTH_SHORT).show()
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
            
            eventTitle.text = event.title
            eventDate.text = getString(R.string.event_date_time, event.date, event.time)
            eventLocation.text = event.location
            eventPrice.text = String.format(Locale.getDefault(), "$%.2f", event.price)
            quantityText.text = quantity.toString()
            updateTotalPrice(totalPriceText)
        }

        // --- Click Listeners ---
        
        // Increase quantity button
        btnIncrease.setOnClickListener {
            quantity++
            quantityText.text = quantity.toString()
            updateTotalPrice(totalPriceText)
        }

        // Decrease quantity button (minimum: 1)
        btnDecrease.setOnClickListener {
            if (quantity > 1) {
                quantity--
                quantityText.text = quantity.toString()
                updateTotalPrice(totalPriceText)
            }
        }

        // Add to cart button - saves to SQLite database
        btnAddToCart.setOnClickListener {
            currentEvent?.let {
                // Save cart item to database (via CartManager)
                CartManager.addToCart(this, it, quantity)
                Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show()
                finish() // Return to previous screen
            }
        }

        // Back button
        btnBack.setOnClickListener {
            finish()
        }
    }

    /**
     * Calculate and update total price display
     * Total = event price × quantity
     */
    private fun updateTotalPrice(totalPriceText: TextView) {
        currentEvent?.let {
            val totalPrice = it.price * quantity
            totalPriceText.text = String.format("Total: $%.2f", totalPrice)
        }
    }
}
