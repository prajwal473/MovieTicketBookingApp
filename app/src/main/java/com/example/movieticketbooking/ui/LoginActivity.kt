package com.example.movieticketbooking.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper
import com.example.movieticketbooking.util.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val tvError = findViewById<TextView>(R.id.tvError)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvGoRegister = findViewById<TextView>(R.id.tvGoRegister)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                tvError.text = "Please enter both username and password"
                tvError.visibility = android.view.View.VISIBLE
                return@setOnClickListener
            }

            val user = dbHelper.loginUser(username, password)
            if (user != null) {
                SessionManager.saveSession(this, user.id, user.fullName)
                startActivity(Intent(this, MovieListActivity::class.java))
                finish()
            } else {
                tvError.text = "Invalid username or password"
                tvError.visibility = android.view.View.VISIBLE
            }
        }

        tvGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
