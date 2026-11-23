package com.example.balehong.data

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Membungkus pemanggilan jaringan menjadi Result.
 * CancellationException WAJIB dilempar ulang; bila ditelan, coroutine yang sudah
 * dibatalkan (mis. pengguna keluar dari layar) akan tetap "hidup".
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Mengubah exception teknis menjadi pesan yang bisa dipahami pengguna. */
fun Throwable.toUserMessage(): String = when (this) {
    is UnknownHostException, is ConnectException ->
        "Tidak dapat terhubung ke server. Periksa koneksi internet atau alamat server."

    is SocketTimeoutException ->
        "Server terlalu lama merespons. Silakan coba lagi."

    is HttpException -> when (code()) {
        404 -> "Data tidak ditemukan."
        422 -> validationMessage() ?: "Data yang dikirim belum valid."
        429 -> "Terlalu banyak permintaan. Coba lagi beberapa saat lagi."
        in 500..599 -> "Terjadi gangguan pada server. Coba lagi nanti."
        else -> "Terjadi kesalahan (kode ${code()})."
    }

    is NoSuchElementException -> "Data tidak ditemukan."
    is JsonParseException -> "Format data dari server tidak sesuai."
    is IOException -> "Koneksi bermasalah. Silakan coba lagi."
    else -> "Terjadi kesalahan yang tidak terduga."
}

/** Laravel: { "message": "...", "errors": { "teks": ["Pesan pertama"] } } */
private fun HttpException.validationMessage(): String? {
    return try {
        val body = response()?.errorBody()?.string() ?: return null
        val json = JsonParser.parseString(body).asJsonObject

        val firstError = json.getAsJsonObject("errors")
            ?.entrySet()
            ?.firstOrNull()
            ?.value
            ?.asJsonArray
            ?.firstOrNull()
            ?.asString

        firstError ?: json.get("message")?.asString
    } catch (e: Exception) {
        null
    }
}
