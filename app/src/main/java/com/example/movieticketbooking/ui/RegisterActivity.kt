package com.example.movieticketbooking.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.movieticketbooking.R
import com.example.movieticketbooking.data.DatabaseHelper

class RegisterActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        dbHelper = DatabaseHelper(this)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val tvError = findViewById<TextView>(R.id.tvError)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvGoLogin = findViewById<TextView>(R.id.tvGoLogin)

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            when {
                fullName.isEmpty() || username.isEmpty() || password.isEmpty() -> {
                    showError(tvError, "Please fill in all fields")
                }
                password.length < 4 -> {
                    showError(tvError, "Password must be at least 4 characters")
                }
                password != confirmPassword -> {
                    showError(tvError, "Passwords do not match")
                }
                dbHelper.usernameExists(username) -> {
                    showError(tvError, "Username already taken")
                }
                else -> {
                    val success = dbHelper.registerUser(username, password, fullName)
                    if (success) {
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        showError(tvError, "Registration failed. Try again.")
                    }
                }
            }
        }

        tvGoLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun showError(view: TextView, message: String) {
        view.text = message
        view.visibility = View.VISIBLE
    }
}
