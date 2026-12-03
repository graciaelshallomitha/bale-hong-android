package com.example.balehong.ui.review

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.balehong.R
import com.example.balehong.ui.common.collectWhenStarted

class AddReviewFragment : Fragment() {

    private val viewModel: ReviewViewModel by activityViewModels()

    private lateinit var submitButton: View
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

        submitButton = view.findViewById(R.id.btn_submit_review)
        submitButton.setOnClickListener { submitReview() }

        // Hasil lama (mis. dari kirim yang selesai saat halaman ini tertutup) tidak boleh terbawa.
        if (viewModel.submitState.value !is SubmitState.Submitting) viewModel.consumeSubmitResult()

        collectWhenStarted {
            viewModel.submitState.collect { handleSubmitState(it) }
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

            else -> viewModel.submitReview(name, message, selectedRating)
        }
    }

    private fun handleSubmitState(state: SubmitState) {
        // Tombol dinonaktifkan selama request berjalan agar ulasan tidak terkirim ganda.
        val submitting = state is SubmitState.Submitting
        submitButton.isEnabled = !submitting
        submitButton.alpha = if (submitting) 0.5f else 1f

        when (state) {
            SubmitState.Success -> {
                viewModel.consumeSubmitResult()
                Toast.makeText(requireContext(), "Ulasan berhasil dikirim", Toast.LENGTH_SHORT).show()
                // RESULT_OK memberi tahu ReviewActivity agar memuat ulang daftar ulasan.
                requireActivity().setResult(Activity.RESULT_OK)
                requireActivity().finish()
            }

            is SubmitState.Failed -> {
                viewModel.consumeSubmitResult()
                Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
            }

            else -> Unit
        }
    }
}
