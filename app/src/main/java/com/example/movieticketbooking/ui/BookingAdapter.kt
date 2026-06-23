package com.example.movieticketbooking.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieticketbooking.R
import com.example.movieticketbooking.model.Booking
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookingAdapter(private val bookings: List<Booking>) :
    RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvShowTime: TextView = view.findViewById(R.id.tvShowTime)
        val tvSeats: TextView = view.findViewById(R.id.tvSeats)
        val tvCode: TextView = view.findViewById(R.id.tvCode)
        val tvTotal: TextView = view.findViewById(R.id.tvTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]
        val dateFmt = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.tvTitle.text = booking.movieTitle
        holder.tvShowTime.text = "${booking.showTime} • Booked ${dateFmt.format(Date(booking.timestamp))}"
        holder.tvSeats.text = "Seats: ${booking.seats}"
        holder.tvCode.text = booking.bookingCode
        holder.tvTotal.text = "₱${booking.totalAmount.toInt()}"
    }

    override fun getItemCount(): Int = bookings.size
}
