package com.example.ticketizz.data
// Syncs cart between SQLite database and in-memory cache

import android.content.Context
import com.example.ticketizz.model.CartItem
import com.example.ticketizz.model.Event

/**
 * A singleton object to manage the shopping cart.
 * Now integrates with SQLite database for persistence.
 * 
 * Note: Methods now require Context for database operations.
 * Cart items are stored in database (userId, eventId, quantity) and
 * matched with Event objects from API when retrieved.
 */
object CartManager {

    // In-memory cache of cart items (with full Event objects)
    private val cartItems = mutableListOf<CartItem>() // <---------------- encapsulation

    /**
     * Add event to cart - saves to database
     * If item already exists, quantity is incremented
     * Updates both database (source of truth) and memory cache
     */
    fun addToCart(context: Context, event: Event, quantity: Int) {
        val userId = UserSession.getCurrentUserId() ?: return
        
        try {
            val dbHelper = DatabaseHelper(context)
            
            // Check if item already exists in memory cache
            val existingItem = cartItems.find { it.event.id == event.id }
            // Calculate new quantity (add to existing or use new quantity)
            val newQuantity = if (existingItem != null) {
                existingItem.quantity + quantity
            } else {
                quantity
            }
            
            // Save to database (source of truth)
            val success = dbHelper.addOrUpdateCartItem(userId, event.id, newQuantity)
            if (!success) {
                android.util.Log.e("CartManager", "Failed to save cart item to database")
                return
            }
            
            // Update memory cache for immediate UI updates
            if (existingItem != null) {
                existingItem.quantity = newQuantity
            } else {
                cartItems.add(CartItem(event, newQuantity))
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "Error adding to cart: ${e.message}", e)
        }
    }

    /**
     * Remove cart item - removes from database
     * Updates both database and memory cache
     */
    fun removeFromCart(context: Context, cartItem: CartItem) {
        val userId = UserSession.getCurrentUserId() ?: return
        
        try {
            val dbHelper = DatabaseHelper(context)
            // Remove from database
            val success = dbHelper.removeCartItem(userId, cartItem.event.id)
            if (success) {
                // Update memory cache only if database operation succeeded
                cartItems.remove(cartItem)
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "Error removing from cart: ${e.message}", e)
        }
    }
    
    /**
     * Update cart item quantity - updates database
     * Updates both database and memory cache
     */
    fun updateCartItemQuantity(context: Context, eventId: String, newQuantity: Int) {
        val userId = UserSession.getCurrentUserId() ?: return
        
        try {
            val dbHelper = DatabaseHelper(context)
            // Update in database
            val success = dbHelper.addOrUpdateCartItem(userId, eventId, newQuantity)
            if (success) {
                // Update memory cache only if database operation succeeded
                val existingItem = cartItems.find { it.event.id == eventId }
                if (existingItem != null) {
                    existingItem.quantity = newQuantity
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "Error updating cart item quantity: ${e.message}", e)
        }
    }

    /**
     * Get cart items from memory cache
     * IMPORTANT: Call loadCartFromDatabase() first to populate cache from database
     */
    fun getCartItems(): List<CartItem> {
        return cartItems.toList()
    }

    /**
     * Clear cart - clears database and memory cache
     * Used after checkout
     */
    fun clearCart(context: Context) {
        val userId = UserSession.getCurrentUserId() ?: return
        
        val dbHelper = DatabaseHelper(context)
        // Clear database
        dbHelper.clearCart(userId)
        
        // Clear memory cache
        cartItems.clear()
    }
    
    /**
     * Load cart items from database and match with events from API
     * Process:
     * 1. Get cart data from database (eventId, quantity pairs)
     * 2. Match eventIds with Event objects from API
     * 3. Rebuild CartItem objects and populate memory cache
     * 
     * Events must be fetched separately and passed here
     */
    fun loadCartFromDatabase(context: Context, allEvents: List<Event>) {
        val userId = UserSession.getCurrentUserId() ?: return
        
        try {
            val dbHelper = DatabaseHelper(context)
            // Get cart data from database: List of (eventId, quantity)
            val cartData = dbHelper.getCartItems(userId)
            
            // Clear current cache
            cartItems.clear()
            
            // Match eventIds with Event objects and rebuild cart items
            cartData.forEach { (eventId, quantity) ->
                val event = allEvents.find { it.id == eventId }
                if (event != null) {
                    // Create CartItem with full Event object
                    cartItems.add(CartItem(event, quantity))
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("CartManager", "Error loading cart from database: ${e.message}", e)
            cartItems.clear() // Clear cache on error
        }
    }
    
    /**
     * Clear memory cache (useful when user logs out)
     */
    fun clearCache() {
        cartItems.clear()
    }
}
