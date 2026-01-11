package com.example.ticketizz

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.ticketizz.R
import com.example.ticketizz.data.UserSession
import com.example.ticketizz.ui.cart.CartFragment
import com.example.ticketizz.ui.home.HomeFragment
import com.example.ticketizz.ui.profile.ProfileFragment
import com.example.ticketizz.ui.tickets.MyTicketsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        
        // Initialize UserSession if not already initialized
        UserSession.initialize(this)

        val bottomNav: BottomNavigationView = findViewById(R.id.bottom_navigation)

        // Set the initial fragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }

        bottomNav.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            when (item.itemId) {
                R.id.nav_home -> selectedFragment = HomeFragment()
                R.id.nav_tickets -> selectedFragment = MyTicketsFragment()
                R.id.nav_cart -> selectedFragment = CartFragment()
                R.id.nav_profile -> selectedFragment = ProfileFragment()
            }

            if (selectedFragment != null) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit()
            }
            true
        }
    }
}
