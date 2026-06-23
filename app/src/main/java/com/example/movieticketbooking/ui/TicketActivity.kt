package com.example.movieticketbooking.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.movieticketbooking.R
import com.example.movieticketbooking.util.QrCodeGenerator

class TicketActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ticket)

        val movieTitle = intent.getStringExtra("movie_title") ?: ""
        val showTime = intent.getStringExtra("show_time") ?: ""
        val seats = intent.getStringExtra("seats") ?: ""
        val paymentMethod = intent.getStringExtra("payment_method") ?: ""
        val total = intent.getDoubleExtra("total", 0.0)
        val bookingCode = intent.getStringExtra("booking_code") ?: ""

        findViewById<TextView>(R.id.tvTicketTitle).text = movieTitle
        findViewById<TextView>(R.id.tvTicketShowTime).text = showTime
        findViewById<TextView>(R.id.tvTicketSeats).text = seats
        findViewById<TextView>(R.id.tvTicketPayment).text = paymentMethod
        findViewById<TextView>(R.id.tvTicketTotal).text = "₱${total.toInt()}"
        findViewById<TextView>(R.id.tvBookingCode).text = bookingCode

        val qrContent = "BOOKING:$bookingCode|MOVIE:$movieTitle|SEATS:$seats|TIME:$showTime"
        val qrBitmap = QrCodeGenerator.generate(qrContent)
        val ivQrCode = findViewById<ImageView>(R.id.ivQrCode)
        if (qrBitmap != null) {
            ivQrCode.setImageBitmap(qrBitmap)
        }

        ivQrCode.setOnClickListener {
            // Simple response to click
            android.widget.Toast.makeText(this, "QR Code ready for scanning", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnDone).setOnClickListener {
            val intent = Intent(this, MovieListActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
