package com.example.balehong.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.balehong.data.BaleHongRepository
import com.example.balehong.data.Review
import com.example.balehong.data.toUserMessage
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SubmitState {
    object Idle : SubmitState
    object Submitting : SubmitState
    object Success : SubmitState
    data class Failed(val message: String) : SubmitState
}

/** Dibagi oleh ReviewFragment dan AddReviewFragment (scope Activity). */
class ReviewViewModel : ViewModel() {

    private val repository = BaleHongRepository()

    private val _reviews = MutableStateFlow<UiState<List<Review>>>(UiState.Loading)
    val reviews: StateFlow<UiState<List<Review>>> = _reviews.asStateFlow()

    private val _submitState = MutableStateFlow<SubmitState>(SubmitState.Idle)
    val submitState: StateFlow<SubmitState> = _submitState.asStateFlow()

    private var requested = false

    /** Dipanggil layar daftar ulasan; layar Tambah Ulasan tidak perlu mengunduh daftar. */
    fun loadIfNeeded() {
        if (!requested) loadReviews()
    }

    /** Bila data lama sudah ada, tetap ditampilkan selama pembaruan berjalan di latar belakang. */
    fun loadReviews() {
        requested = true
        if (_reviews.value !is UiState.Success) _reviews.value = UiState.Loading

        viewModelScope.launch {
            val result = repository.getReviews().toUiState()
            // Gagal memperbarui tidak boleh menghapus daftar yang sudah tampil.
            if (result is UiState.Success || _reviews.value !is UiState.Success) {
                _reviews.value = result
            }
        }
    }

    fun submitReview(name: String, message: String, rating: Int) {
        if (_submitState.value is SubmitState.Submitting) return // cegah kirim ganda

        _submitState.value = SubmitState.Submitting
        viewModelScope.launch {
            repository.submitReview(name, message, rating).fold(
                // Daftar ulasan dimuat ulang oleh ReviewActivity ketika menerima RESULT_OK.
                onSuccess = { _submitState.value = SubmitState.Success },
                onFailure = { _submitState.value = SubmitState.Failed(it.toUserMessage()) }
            )
        }
    }

    /** Dipanggil setelah UI menampilkan hasil kirim, agar tidak muncul lagi saat layar dibuat ulang. */
    fun consumeSubmitResult() {
        _submitState.value = SubmitState.Idle
    }
}
