package com.example.balehong.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.balehong.MainActivity
import com.example.balehong.R
import com.example.balehong.adapter.ReviewAdapter
import com.example.balehong.data.ReviewRepository
import java.util.Locale

class ReviewFragment : Fragment() {

    private lateinit var reviewAdapter: ReviewAdapter
    private lateinit var overallRating: TextView
    private lateinit var totalReviews: TextView
    private lateinit var reviewRecyclerView: RecyclerView

    override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
                R.layout.fragment_review,
                container,
                false
        )
    }

    override fun onViewCreated(
            view: View,
            savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        overallRating = view.findViewById(R.id.overall_rating)
        totalReviews = view.findViewById(R.id.total_reviews)
        reviewRecyclerView =
                view.findViewById(R.id.review_recycler_view)

        setupRecyclerView()
        updateOverallRating()

        view.findViewById<LinearLayout>(R.id.add_review_button)
                .setOnClickListener {
            (requireActivity() as MainActivity)
                    .openAddReviewPage()
        }
    }

    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter(
                ReviewRepository.getReviews()
        )

        reviewRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewAdapter
        }
    }

    private fun updateOverallRating() {
        val averageRating = ReviewRepository.getAverageRating()
        val total = ReviewRepository.getTotalReviews()

        overallRating.text = String.format(
                Locale.US,
                "%.1f",
                averageRating
        )

        totalReviews.text = "/ $total Ulasan"
    }

    override fun onResume() {
        super.onResume()

        if (::reviewAdapter.isInitialized) {
            reviewAdapter.updateReviews(
                ReviewRepository.getReviews()
            )
            updateOverallRating()
        }
    }
}