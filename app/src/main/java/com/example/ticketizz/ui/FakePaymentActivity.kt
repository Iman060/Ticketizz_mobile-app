package com.example.ticketizz.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketizz.MainActivity
import com.example.ticketizz.R
import com.example.ticketizz.model.Event

class FakePaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fake_payment)

        val event = intent.getParcelableExtra<Event>("EVENT_EXTRA")

        val tvPaymentSummary = findViewById<TextView>(R.id.tvPaymentSummary)
        val btnConfirmPayment = findViewById<Button>(R.id.btnConfirmPayment)

        if (event != null) {
            tvPaymentSummary.text = "Event: ${event.title}\nPrice: $${event.price}"
        } else {
            tvPaymentSummary.text = "No event details available."
        }

        btnConfirmPayment.setOnClickListener {
            // In a real app, you'd process the payment here.
            Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show()

            // TODO: Add the purchased ticket to the database

            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
