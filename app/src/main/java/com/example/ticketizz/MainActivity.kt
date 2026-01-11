package com.example.ticketizz

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

/**
 * This is the main entry point of the app, acting as a landing/welcome screen.
 * It correctly handles navigation to the Login and Register screens.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val loginButton: MaterialButton = findViewById(R.id.btnLandingLogin)
        val signUpButton: MaterialButton = findViewById(R.id.btnLandingSignUp)
        val googleLoginButton: MaterialButton = findViewById(R.id.btnGoogleLogin)
        val facebookLoginButton: MaterialButton = findViewById(R.id.btnFacebookLogin)

        // Navigate to LoginActivity when the Sign In button is clicked
        loginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        // Navigate to RegisterActivity when the Create Account button is clicked
        signUpButton.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        // Google Login button (placeholder - would integrate with Google Sign-In API)
        googleLoginButton.setOnClickListener {
            // TODO: Implement Google Sign-In integration
            Toast.makeText(this, "Google Sign-In coming soon!", Toast.LENGTH_SHORT).show()
            // For now, navigate to login screen
            // val intent = Intent(this, LoginActivity::class.java)
            // startActivity(intent)
        }

        // Facebook Login button (placeholder - would integrate with Facebook SDK)
        facebookLoginButton.setOnClickListener {
            // TODO: Implement Facebook Sign-In integration
            Toast.makeText(this, "Facebook Sign-In coming soon!", Toast.LENGTH_SHORT).show()
            // For now, navigate to login screen
            // val intent = Intent(this, LoginActivity::class.java)
            // startActivity(intent)
        }
    }
}
