package com.example.movieticketbooking.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.movieticketbooking.model.Booking
import com.example.movieticketbooking.model.Movie
import com.example.movieticketbooking.model.User
import java.util.UUID

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "movie_booking.db"
        private const val DB_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_MOVIES = "movies"
        const val TABLE_BOOKINGS = "bookings"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                full_name TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_MOVIES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                genre TEXT NOT NULL,
                duration TEXT NOT NULL,
                rating TEXT NOT NULL,
                show_time TEXT NOT NULL,
                price REAL NOT NULL,
                poster_color TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_BOOKINGS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                movie_id INTEGER NOT NULL,
                movie_title TEXT NOT NULL,
                show_time TEXT NOT NULL,
                seats TEXT NOT NULL,
                total_amount REAL NOT NULL,
                payment_method TEXT NOT NULL,
                booking_code TEXT UNIQUE NOT NULL,
                timestamp INTEGER NOT NULL,
                FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id),
                FOREIGN KEY(movie_id) REFERENCES $TABLE_MOVIES(id)
            )
            """.trimIndent()
        )

        seedMovies(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MOVIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedMovies(db: SQLiteDatabase) {
        val sample = listOf(
            Movie(title = "Galaxy Raiders", genre = "Sci-Fi/Action", duration = "2h 18m", rating = "PG-13", showTime = "Today 3:00 PM", price = 250.0, posterColor = "#E94560"),
            Movie(title = "The Last Harvest", genre = "Drama", duration = "1h 55m", rating = "PG", showTime = "Today 5:30 PM", price = 220.0, posterColor = "#4A90D9"),
            Movie(title = "Midnight Pulse", genre = "Thriller", duration = "2h 05m", rating = "R", showTime = "Today 8:00 PM", price = 280.0, posterColor = "#8E44AD"),
            Movie(title = "Laugh Track", genre = "Comedy", duration = "1h 42m", rating = "PG", showTime = "Today 6:15 PM", price = 200.0, posterColor = "#F39C12"),
            Movie(title = "Iron Horizon", genre = "Action", duration = "2h 30m", rating = "PG-13", showTime = "Tomorrow 4:00 PM", price = 260.0, posterColor = "#27AE60")
        )
        for (m in sample) {
            val cv = ContentValues().apply {
                put("title", m.title)
                put("genre", m.genre)
                put("duration", m.duration)
                put("rating", m.rating)
                put("show_time", m.showTime)
                put("price", m.price)
                put("poster_color", m.posterColor)
            }
            db.insert(TABLE_MOVIES, null, cv)
        }
    }

    // ---------- USER OPERATIONS ----------

    fun registerUser(username: String, password: String, fullName: String): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("username", username)
            put("password", password)
            put("full_name", fullName)
        }
        val result = db.insert(TABLE_USERS, null, cv)
        return result != -1L
    }

    fun usernameExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf("id"), "username = ?", arrayOf(username), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun loginUser(username: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS, null,
            "username = ? AND password = ?", arrayOf(username, password),
            null, null, null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                username = cursor.getString(cursor.getColumnIndexOrThrow("username")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name"))
            )
        }
        cursor.close()
        return user
    }

    // ---------- MOVIE OPERATIONS ----------

    fun getAllMovies(): List<Movie> {
        val db = readableDatabase
        val list = mutableListOf<Movie>()
        val cursor = db.query(TABLE_MOVIES, null, null, null, null, null, "id ASC")
        while (cursor.moveToNext()) {
            list.add(
                Movie(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    genre = cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                    duration = cursor.getString(cursor.getColumnIndexOrThrow("duration")),
                    rating = cursor.getString(cursor.getColumnIndexOrThrow("rating")),
                    showTime = cursor.getString(cursor.getColumnIndexOrThrow("show_time")),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                    posterColor = cursor.getString(cursor.getColumnIndexOrThrow("poster_color"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun searchMovies(query: String): List<Movie> {
        val db = readableDatabase
        val list = mutableListOf<Movie>()
        val cursor = db.query(
            TABLE_MOVIES, null,
            "title LIKE ? OR genre LIKE ?", arrayOf("%$query%", "%$query%"),
            null, null, "id ASC"
        )
        while (cursor.moveToNext()) {
            list.add(
                Movie(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    genre = cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                    duration = cursor.getString(cursor.getColumnIndexOrThrow("duration")),
                    rating = cursor.getString(cursor.getColumnIndexOrThrow("rating")),
                    showTime = cursor.getString(cursor.getColumnIndexOrThrow("show_time")),
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                    posterColor = cursor.getString(cursor.getColumnIndexOrThrow("poster_color"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun getMovieById(id: Int): Movie? {
        val db = readableDatabase
        val cursor = db.query(TABLE_MOVIES, null, "id = ?", arrayOf(id.toString()), null, null, null)
        var movie: Movie? = null
        if (cursor.moveToFirst()) {
            movie = Movie(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                genre = cursor.getString(cursor.getColumnIndexOrThrow("genre")),
                duration = cursor.getString(cursor.getColumnIndexOrThrow("duration")),
                rating = cursor.getString(cursor.getColumnIndexOrThrow("rating")),
                showTime = cursor.getString(cursor.getColumnIndexOrThrow("show_time")),
                price = cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                posterColor = cursor.getString(cursor.getColumnIndexOrThrow("poster_color"))
            )
        }
        cursor.close()
        return movie
    }

    // ---------- BOOKING OPERATIONS ----------

    /** Returns the set of seats already booked for a given movie + showtime. */
    fun getBookedSeats(movieId: Int, showTime: String): Set<String> {
        val db = readableDatabase
        val booked = mutableSetOf<String>()
        val cursor = db.query(
            TABLE_BOOKINGS, arrayOf("seats"),
            "movie_id = ? AND show_time = ?", arrayOf(movieId.toString(), showTime),
            null, null, null
        )
        while (cursor.moveToNext()) {
            val seatsStr = cursor.getString(cursor.getColumnIndexOrThrow("seats"))
            booked.addAll(seatsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() })
        }
        cursor.close()
        return booked
    }

    /** Creates a booking record; returns the generated booking code, or null on failure. */
    fun createBooking(
        userId: Int,
        movieId: Int,
        movieTitle: String,
        showTime: String,
        seats: List<String>,
        totalAmount: Double,
        paymentMethod: String
    ): String? {
        val db = writableDatabase
        val bookingCode = "TKT-" + UUID.randomUUID().toString().take(8).uppercase()
        val cv = ContentValues().apply {
            put("user_id", userId)
            put("movie_id", movieId)
            put("movie_title", movieTitle)
            put("show_time", showTime)
            put("seats", seats.joinToString(","))
            put("total_amount", totalAmount)
            put("payment_method", paymentMethod)
            put("booking_code", bookingCode)
            put("timestamp", System.currentTimeMillis())
        }
        val result = db.insert(TABLE_BOOKINGS, null, cv)
        return if (result != -1L) bookingCode else null
    }

    fun getBookingsForUser(userId: Int): List<Booking> {
        val db = readableDatabase
        val list = mutableListOf<Booking>()
        val cursor = db.query(
            TABLE_BOOKINGS, null,
            "user_id = ?", arrayOf(userId.toString()),
            null, null, "timestamp DESC"
        )
        while (cursor.moveToNext()) {
            list.add(
                Booking(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                    movieId = cursor.getInt(cursor.getColumnIndexOrThrow("movie_id")),
                    movieTitle = cursor.getString(cursor.getColumnIndexOrThrow("movie_title")),
                    showTime = cursor.getString(cursor.getColumnIndexOrThrow("show_time")),
                    seats = cursor.getString(cursor.getColumnIndexOrThrow("seats")),
                    totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")),
                    paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow("payment_method")),
                    bookingCode = cursor.getString(cursor.getColumnIndexOrThrow("booking_code")),
                    timestamp = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun getBookingByCode(code: String): Booking? {
        val db = readableDatabase
        val cursor = db.query(TABLE_BOOKINGS, null, "booking_code = ?", arrayOf(code), null, null, null)
        var booking: Booking? = null
        if (cursor.moveToFirst()) {
            booking = Booking(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                movieId = cursor.getInt(cursor.getColumnIndexOrThrow("movie_id")),
                movieTitle = cursor.getString(cursor.getColumnIndexOrThrow("movie_title")),
                showTime = cursor.getString(cursor.getColumnIndexOrThrow("show_time")),
                seats = cursor.getString(cursor.getColumnIndexOrThrow("seats")),
                totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount")),
                paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow("payment_method")),
                bookingCode = cursor.getString(cursor.getColumnIndexOrThrow("booking_code")),
                timestamp = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"))
            )
        }
        cursor.close()
        return booking
    }
}
