package com.example.movieticketbooking.ui

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper

class MovieDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_detail)

        val dbHelper = DatabaseHelper(this)
        val movieId = intent.getIntExtra("movie_id", -1)
        val movie = dbHelper.getMovieById(movieId)

        if (movie == null) {
            finish()
            return
        }

        val posterSwatch = findViewById<android.view.View>(R.id.posterSwatch)
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val tvGenreRating = findViewById<TextView>(R.id.tvGenreRating)
        val tvDuration = findViewById<TextView>(R.id.tvDuration)
        val tvShowTime = findViewById<TextView>(R.id.tvShowTime)
        val tvPrice = findViewById<TextView>(R.id.tvPrice)
        val btnBack = findViewById<TextView>(R.id.btnBack)
        val btnSelectSeats = findViewById<Button>(R.id.btnSelectSeats)

        val drawable = GradientDrawable()
        drawable.cornerRadius = 16f
        drawable.setColor(Color.parseColor(movie.posterColor))
        posterSwatch.background = drawable

        tvTitle.text = movie.title
        tvGenreRating.text = "${movie.genre} • Rated ${movie.rating}"
        tvDuration.text = "Duration: ${movie.duration}"
        tvShowTime.text = movie.showTime
        tvPrice.text = "₱${movie.price.toInt()} per seat"

        btnBack.setOnClickListener { finish() }

        btnSelectSeats.setOnClickListener {
            val intent = Intent(this, SeatSelectionActivity::class.java)
            intent.putExtra("movie_id", movie.id)
            startActivity(intent)
        }
    }
}
