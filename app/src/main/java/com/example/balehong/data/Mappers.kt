package com.example.balehong.data

import com.example.balehong.data.remote.ApiConfig
import com.example.balehong.data.remote.FasilitasDto
import com.example.balehong.data.remote.KamarDto
import com.example.balehong.data.remote.PeraturanDto
import com.example.balehong.data.remote.UlasanDto

fun KamarDto.toRoom(): Room = Room(
    id = id,
    name = namaKamar?.trim().takeUnless { it.isNullOrEmpty() } ?: "Kamar",
    bedType = jenisKasur?.trim().takeUnless { it.isNullOrEmpty() } ?: "-",
    capacity = kapasitas ?: 0,
    imageUrl = ApiConfig.resolveMediaUrl(gambarUrl ?: images?.firstOrNull()),
    dailyPrice = (hargaHarian ?: 0.0).toLong(),
    weeklyPrice = (hargaMingguan ?: 0.0).toLong(),
    monthlyPrice = (hargaBulanan ?: 0.0).toLong(),
    facilities = fasilitas.orEmpty().mapNotNull { it.namaFasilitas?.trim()?.takeIf(String::isNotEmpty) },
    isAvailable = status == "available"
)

fun UlasanDto.toReview(): Review = Review(
    id = id,
    name = namaPengunjung?.trim().takeUnless { it.isNullOrEmpty() } ?: "Anonim",
    message = teks.orEmpty(),
    rating = (rating ?: 0).coerceIn(0, 5)
)

fun PeraturanDto.toRule(): Rule = Rule(
    title = judul?.trim().orEmpty(),
    description = deskripsi?.trim().orEmpty()
)

/** Fasilitas bersama = kategori "Umum" (kategori "Kamar" dipakai pada detail kamar). */
fun List<FasilitasDto>.toSharedFacilityNames(): List<String> =
    filter { it.kategori.equals("Umum", ignoreCase = true) }
        .mapNotNull { it.namaFasilitas?.trim()?.takeIf(String::isNotEmpty) }
        .distinctBy { it.lowercase() }

/**
 * Backend menyimpan nomor apa adanya (mis. "0822893633191"), sedangkan wa.me
 * memerlukan format internasional tanpa "+" atau "0" di depan.
 */
fun normalizeWhatsAppNumber(raw: String?): String? {
    val digits = raw.orEmpty().filter(Char::isDigit)
    if (digits.isEmpty()) return null

    return when {
        digits.startsWith("62") -> digits
        digits.startsWith("0") -> "62" + digits.drop(1)
        digits.startsWith("8") -> "62$digits"
        else -> digits
    }
}
