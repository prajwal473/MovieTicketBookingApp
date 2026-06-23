package com.example.movieticketbooking.util

import android.content.Context

object SessionManager {
    private const val PREFS = "session_prefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_FULL_NAME = "full_name"

    fun saveSession(context: Context, userId: Int, fullName: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_FULL_NAME, fullName)
            .apply()
    }

    fun getUserId(context: Context): Int {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_USER_ID, -1)
    }

    fun getFullName(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_FULL_NAME, "") ?: ""
    }

    fun isLoggedIn(context: Context): Boolean = getUserId(context) != -1

    fun clearSession(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
