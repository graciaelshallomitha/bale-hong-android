package com.example.balehong.data

import com.example.balehong.data.remote.BaleHongApi
import com.example.balehong.data.remote.CreateReviewRequest
import com.example.balehong.data.remote.RetrofitClient

/**
 * Satu pintu data untuk UI. ViewModel tidak perlu tahu Retrofit/JSON.
 * Semua fungsi mengembalikan Result sehingga error jaringan ditangani di satu tempat.
 */
class BaleHongRepository(
    private val api: BaleHongApi = RetrofitClient.api
) {

    suspend fun getRooms(): Result<List<Room>> = safeApiCall {
        api.getRooms().data.orEmpty().map { it.toRoom() }
    }

    suspend fun getRoom(id: Int): Result<Room> = safeApiCall {
        api.getRoom(id).data?.toRoom() ?: throw NoSuchElementException("Kamar $id tidak ada")
    }

    suspend fun getReviews(): Result<List<Review>> = safeApiCall {
        api.getReviews().data.orEmpty().map { it.toReview() }
    }

    suspend fun submitReview(name: String, message: String, rating: Int): Result<Unit> =
        safeApiCall {
            api.createReview(
                CreateReviewRequest(
                    namaPengunjung = name,
                    rating = rating,
                    teks = message
                )
            )
            Unit
        }

    suspend fun getRules(): Result<List<Rule>> = safeApiCall {
        api.getRules().data.orEmpty()
            .map { it.toRule() }
            .filter { it.title.isNotEmpty() || it.description.isNotEmpty() }
    }

    suspend fun getSharedFacilities(): Result<List<String>> = safeApiCall {
        api.getFacilities().data.orEmpty().toSharedFacilityNames()
    }

    /** Nomor WhatsApp pengelola dari profil brand (sudah dinormalisasi), null bila belum diisi. */
    suspend fun getContactNumber(): Result<String?> = safeApiCall {
        normalizeWhatsAppNumber(api.getBrandProfile().data?.noTelp)
    }
}
