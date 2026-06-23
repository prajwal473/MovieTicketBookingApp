package com.example.movieticketbooking.ui

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper
import com.example.movieticketbooking.model.Movie

class SeatSelectionActivity : AppCompatActivity() {

    private val rows = listOf("A", "B", "C", "D", "E", "F")
    private val seatsPerRow = 8

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var movie: Movie
    private lateinit var bookedSeats: Set<String>
    private val selectedSeats = mutableSetOf<String>()
    private val seatViews = mutableMapOf<String, TextView>()

    private lateinit var tvSelectedSeats: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnProceed: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seat_selection)

        dbHelper = DatabaseHelper(this)
        val movieId = intent.getIntExtra("movie_id", -1)
        val loadedMovie = dbHelper.getMovieById(movieId)
        if (loadedMovie == null) {
            finish()
            return
        }
        movie = loadedMovie
        bookedSeats = dbHelper.getBookedSeats(movie.id, movie.showTime)

        findViewById<TextView>(R.id.tvMovieTitle).text = movie.title
        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        tvSelectedSeats = findViewById(R.id.tvSelectedSeats)
        tvTotal = findViewById(R.id.tvTotal)
        btnProceed = findViewById(R.id.btnProceed)

        buildSeatGrid()
        updateSummary()

        btnProceed.setOnClickListener {
            if (selectedSeats.isEmpty()) return@setOnClickListener
            val intent = Intent(this, PaymentActivity::class.java)
            intent.putExtra("movie_id", movie.id)
            intent.putExtra("seats", selectedSeats.joinToString(","))
            intent.putExtra("total", selectedSeats.size * movie.price)
            startActivity(intent)
        }
    }

    private fun buildSeatGrid() {
        val container = findViewById<LinearLayout>(R.id.seatGridContainer)
        val density = resources.displayMetrics.density
        val seatSize = (38 * density).toInt()
        val seatMargin = (5 * density).toInt()

        for (row in rows) {
            val rowLayout = LinearLayout(this)
            rowLayout.orientation = LinearLayout.HORIZONTAL
            rowLayout.gravity = Gravity.CENTER
            val rowParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            rowParams.bottomMargin = seatMargin
            rowLayout.layoutParams = rowParams

            // Row label
            val label = TextView(this)
            label.text = row
            label.setTextColor(resources.getColor(R.color.text_secondary, theme))
            label.textSize = 12f
            label.gravity = Gravity.CENTER
            val labelParams = LinearLayout.LayoutParams((24 * density).toInt(), seatSize)
            label.layoutParams = labelParams
            rowLayout.addView(label)

            for (seatNum in 1..seatsPerRow) {
                val seatId = "$row$seatNum"
                val seatView = TextView(this)
                seatView.text = seatNum.toString()
                seatView.textSize = 11f
                seatView.gravity = Gravity.CENTER
                seatView.setTextColor(resources.getColor(R.color.white, theme))

                val params = LinearLayout.LayoutParams(seatSize, seatSize)
                params.marginStart = seatMargin
                params.marginEnd = seatMargin
                seatView.layoutParams = params

                if (bookedSeats.contains(seatId)) {
                    seatView.setBackgroundResource(R.drawable.bg_seat_booked)
                    seatView.alpha = 0.6f
                } else {
                    seatView.setBackgroundResource(R.drawable.bg_seat_available)
                    seatView.setOnClickListener { toggleSeat(seatId, seatView) }
                }

                // Aisle gap after seat 4
                if (seatNum == 4) {
                    val spacer = View(this)
                    val spacerParams = LinearLayout.LayoutParams((10 * density).toInt(), seatSize)
                    spacer.layoutParams = spacerParams
                    rowLayout.addView(seatView)
                    rowLayout.addView(spacer)
                } else {
                    rowLayout.addView(seatView)
                }

                seatViews[seatId] = seatView
            }

            container.addView(rowLayout)
        }
    }

    private fun toggleSeat(seatId: String, view: TextView) {
        if (selectedSeats.contains(seatId)) {
            selectedSeats.remove(seatId)
            view.setBackgroundResource(R.drawable.bg_seat_available)
        } else {
            selectedSeats.add(seatId)
            view.setBackgroundResource(R.drawable.bg_seat_selected)
        }
        updateSummary()
    }

    private fun updateSummary() {
        if (selectedSeats.isEmpty()) {
            tvSelectedSeats.text = "No seats selected"
            tvTotal.text = "₱0"
            btnProceed.isEnabled = false
            btnProceed.alpha = 0.5f
        } else {
            val sorted = selectedSeats.sorted()
            tvSelectedSeats.text = "Seats: ${sorted.joinToString(", ")}"
            val total = selectedSeats.size * movie.price
            tvTotal.text = "₱${total.toInt()}"
            btnProceed.isEnabled = true
            btnProceed.alpha = 1.0f
        }
    }
}
