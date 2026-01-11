package com.example.ticketizz.ui.profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ticketizz.LoginActivity
import com.example.ticketizz.R
import com.example.ticketizz.data.CartManager
import com.example.ticketizz.data.DatabaseHelper
import com.example.ticketizz.data.UserSession
import com.example.ticketizz.model.User
import com.google.android.material.button.MaterialButton

class ProfileFragment : Fragment() {

    private var user: User? = null
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTicketsCount: TextView
    private lateinit var tvEventsCount: TextView
    private lateinit var tvSavedCount: TextView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserSession.initialize(requireContext())
        dbHelper = DatabaseHelper(requireContext())
        loadUser()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        tvUsername = view.findViewById<TextView>(R.id.tvUsername)
        tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        tvTicketsCount = view.findViewById<TextView>(R.id.tvTicketsCount)
        tvEventsCount = view.findViewById<TextView>(R.id.tvEventsCount)
        tvSavedCount = view.findViewById<TextView>(R.id.tvSavedCount)
        
        val btnLogout = view.findViewById<MaterialButton>(R.id.btnLogout)
        val btnEditProfile = view.findViewById<MaterialButton>(R.id.btnEditProfile)
        val btnChangePassword = view.findViewById<LinearLayout>(R.id.btnChangePassword)
        val btnPaymentMethods = view.findViewById<LinearLayout>(R.id.btnPaymentMethods)
        val btnNotifications = view.findViewById<LinearLayout>(R.id.btnNotifications)
        val btnHelp = view.findViewById<LinearLayout>(R.id.btnHelp)
        val btnAbout = view.findViewById<LinearLayout>(R.id.btnAbout)

        updateUI()
        updateStats()

        // Edit Profile button
        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        // Change Password button
        btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        // Payment Methods button
        btnPaymentMethods.setOnClickListener {
            // TODO: Implement payment methods screen
            Toast.makeText(context, "Payment methods feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Notifications button
        btnNotifications.setOnClickListener {
            // TODO: Implement notifications settings
            Toast.makeText(context, "Notifications settings coming soon!", Toast.LENGTH_SHORT).show()
        }

        // Help & Support button
        btnHelp.setOnClickListener {
            showHelpDialog()
        }

        // About button
        btnAbout.setOnClickListener {
            showAboutDialog()
        }

        // Logout button
        btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }

        return view
    }

    private fun loadUser() {
        val userId = UserSession.getCurrentUserId()
        if (userId != null) {
            user = dbHelper.getUserById(userId)
        }
    }

    private fun updateUI() {
        user?.let {
            tvUsername.text = it.name
            tvEmail.text = it.email
        } ?: run {
            tvUsername.text = "Guest"
            tvEmail.text = "Not logged in"
        }
    }

    private fun updateStats() {
        // TODO: In a real app, fetch actual counts from database
        // For now, using dummy data
        val ticketsCount = 3 // Would be: dbHelper.getUserTicketsCount(userId)
        val eventsCount = 2 // Would be: dbHelper.getUserEventsCount(userId)
        val savedCount = 5 // Would be: dbHelper.getUserSavedEventsCount(userId)
        
        tvTicketsCount.text = ticketsCount.toString()
        tvEventsCount.text = eventsCount.toString()
        tvSavedCount.text = savedCount.toString()
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                // Clear session and cart cache
                UserSession.clear()
                CartManager.clearCache()
                
                Toast.makeText(activity, "Logged out successfully", Toast.LENGTH_SHORT).show()

                // Navigate back to LoginActivity and clear the back stack
                val intent = Intent(activity, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showHelpDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Help & Support")
            .setMessage(
                "Need help? Contact us:\n\n" +
                "Email: support@ticketizz.az\n" +
                "Phone: +994 12 345 67 89\n" +
                "Hours: Mon-Fri, 9AM-6PM\n\n" +
                "Frequently Asked Questions:\n" +
                "• How do I purchase tickets?\n" +
                "• How do I view my tickets?\n" +
                "• Can I cancel my tickets?\n" +
                "• How do I change my password?"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("About Ticketizz")
            .setMessage(
                "Ticketizz v1.0.0\n\n" +
                "Your one-stop destination for event tickets.\n\n" +
                "Features:\n" +
                "• Browse events by category\n" +
                "• Easy ticket purchasing\n" +
                "• Digital ticket management\n" +
                "• Secure payment processing\n\n" +
                "© 2024 Ticketizz. All rights reserved."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_profile, null)
        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val etEmail = dialogView.findViewById<EditText>(R.id.etEmail)

        user?.let {
            etName.setText(it.name)
            etEmail.setText(it.email)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newName = etName.text.toString().trim()
                val newEmail = etEmail.text.toString().trim()

                if (newName.isEmpty() || newEmail.isEmpty()) {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                user?.let { currentUser ->
                    if (dbHelper.updateUser(currentUser.id, newName, newEmail)) {
                        // Reload user from database
                        loadUser()
                        // Update session
                        user?.let { updatedUser ->
                            UserSession.setCurrentUser(updatedUser)
                        }
                        // Update UI
                        updateUI()
                        Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_change_password, null)
        val etCurrentPassword = dialogView.findViewById<EditText>(R.id.etCurrentPassword)
        val etNewPassword = dialogView.findViewById<EditText>(R.id.etNewPassword)
        val etConfirmPassword = dialogView.findViewById<EditText>(R.id.etConfirmPassword)

        AlertDialog.Builder(requireContext())
            .setTitle("Change Password")
            .setView(dialogView)
            .setPositiveButton("Change") { _, _ ->
                val currentPassword = etCurrentPassword.text.toString()
                val newPassword = etNewPassword.text.toString()
                val confirmPassword = etConfirmPassword.text.toString()

                if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                user?.let { currentUser ->
                    // Verify current password
                    val verifiedUser = dbHelper.checkUser(currentUser.email, currentPassword)
                    if (verifiedUser == null) {
                        Toast.makeText(context, "Current password is incorrect", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    // Check if new passwords match
                    if (newPassword != confirmPassword) {
                        Toast.makeText(context, "New passwords do not match", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    // Update password
                    if (dbHelper.updatePassword(currentUser.id, newPassword)) {
                        Toast.makeText(context, "Password changed successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to change password", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
