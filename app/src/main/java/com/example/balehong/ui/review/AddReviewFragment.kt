package com.example.balehong.ui.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.balehong.MainActivity
import com.example.balehong.R
import com.example.balehong.data.ReviewRepository

class AddReviewFragment : Fragment() {

    private lateinit var nameInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var ratingContainer: LinearLayout

    private var selectedRating = 0

    private val stars = mutableListOf<TextView>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_add_review,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nameInput = view.findViewById(R.id.input_review_name)
        messageInput = view.findViewById(R.id.input_review_message)
        ratingContainer = view.findViewById(R.id.rating_stars_container)

        setupRatingStars()

        view.findViewById<View>(R.id.btn_submit_review)
            .setOnClickListener {
                submitReview()
            }
    }

    private fun setupRatingStars() {
        ratingContainer.removeAllViews()
        stars.clear()

        for (i in 1..5) {
            val star = TextView(requireContext()).apply {
                text = "☆"
                textSize = 36f
                setTextColor(
                    android.graphics.Color.parseColor("#E1B45B")
                )
                setPadding(4, 0, 4, 0)

                setOnClickListener {
                    selectedRating = i
                    updateRatingStars()
                }
            }

            stars.add(star)
            ratingContainer.addView(star)
        }
    }

    private fun updateRatingStars() {
        stars.forEachIndexed { index, star ->
            star.text = if (index < selectedRating) "★" else "☆"
        }
    }

    private fun submitReview() {
        val name = nameInput.text.toString().trim()
        val message = messageInput.text.toString().trim()

        when {
            selectedRating == 0 -> {
                Toast.makeText(
                    requireContext(),
                    "Silakan pilih rating terlebih dahulu",
                    Toast.LENGTH_SHORT
                ).show()
            }

            name.isEmpty() -> {
                nameInput.error = "Nama wajib diisi"
                nameInput.requestFocus()
            }

            message.isEmpty() -> {
                messageInput.error = "Ulasan wajib diisi"
                messageInput.requestFocus()
            }

            else -> {
                ReviewRepository.addReview(
                    name = name,
                    message = message,
                    rating = selectedRating
                )

                Toast.makeText(
                    requireContext(),
                    "Review berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()

                (requireActivity() as MainActivity)
                    .onBackPressedDispatcher
                    .onBackPressed()
            }
        }
    }
}