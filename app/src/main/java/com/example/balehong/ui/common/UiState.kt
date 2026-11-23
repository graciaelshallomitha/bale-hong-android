package com.example.balehong.ui.common

import com.example.balehong.data.toUserMessage

/** Tiga kondisi yang selalu mungkin pada pemanggilan API: sedang memuat, berhasil, atau gagal. */
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

fun <T> Result<T>.toUiState(): UiState<T> = fold(
    onSuccess = { UiState.Success(it) },
    onFailure = { UiState.Error(it.toUserMessage()) }
)
