package com.example.movieticketbooking.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper
import com.example.movieticketbooking.model.Movie
import com.example.movieticketbooking.util.SessionManager

class MovieListActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: MovieAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_list)

        dbHelper = DatabaseHelper(this)

        val rv = findViewById<RecyclerView>(R.id.rvMovies)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val tvHistory = findViewById<TextView>(R.id.tvHistory)
        val tvLogout = findViewById<TextView>(R.id.tvLogout)

        rv.layoutManager = LinearLayoutManager(this)
        adapter = MovieAdapter(dbHelper.getAllMovies()) { movie ->
            val intent = Intent(this, MovieDetailActivity::class.java)
            intent.putExtra("movie_id", movie.id)
            startActivity(intent)
        }
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                val results = if (query.isEmpty()) dbHelper.getAllMovies() else dbHelper.searchMovies(query)
                adapter.updateList(results)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        tvHistory.setOnClickListener {
            startActivity(Intent(this, BookingHistoryActivity::class.java))
        }

        tvLogout.setOnClickListener {
            SessionManager.clearSession(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateList(dbHelper.getAllMovies())
    }
}
