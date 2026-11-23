package com.example.balehong.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Kontrak endpoint publik Laravel (routes/api.php). Path relatif terhadap ApiConfig.BASE_URL. */
interface BaleHongApi {

    @GET("rooms")
    suspend fun getRooms(): ApiResponse<List<KamarDto>>

    @GET("rooms/{id}")
    suspend fun getRoom(@Path("id") id: Int): ApiResponse<KamarDto>

    @GET("reviews")
    suspend fun getReviews(): ApiResponse<List<UlasanDto>>

    @POST("reviews")
    suspend fun createReview(@Body body: CreateReviewRequest): ApiResponse<UlasanDto>

    @GET("peraturan")
    suspend fun getRules(): ApiResponse<List<PeraturanDto>>

    @GET("fasilitas")
    suspend fun getFacilities(): ApiResponse<List<FasilitasDto>>

    /** data bisa null bila profil brand belum diisi admin. */
    @GET("profil-brand")
    suspend fun getBrandProfile(): ApiResponse<ProfilBrandDto>
}
