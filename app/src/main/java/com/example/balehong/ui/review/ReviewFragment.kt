package com.example.balehong.ui.review

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.balehong.R
import com.example.balehong.adapter.ReviewAdapter
import com.example.balehong.data.Review
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.collectWhenStarted
import com.example.balehong.ui.navigation.Navigator
import java.util.Locale

class ReviewFragment : Fragment() {

    private val viewModel: ReviewViewModel by activityViewModels()

    // Setelah AddReviewActivity berhasil mengirim ulasan (RESULT_OK), daftar dimuat ulang.
    private val addReviewLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) viewModel.loadReviews()
        }

    private lateinit var reviewAdapter: ReviewAdapter
    private lateinit var overallRating: TextView
    private lateinit var totalReviews: TextView
    private lateinit var statusText: TextView
    private lateinit var reviewRecyclerView: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_review, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        overallRating = view.findViewById(R.id.overall_rating)
        totalReviews = view.findViewById(R.id.total_reviews)
        statusText = view.findViewById(R.id.review_status)
        reviewRecyclerView = view.findViewById(R.id.review_recycler_view)

        viewModel.loadIfNeeded()

        reviewAdapter = ReviewAdapter(emptyList())
        reviewRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewAdapter
        }

        view.findViewById<LinearLayout>(R.id.add_review_button).setOnClickListener {
            addReviewLauncher.launch(Navigator.addReviewIntent(requireContext()))
        }

        collectWhenStarted {
            viewModel.reviews.collect { render(it) }
        }
    }

    private fun render(state: UiState<List<Review>>) {
        when (state) {
            UiState.Loading -> showStatus("Memuat ulasan…", retry = null)

            is UiState.Error -> showStatus("${state.message}\n\nKetuk untuk mencoba lagi") {
                viewModel.loadReviews()
            }

            is UiState.Success -> {
                updateSummary(state.data)

                if (state.data.isEmpty()) {
                    showStatus("Belum ada ulasan. Jadilah yang pertama!", retry = null)
                } else {
                    statusText.visibility = View.GONE
                    reviewRecyclerView.visibility = View.VISIBLE
                    reviewAdapter.updateReviews(state.data)
                }
            }
        }
    }

    private fun showStatus(message: String, retry: (() -> Unit)?) {
        reviewRecyclerView.visibility = View.GONE
        statusText.visibility = View.VISIBLE
        statusText.text = message
        statusText.isClickable = retry != null
        statusText.setOnClickListener { retry?.invoke() }
    }

    /** API tidak menyediakan ringkasan rating, sehingga dihitung dari daftar ulasan yang diterima. */
    private fun updateSummary(reviews: List<Review>) {
        val average = if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
        overallRating.text = String.format(Locale.US, "%.1f", average)
        totalReviews.text = "/ ${reviews.size} Ulasan"
    }
}
