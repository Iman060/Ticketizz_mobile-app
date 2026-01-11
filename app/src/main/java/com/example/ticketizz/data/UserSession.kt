package com.example.ticketizz.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ticketizz.model.User

/**
 * Simple session manager to store current logged-in user
 * Uses SharedPreferences for persistence
 */
object UserSession {
    
    private const val PREF_NAME = "ticketizz_session"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    
    private lateinit var prefs: SharedPreferences
    
    fun initialize(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }
    
    /**
     * Store current user in session
     */
    fun setCurrentUser(user: User) {
        prefs.edit().apply {
            putString(KEY_USER_ID, user.id)
            putString(KEY_USER_NAME, user.name)
            putString(KEY_USER_EMAIL, user.email)
            apply()
        }
    }
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }
    
    /**
     * Get current user (partial - only ID, name, email)
     */
    fun getCurrentUser(): User? {
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        val userName = prefs.getString(KEY_USER_NAME, "") ?: ""
        val userEmail = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        
        return User(
            id = userId,
            name = userName,
            email = userEmail,
            password = "" // Don't store password in session
        )
    }
    
    /**
     * Clear session (logout)
     */
    fun clear() {
        prefs.edit().clear().apply()
    }
}
