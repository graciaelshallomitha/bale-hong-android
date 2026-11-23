package com.example.balehong.data.remote

import com.google.gson.annotations.SerializedName

/**
 * DTO = bentuk data persis seperti JSON dari Laravel.
 * Semua field dibuat nullable/berdefault agar aplikasi tidak crash
 * bila backend mengirim null atau menghilangkan field.
 *
 * Backend mengirim banyak alias (nama_kamar & name, harga_harian & price_per_day, ...).
 * Android hanya memakai satu nama kanonis (bahasa Indonesia sesuai kolom database).
 */

/** Pembungkus umum: { "status": "success", "message": "...", "data": ... } */
data class ApiResponse<T>(
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null
)

data class KamarDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama_kamar") val namaKamar: String? = null,
    @SerializedName("jenis_kasur") val jenisKasur: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("kapasitas") val kapasitas: Int? = null,
    @SerializedName("harga_harian") val hargaHarian: Double? = null,
    @SerializedName("harga_mingguan") val hargaMingguan: Double? = null,
    @SerializedName("harga_bulanan") val hargaBulanan: Double? = null,
    @SerializedName("gambar_url") val gambarUrl: String? = null,
    @SerializedName("images") val images: List<String>? = null,
    @SerializedName("fasilitas") val fasilitas: List<FasilitasDto>? = null
)

data class FasilitasDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama_fasilitas") val namaFasilitas: String? = null,
    @SerializedName("kategori") val kategori: String? = null
)

data class UlasanDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("nama_pengunjung") val namaPengunjung: String? = null,
    @SerializedName("rating") val rating: Int? = null,
    @SerializedName("teks") val teks: String? = null
)

data class PeraturanDto(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("judul") val judul: String? = null,
    @SerializedName("deskripsi") val deskripsi: String? = null
)

data class ProfilBrandDto(
    @SerializedName("no_telp") val noTelp: String? = null
)

/** Body untuk POST /api/reviews (validasi: rating 1..5, teks wajib). */
data class CreateReviewRequest(
    @SerializedName("nama_pengunjung") val namaPengunjung: String,
    @SerializedName("rating") val rating: Int,
    @SerializedName("teks") val teks: String
)
