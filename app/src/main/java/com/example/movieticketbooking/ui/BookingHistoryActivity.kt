package com.example.movieticketbooking.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper
import com.example.movieticketbooking.util.SessionManager

class BookingHistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_history)

        val dbHelper = DatabaseHelper(this)
        val userId = SessionManager.getUserId(this)
        val bookings = dbHelper.getBookingsForUser(userId)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvBookings)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        if (bookings.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rv.visibility = View.GONE
        } else {
            rv.layoutManager = LinearLayoutManager(this)
            rv.adapter = BookingAdapter(bookings)
        }
    }
}
