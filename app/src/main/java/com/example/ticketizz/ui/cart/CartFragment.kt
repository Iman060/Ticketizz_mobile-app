package com.example.ticketizz.ui.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ticketizz.R
import com.example.ticketizz.api.EventsApiClient
import com.example.ticketizz.data.CartManager
import com.example.ticketizz.data.EventMapper
import com.example.ticketizz.data.TicketManager
import com.example.ticketizz.model.CartItem
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Cart Fragment - Displays user's cart items loaded from SQLite
 * Cart items are stored as (userId, eventId, quantity) in database
 * Event details are fetched from API and matched with cart data
 */
class CartFragment : Fragment() {

    // UI Components
    private lateinit var recyclerView: RecyclerView
    private lateinit var cartAdapter: CartAdapter
    private lateinit var totalPriceText: TextView
    private lateinit var subtotalText: TextView
    private lateinit var taxText: TextView
    private lateinit var discountText: TextView
    private lateinit var discountLayout: View
    private lateinit var itemCountText: TextView
    private lateinit var emptyCartView: View
    private lateinit var promoCodeInput: com.google.android.material.textfield.TextInputEditText
    
    // Discount state
    private var appliedDiscount: Double = 0.0
    private val TAX_RATE = 0.10 // 10% tax

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)

        // Initialize views
        recyclerView = view.findViewById(R.id.rvCartItems)
        totalPriceText = view.findViewById(R.id.tvTotalPrice)
        subtotalText = view.findViewById(R.id.tvSubtotal)
        taxText = view.findViewById(R.id.tvTax)
        discountText = view.findViewById(R.id.tvDiscount)
        discountLayout = view.findViewById(R.id.llDiscount)
        itemCountText = view.findViewById(R.id.tvItemCount)
        emptyCartView = view.findViewById(R.id.llEmptyCart)
        promoCodeInput = view.findViewById(R.id.etPromoCode)
        
        val checkoutButton: MaterialButton = view.findViewById(R.id.btnPurchase)
        val continueShoppingButton: MaterialButton = view.findViewById(R.id.btnContinueShopping)
        val browseEventsButton: MaterialButton = view.findViewById(R.id.btnBrowseEvents)
        val applyPromoButton: MaterialButton = view.findViewById(R.id.btnApplyPromo)

        setupRecyclerView()

        // Checkout button: saves tickets and navigates to My Tickets
        checkoutButton.setOnClickListener {
            val cartItems = CartManager.getCartItems()
            if (cartItems.isNotEmpty()) {
                context?.let { ctx ->
                    // Save tickets to database
                    TicketManager.saveTicketsFromCart(ctx, cartItems)
                    
                    // Clear cart from database
                    CartManager.clearCart(ctx)
                    
                    // Reload to show empty cart
                    loadCartFromDatabase()
                    appliedDiscount = 0.0
                    promoCodeInput.setText("")
                    discountLayout.visibility = View.GONE
                    
                    Toast.makeText(context, "Purchase complete! Your tickets are saved.", Toast.LENGTH_SHORT).show()
                    
                    // Navigate to My Tickets page
                    navigateToMyTickets()
                }
            } else {
                Toast.makeText(context, "Your cart is empty.", Toast.LENGTH_SHORT).show()
            }
        }
        
        // Continue Shopping button
        continueShoppingButton.setOnClickListener {
            // Navigate to home (this will be handled by the parent activity/fragment)
            activity?.onBackPressed()
        }
        
        // Browse Events button (in empty state)
        browseEventsButton.setOnClickListener {
            // Navigate to home
            activity?.onBackPressed()
        }
        
        // Apply Promo Code button
        applyPromoButton.setOnClickListener {
            val promoCode = promoCodeInput.text.toString().trim()
            if (promoCode.isNotEmpty()) {
                // Simple promo code logic (10% discount for "SAVE10")
                if (promoCode.uppercase() == "SAVE10") {
                    val cartItems = CartManager.getCartItems()
                    val subtotal = cartItems.sumOf { it.totalPrice }
                    appliedDiscount = subtotal * 0.10
                    discountLayout.visibility = View.VISIBLE
                    updatePriceBreakdown()
                    Toast.makeText(context, "Promo code applied! 10% discount.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Invalid promo code.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "Please enter a promo code.", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Load cart items from database when view is created
        loadCartFromDatabase()
    }

    /**
     * Setup RecyclerView with adapter
     * Clicking remove button deletes item from cart (database)
     */
    private fun setupRecyclerView() {
        cartAdapter = CartAdapter(
            emptyList(),
            onRemoveClicked = { cartItem ->
                // Remove item from cart (updates database)
                context?.let { ctx ->
                    CartManager.removeFromCart(ctx, cartItem)
                    // Reload cart to reflect changes
                    loadCartFromDatabase()
                    Toast.makeText(context, "Item removed from cart", Toast.LENGTH_SHORT).show()
                }
            },
            onQuantityChanged = { cartItem, newQuantity ->
                // Update quantity in cart (updates database)
                context?.let { ctx ->
                    CartManager.updateCartItemQuantity(ctx, cartItem.event.id, newQuantity)
                    // Reload cart to reflect changes
                    loadCartFromDatabase()
                }
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = cartAdapter
    }

    /**
     * Load cart items from SQLite database
     * Process:
     * 1. Fetch all events from API (needed to match eventIds with Event objects)
     * 2. Load cart data from database (eventId, quantity pairs)
     * 3. Match eventIds with Event objects from API
     * 4. Update UI with cart items
     */
    private fun loadCartFromDatabase() {
        if (context == null) return
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Step 1: Fetch events from API (needed to match with cart data)
                val response = EventsApiClient.apiService.getAllEvents()
                
                withContext(Dispatchers.Main) {
                    if (context == null) return@withContext
                    
                    if (response.isSuccessful && response.body() != null) {
                        try {
                            // Step 2: Convert API DTOs to domain models
                            val eventDtos = response.body()!!
                            val allEvents = EventMapper.toEventList(eventDtos)
                            
                            // Step 3: Load cart from database and match with events
                            context?.let { ctx ->
                                // This matches eventIds from DB with Event objects from API
                                CartManager.loadCartFromDatabase(ctx, allEvents)
                                // Step 4: Update UI
                                updateCartView()
                            }
                        } catch (e: Exception) {
                            // Error processing events
                            showError("Error loading cart items: ${e.message}")
                            updateCartView()
                        }
                    } else {
                        // API error - show error but still update UI (may show empty cart)
                        showError("Failed to load cart items. Please check your connection.")
                        updateCartView()
                    }
                }
            } catch (e: Exception) {
                // Network error or other exception
                withContext(Dispatchers.Main) {
                    if (context == null) return@withContext
                    // Show error but don't crash - just show empty cart
                    showError("No internet connection. Cannot load cart items.")
                    updateCartView()
                }
            }
        }
    }

    /**
     * Update UI with current cart items and calculate total price
     */
    private fun updateCartView() {
        val cartItems = CartManager.getCartItems()
        cartAdapter.updateCart(cartItems)
        
        // Update item count badge
        val itemCount = cartItems.sumOf { it.quantity }
        itemCountText.text = itemCount.toString()
        
        // Show/hide empty state
        if (cartItems.isEmpty()) {
            emptyCartView.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            appliedDiscount = 0.0
            discountLayout.visibility = View.GONE
            promoCodeInput.setText("")
        } else {
            emptyCartView.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
        
        updatePriceBreakdown()
    }
    
    /**
     * Calculate and update price breakdown (subtotal, tax, discount, total)
     */
    private fun updatePriceBreakdown() {
        val cartItems = CartManager.getCartItems()
        val subtotal = cartItems.sumOf { it.totalPrice }
        
        // Recalculate discount if promo code is still applied
        if (appliedDiscount > 0 && subtotal > 0) {
            // Recalculate discount based on current subtotal
            appliedDiscount = subtotal * 0.10
        } else if (subtotal == 0.0) {
            appliedDiscount = 0.0
            discountLayout.visibility = View.GONE
        }
        
        val tax = (subtotal - appliedDiscount) * TAX_RATE
        val total = subtotal - appliedDiscount + tax
        
        subtotalText.text = String.format("$%.2f", subtotal)
        taxText.text = String.format("$%.2f", tax)
        
        if (appliedDiscount > 0) {
            discountText.text = String.format("-$%.2f", appliedDiscount)
            discountLayout.visibility = View.VISIBLE
        } else {
            discountLayout.visibility = View.GONE
        }
        
        totalPriceText.text = String.format("$%.2f", total)
    }
    
    /**
     * Display error message to user
     */
    private fun showError(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
    
    /**
     * Navigate to My Tickets page using bottom navigation
     */
    private fun navigateToMyTickets() {
        activity?.let { act ->
            val bottomNav = act.findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav?.selectedItemId = R.id.nav_tickets
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload cart when fragment becomes visible (e.g., returning from another screen)
        loadCartFromDatabase()
    }
}
