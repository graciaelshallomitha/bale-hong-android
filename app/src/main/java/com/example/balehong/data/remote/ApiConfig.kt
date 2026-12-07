package com.example.balehong.data.remote

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Konfigurasi alamat backend Laravel.
 *
 * - Emulator Android: 10.0.2.2 adalah alias untuk "localhost" milik laptop.
 * - HP fisik: ganti dengan IP laptop di jaringan Wi-Fi yang sama, mis. http://192.168.1.10:8000/api/
 *   (dan tambahkan IP tersebut di res/xml/network_security_config.xml).
 * - Produksi: gunakan HTTPS, lalu hapus izin cleartext di network_security_config.xml.
 *
 * Wajib diakhiri "/" karena Retrofit menggabungkannya dengan path relatif pada interface API.
 */
object ApiConfig {
    const val BASE_URL = "https://mitha-balehong-api.trpl25.com/api/"

    private val LOCAL_HOSTS = setOf("localhost", "127.0.0.1", "10.0.2.2")

    /**
     * Backend membentuk URL gambar dari APP_URL (mis. http://localhost:8000/storage/...).
     * Dari emulator, "localhost" menunjuk ke emulator itu sendiri, bukan laptop,
     * sehingga host tersebut diganti dengan host server yang dipakai Retrofit.
     * Path relatif ("/storage/...") juga dilengkapi dengan origin server.
     */
    fun resolveMediaUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null

        val origin = BASE_URL.toHttpUrl()

        if (raw.startsWith("/")) {
            return origin.newBuilder()
                .encodedPath(raw)
                .build()
                .toString()
        }

        val url = raw.toHttpUrlOrNull() ?: return raw
        if (url.host !in LOCAL_HOSTS) return raw

        return url.newBuilder()
            .scheme(origin.scheme)
            .host(origin.host)
            .port(origin.port)
            .build()
            .toString()
    }
}
