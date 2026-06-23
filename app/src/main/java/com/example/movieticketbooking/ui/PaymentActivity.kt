package com.example.movieticketbooking.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper
import com.example.movieticketbooking.util.SessionManager

class PaymentActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        dbHelper = DatabaseHelper(this)

        val movieId = intent.getIntExtra("movie_id", -1)
        val seatsStr = intent.getStringExtra("seats") ?: ""
        val total = intent.getDoubleExtra("total", 0.0)
        val seats = seatsStr.split(",").filter { it.isNotEmpty() }

        val movie = dbHelper.getMovieById(movieId)
        if (movie == null) {
            finish()
            return
        }

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvSummaryTitle).text = movie.title
        findViewById<TextView>(R.id.tvSummaryShowTime).text = movie.showTime
        findViewById<TextView>(R.id.tvSummarySeats).text = "Seats: ${seats.sorted().joinToString(", ")}"
        findViewById<TextView>(R.id.tvSummaryTotal).text = "₱${total.toInt()}"

        val rgPaymentMethod = findViewById<RadioGroup>(R.id.rgPaymentMethod)
        val btnPayNow = findViewById<Button>(R.id.btnPayNow)

        btnPayNow.setOnClickListener {
            val methodLabel = when (rgPaymentMethod.checkedRadioButtonId) {
                R.id.rbGCash -> "GCash"
                R.id.rbMaya -> "Maya"
                R.id.rbCard -> "Credit/Debit Card"
                else -> "GCash"
            }

            btnPayNow.isEnabled = false
            btnPayNow.text = "Processing..."

            // Simulate brief network/payment delay for realism
            btnPayNow.postDelayed({
                val userId = SessionManager.getUserId(this)
                val bookingCode = dbHelper.createBooking(
                    userId = userId,
                    movieId = movie.id,
                    movieTitle = movie.title,
                    showTime = movie.showTime,
                    seats = seats,
                    totalAmount = total,
                    paymentMethod = methodLabel
                )

                if (bookingCode != null) {
                    val ticketIntent = Intent(this, TicketActivity::class.java)
                    ticketIntent.putExtra("movie_title", movie.title)
                    ticketIntent.putExtra("show_time", movie.showTime)
                    ticketIntent.putExtra("seats", seats.sorted().joinToString(", "))
                    ticketIntent.putExtra("payment_method", methodLabel)
                    ticketIntent.putExtra("total", total)
                    ticketIntent.putExtra("booking_code", bookingCode)
                    ticketIntent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(ticketIntent)
                    finish()
                } else {
                    Toast.makeText(this, "Payment failed. Please try again.", Toast.LENGTH_SHORT).show()
                    btnPayNow.isEnabled = true
                    btnPayNow.text = "Pay Now"
                }
            }, 900)
        }
    }
}
