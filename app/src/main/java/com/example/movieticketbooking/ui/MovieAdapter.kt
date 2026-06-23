package com.example.movieticketbooking.ui

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.movieticketbooking.R
import com.example.movieticketbooking.model.Movie

class MovieAdapter(
    private var movies: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val posterSwatch: View = view.findViewById(R.id.posterSwatch)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvGenre: TextView = view.findViewById(R.id.tvGenre)
        val tvShowInfo: TextView = view.findViewById(R.id.tvShowInfo)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.tvTitle.text = movie.title
        holder.tvGenre.text = "${movie.genre} • ${movie.rating} • ${movie.duration}"
        holder.tvShowInfo.text = movie.showTime
        holder.tvPrice.text = "₱${movie.price.toInt()}"

        val drawable = GradientDrawable()
        drawable.cornerRadius = 12f
        drawable.setColor(Color.parseColor(movie.posterColor))
        holder.posterSwatch.background = drawable

        holder.itemView.setOnClickListener { onClick(movie) }
    }

    override fun getItemCount(): Int = movies.size

    fun updateList(newList: List<Movie>) {
        movies = newList
        notifyDataSetChanged()
    }
}
