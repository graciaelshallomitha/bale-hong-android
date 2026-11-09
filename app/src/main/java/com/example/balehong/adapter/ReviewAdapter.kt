package com.example.balehong.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.balehong.R
import com.example.balehong.data.Review

class ReviewAdapter(
    private var reviews: List<Review>
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val stars: TextView =
            itemView.findViewById(R.id.review_stars)

        val message: TextView =
            itemView.findViewById(R.id.review_message)

        val name: TextView =
            itemView.findViewById(R.id.review_name)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReviewViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)

        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ReviewViewHolder,
        position: Int
    ) {
        val review = reviews[position]

        holder.stars.text = "★".repeat(review.rating) +
                "☆".repeat(5 - review.rating)

        holder.message.text = review.message
        holder.name.text = review.name
    }

    override fun getItemCount(): Int {
        return reviews.size
    }

    fun updateReviews(newReviews: List<Review>) {
        reviews = newReviews
        notifyDataSetChanged()
    }
}