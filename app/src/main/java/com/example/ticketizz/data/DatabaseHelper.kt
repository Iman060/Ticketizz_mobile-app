package com.example.ticketizz.data
// Stores application state (users, cart). Does NOT store API data.

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import com.example.ticketizz.model.User
import java.util.UUID

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ticketizz.db" // <-------------------------------------
        private const val DATABASE_VERSION = 3 // Incremented to add tickets table

        // User Table
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_NAME = "name"
        private const val COLUMN_USER_EMAIL = "email"
        private const val COLUMN_USER_PASSWORD = "password"
        
        // Cart Table
        private const val TABLE_CART = "cart"
        private const val COLUMN_CART_ID = "id"
        private const val COLUMN_CART_USER_ID = "userId"
        private const val COLUMN_CART_EVENT_ID = "eventId"
        private const val COLUMN_CART_QUANTITY = "quantity"
        
        // Tickets Table
        private const val TABLE_TICKETS = "tickets"
        private const val COLUMN_TICKET_ID = "ticketId"
        private const val COLUMN_TICKET_USER_ID = "userId"
        private const val COLUMN_TICKET_TYPE = "ticketType" // "EVENT" or "TRANSPORT"
        private const val COLUMN_TICKET_EVENT_ID = "eventId" // For EventTicket
        private const val COLUMN_TICKET_SEAT_INFO = "seatInfo" // For EventTicket
        private const val COLUMN_TICKET_QR_CODE = "qrCodeText" // For EventTicket
        private const val COLUMN_TICKET_FROM = "fromLocation" // For TransportTicket
        private const val COLUMN_TICKET_TO = "toLocation" // For TransportTicket
        private const val COLUMN_TICKET_TRANSPORT_TYPE = "transportType" // For TransportTicket
        private const val COLUMN_TICKET_PURCHASE_DATE = "purchaseDate"
    }

    /**
     * Create database tables when database is first created
     */
    override fun onCreate(db: SQLiteDatabase) {
        // Create users table for user registration/login
        val createUserTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID TEXT PRIMARY KEY,
                $COLUMN_USER_NAME TEXT NOT NULL,
                $COLUMN_USER_EMAIL TEXT NOT NULL UNIQUE,
                $COLUMN_USER_PASSWORD TEXT NOT NULL
            );
            """
        db.execSQL(createUserTable)
        
        // Create cart table for storing cart items
        // Stores only: userId, eventId, quantity (NOT full event data)
        val createCartTable = """
            CREATE TABLE $TABLE_CART (
                $COLUMN_CART_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CART_USER_ID TEXT NOT NULL,
                $COLUMN_CART_EVENT_ID TEXT NOT NULL,
                $COLUMN_CART_QUANTITY INTEGER NOT NULL,
                UNIQUE($COLUMN_CART_USER_ID, $COLUMN_CART_EVENT_ID)
            );
            """
        db.execSQL(createCartTable)
        
        // Create tickets table for storing purchased tickets
        val createTicketsTable = """
            CREATE TABLE $TABLE_TICKETS (
                $COLUMN_TICKET_ID TEXT PRIMARY KEY,
                $COLUMN_TICKET_USER_ID TEXT NOT NULL,
                $COLUMN_TICKET_TYPE TEXT NOT NULL,
                $COLUMN_TICKET_EVENT_ID TEXT,
                $COLUMN_TICKET_SEAT_INFO TEXT,
                $COLUMN_TICKET_QR_CODE TEXT,
                $COLUMN_TICKET_FROM TEXT,
                $COLUMN_TICKET_TO TEXT,
                $COLUMN_TICKET_TRANSPORT_TYPE TEXT,
                $COLUMN_TICKET_PURCHASE_DATE TEXT NOT NULL
            );
            """
        db.execSQL(createTicketsTable)
    }

    /**
     * Handle database schema upgrades
     * Version 2: Added cart table
     * Version 3: Added tickets table
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // Add cart table for version 2
            val createCartTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_CART (
                    $COLUMN_CART_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                    $COLUMN_CART_USER_ID TEXT NOT NULL,
                    $COLUMN_CART_EVENT_ID TEXT NOT NULL,
                    $COLUMN_CART_QUANTITY INTEGER NOT NULL,
                    UNIQUE($COLUMN_CART_USER_ID, $COLUMN_CART_EVENT_ID)
                );
                """
            db.execSQL(createCartTable)
        }
        if (oldVersion < 3) {
            // Add tickets table for version 3
            val createTicketsTable = """
                CREATE TABLE IF NOT EXISTS $TABLE_TICKETS (
                    $COLUMN_TICKET_ID TEXT PRIMARY KEY,
                    $COLUMN_TICKET_USER_ID TEXT NOT NULL,
                    $COLUMN_TICKET_TYPE TEXT NOT NULL,
                    $COLUMN_TICKET_EVENT_ID TEXT,
                    $COLUMN_TICKET_SEAT_INFO TEXT,
                    $COLUMN_TICKET_QR_CODE TEXT,
                    $COLUMN_TICKET_FROM TEXT,
                    $COLUMN_TICKET_TO TEXT,
                    $COLUMN_TICKET_TRANSPORT_TYPE TEXT,
                    $COLUMN_TICKET_PURCHASE_DATE TEXT NOT NULL
                );
                """
            db.execSQL(createTicketsTable)
        }
    }

    /**
     * Register a new user
     * Returns true if successful, false otherwise
     */
    fun addUser(name: String, email: String, password: String): Boolean {
        return try {                                                          //<------ERROR HANDLING
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_USER_ID, UUID.randomUUID().toString())
                put(COLUMN_USER_NAME, name)
                put(COLUMN_USER_EMAIL, email)
                put(COLUMN_USER_PASSWORD, password) // In a real app, hash this!
            }
            val result = db.insert(TABLE_USERS, null, values)
            db.close()
            result != -1L
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding user: ${e.message}", e)
            false
        }
    }

    /**
     * Authenticate user by email and password
     * Returns User object if credentials match, null otherwise
     */
    fun checkUser(email: String, password: String): User? {
        return try {
            val db = this.readableDatabase
            val columns = arrayOf(COLUMN_USER_ID, COLUMN_USER_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PASSWORD)
            val selection = "$COLUMN_USER_EMAIL = ? AND $COLUMN_USER_PASSWORD = ?"
            val selectionArgs = arrayOf(email, password)

            val cursor: Cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)

            var user: User? = null
            if (cursor.moveToFirst()) {
                // User found - create User object from database row
                user = User(
                    id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                    password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD))
                )
            }
            cursor.close()
            db.close()
            user
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error checking user: ${e.message}", e)
            null
        }
    }

    /**
     * Get user by ID
     */
    fun getUserById(userId: String): User? {
        val db = this.readableDatabase
        val columns = arrayOf(COLUMN_USER_ID, COLUMN_USER_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PASSWORD)
        val selection = "$COLUMN_USER_ID = ?"
        val selectionArgs = arrayOf(userId)

        val cursor: Cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD))
            )
        }
        cursor.close()
        db.close()
        return user
    }

    /**
     * Update user name and email
     */
    fun updateUser(userId: String, name: String, email: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NAME, name)
            put(COLUMN_USER_EMAIL, email)
        }
        val result = db.update(
            TABLE_USERS,
            values,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId)
        ) > 0
        db.close()
        return result
    }

    /**
     * Update user password
     */
    fun updatePassword(userId: String, newPassword: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_PASSWORD, newPassword)
        }
        val result = db.update(
            TABLE_USERS,
            values,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId)
        ) > 0
        db.close()
        return result
    }
    
    // ========== Cart Methods ==========
    
    /**
     * Add or update cart item for a user
     * If item exists, quantity is updated; otherwise, new item is inserted
     * Only stores: userId, eventId, quantity (NOT full event JSON)
     * Returns true if successful, false otherwise
     */
    fun addOrUpdateCartItem(userId: String, eventId: String, quantity: Int): Boolean {
        return try {
            val db = this.writableDatabase
            
            // Check if item already exists in cart
            val cursor = db.query(
                TABLE_CART,
                arrayOf(COLUMN_CART_ID, COLUMN_CART_QUANTITY),
                "$COLUMN_CART_USER_ID = ? AND $COLUMN_CART_EVENT_ID = ?",
                arrayOf(userId, eventId),
                null, null, null
            )
            
            val exists = cursor.moveToFirst()
            cursor.close()
            
            // Prepare values for insert/update
            val values = ContentValues().apply {
                put(COLUMN_CART_USER_ID, userId)
                put(COLUMN_CART_EVENT_ID, eventId)
                put(COLUMN_CART_QUANTITY, quantity)
            }
            
            // Update existing item or insert new one
            val result = if (exists) {
                // Update existing item's quantity
                db.update(
                    TABLE_CART,
                    values,
                    "$COLUMN_CART_USER_ID = ? AND $COLUMN_CART_EVENT_ID = ?",
                    arrayOf(userId, eventId)
                ) > 0
            } else {
                // Insert new cart item
                db.insert(TABLE_CART, null, values) != -1L
            }
            
            // Log successful save (for exam demonstration)
            if (result) {
                Log.d("DB_CART", "Saved: user=$userId event=$eventId qty=$quantity")
            }
            
            db.close()
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error adding/updating cart item: ${e.message}", e)
            false
        }
    }
    
    /**
     * Get all cart items for a user
     * Returns list of pairs: (eventId, quantity)
     * Note: Event details must be fetched from API separately
     */
    fun getCartItems(userId: String): List<Pair<String, Int>> {
        return try {
            val db = this.readableDatabase
            val cartItems = mutableListOf<Pair<String, Int>>()
            
            // Query cart table for user's items
            val cursor = db.query(
                TABLE_CART,
                arrayOf(COLUMN_CART_EVENT_ID, COLUMN_CART_QUANTITY),
                "$COLUMN_CART_USER_ID = ?",
                arrayOf(userId),
                null, null, null
            )
            
            // Extract eventId and quantity from each row
            if (cursor.moveToFirst()) {
                do {
                    val eventId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CART_EVENT_ID))
                    val quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY))
                    cartItems.add(Pair(eventId, quantity))
                } while (cursor.moveToNext())
            }
            
            cursor.close()
            db.close()
            cartItems
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting cart items: ${e.message}", e)
            emptyList()
        }
    }
    
    /**
     * Remove a specific cart item for a user
     * Returns true if item was removed, false otherwise
     */
    fun removeCartItem(userId: String, eventId: String): Boolean {
        return try {
            val db = this.writableDatabase
            val result = db.delete(
                TABLE_CART,
                "$COLUMN_CART_USER_ID = ? AND $COLUMN_CART_EVENT_ID = ?",
                arrayOf(userId, eventId)
            ) > 0
            db.close()
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error removing cart item: ${e.message}", e)
            false
        }
    }
    
    /**
     * Clear all cart items for a user (e.g., after checkout)
     * Returns true if successful
     */
    fun clearCart(userId: String): Boolean {
        return try {
            val db = this.writableDatabase
            val result = db.delete(
                TABLE_CART,
                "$COLUMN_CART_USER_ID = ?",
                arrayOf(userId)
            ) >= 0
            db.close()
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error clearing cart: ${e.message}", e)
            false
        }
    }
    
    // ========== Tickets Methods ==========
    
    /**
     * Save a purchased ticket to the database
     * Returns true if successful
     */
    fun saveTicket(
        ticketId: String,
        userId: String,
        ticketType: String, // "EVENT" or "TRANSPORT"
        eventId: String? = null,
        seatInfo: String? = null,
        qrCodeText: String? = null,
        fromLocation: String? = null,
        toLocation: String? = null,
        transportType: String? = null,
        purchaseDate: String
    ): Boolean {
        return try {
            val db = this.writableDatabase
            val values = ContentValues().apply {
                put(COLUMN_TICKET_ID, ticketId)
                put(COLUMN_TICKET_USER_ID, userId)
                put(COLUMN_TICKET_TYPE, ticketType)
                put(COLUMN_TICKET_PURCHASE_DATE, purchaseDate)
                
                if (ticketType == "EVENT") {
                    put(COLUMN_TICKET_EVENT_ID, eventId)
                    put(COLUMN_TICKET_SEAT_INFO, seatInfo)
                    put(COLUMN_TICKET_QR_CODE, qrCodeText)
                } else if (ticketType == "TRANSPORT") {
                    put(COLUMN_TICKET_FROM, fromLocation)
                    put(COLUMN_TICKET_TO, toLocation)
                    put(COLUMN_TICKET_TRANSPORT_TYPE, transportType)
                }
            }
            
            val result = db.insert(TABLE_TICKETS, null, values) != -1L
            db.close()
            result
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error saving ticket: ${e.message}", e)
            false
        }
    }
    
    /**
     * Get all tickets for a user
     * Returns list of ticket data as maps (to be converted to Ticket objects)
     */
    fun getUserTickets(userId: String): List<Map<String, String?>> {
        return try {
            val db = this.readableDatabase
            val tickets = mutableListOf<Map<String, String?>>()
            
            val cursor = db.query(
                TABLE_TICKETS,
                null,
                "$COLUMN_TICKET_USER_ID = ?",
                arrayOf(userId),
                null, null,
                "$COLUMN_TICKET_PURCHASE_DATE DESC"
            )
            
            if (cursor.moveToFirst()) {
                do {
                    val ticketData = mapOf(
                        "ticketId" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TICKET_ID)),
                        "ticketType" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TICKET_TYPE)),
                        "eventId" to cursor.getStringOrNull(cursor.getColumnIndexOrThrow(COLUMN_TICKET_EVENT_ID)),
                        "seatInfo" to cursor.getStringOrNull(cursor.getColumnIndexOrThrow(COLUMN_TICKET_SEAT_INFO)),
                        "qrCodeText" to cursor.getStringOrNull(cursor.getColumnIndexOrThrow(COLUMN_TICKET_QR_CODE)),
                        "fromLocation" to cursor.getStringOrNull(cursor.getColumnIndexOrThrow(COLUMN_TICKET_FROM)),
                        "toLocation" to cursor.getStringOrNull(cursor.getColumnIndexOrThrow(COLUMN_TICKET_TO)),
                        "transportType" to cursor.getStringOrNull(cursor.getColumnIndexOrThrow(COLUMN_TICKET_TRANSPORT_TYPE)),
                        "purchaseDate" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TICKET_PURCHASE_DATE))
                    )
                    tickets.add(ticketData)
                } while (cursor.moveToNext())
            }
            
            cursor.close()
            db.close()
            tickets
        } catch (e: Exception) {
            Log.e("DatabaseHelper", "Error getting user tickets: ${e.message}", e)
            emptyList()
        }
    }
    
    private fun Cursor.getStringOrNull(columnIndex: Int): String? {
        return if (isNull(columnIndex)) null else getString(columnIndex)
    }
}
