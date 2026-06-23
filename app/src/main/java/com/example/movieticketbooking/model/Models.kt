package com.example.movieticketbooking.model

data class User(
    val id: Int = 0,
    val username: String,
    val password: String,
    val fullName: String
)

data class Movie(
    val id: Int = 0,
    val title: String,
    val genre: String,
    val duration: String,
    val rating: String,
    val showTime: String,
    val price: Double,
    val posterColor: String = "#E94560"
)

data class Booking(
    val id: Int = 0,
    val userId: Int,
    val movieId: Int,
    val movieTitle: String,
    val showTime: String,
    val seats: String,       // comma-separated, e.g. "A1,A2,B5"
    val totalAmount: Double,
    val paymentMethod: String,
    val bookingCode: String, // unique code encoded into QR
    val timestamp: Long
)
