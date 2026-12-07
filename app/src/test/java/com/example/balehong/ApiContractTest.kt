package com.example.balehong

import com.example.balehong.data.normalizeWhatsAppNumber
import com.example.balehong.data.remote.ApiConfig
import com.example.balehong.data.remote.ApiResponse
import com.example.balehong.data.remote.KamarDto
import com.example.balehong.data.toRoom
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import okhttp3.HttpUrl.Companion.toHttpUrl

/** Memastikan bentuk JSON Laravel (KamarResource) terbaca benar dan dipetakan ke model UI. */
class ApiContractTest {

    private val json = """
        {
          "status": "success",
          "data": [{
            "id": 7, "nama_kamar": "Kamar Arjuna 213", "name": "Kamar Arjuna 213",
            "jenis_kasur": "Single Bed", "status": "available", "kapasitas": 2,
            "harga_harian": 75000, "harga_mingguan": 245000.0, "harga_bulanan": 2100000,
            "gambar_url": "http://localhost:8000/storage/kamar/Arjuna213.jpg",
            "fasilitas": [
              {"id": 1, "nama_fasilitas": "AC", "kategori": "Kamar"},
              {"id": 2, "nama_fasilitas": "  ", "kategori": "Kamar"}
            ],
            "campo_tak_dikenal": true
          }]
        }
    """.trimIndent()

    @Test
    fun kamarJson_isParsedAndMapped() {
        val type = object : TypeToken<ApiResponse<List<KamarDto>>>() {}.type
        val response: ApiResponse<List<KamarDto>> = Gson().fromJson(json, type)

        val room = response.data!!.single().toRoom()

        assertEquals(7, room.id)
        assertEquals("Kamar Arjuna 213", room.name)
        assertEquals(2, room.capacity)
        assertEquals(75_000L, room.dailyPrice)
        assertEquals(245_000L, room.weeklyPrice)
        assertEquals(2_100_000L, room.monthlyPrice)
        assertEquals(listOf("AC"), room.facilities) // fasilitas kosong dibuang
        assertTrue(room.isAvailable)
    }

    @Test
    fun missingFields_doNotCrash() {
        val room = Gson().fromJson("""{"id": 1}""", KamarDto::class.java).toRoom()

        assertEquals("Kamar", room.name)
        assertEquals(0L, room.dailyPrice)
        assertFalse(room.isAvailable)
        assertNull(room.imageUrl)
    }

    @Test
    fun localhostImageUrl_isRewrittenToServerHost() {
        val origin = ApiConfig.BASE_URL.toHttpUrl()

        val fromAbsolute = ApiConfig.resolveMediaUrl("http://localhost:8000/storage/kamar/a.jpg")!!
        assertTrue(fromAbsolute.startsWith("${origin.scheme}://${origin.host}"))
        assertTrue(fromAbsolute.endsWith("/storage/kamar/a.jpg"))

        val fromRelative = ApiConfig.resolveMediaUrl("/storage/kamar/a.jpg")!!
        assertTrue(fromRelative.startsWith("${origin.scheme}://${origin.host}"))

        assertEquals(
            "https://cdn.example.com/a.jpg",
            ApiConfig.resolveMediaUrl("https://cdn.example.com/a.jpg")
        )
        assertNull(ApiConfig.resolveMediaUrl(null))
    }

    @Test
    fun whatsAppNumber_isNormalized() {
        assertEquals("62822893633191", normalizeWhatsAppNumber("0822893633191"))
        assertEquals("62822893633191", normalizeWhatsAppNumber("+62 822-8936-33191"))
        assertEquals("62822893633191", normalizeWhatsAppNumber("822893633191"))
        assertNull(normalizeWhatsAppNumber(""))
        assertNull(normalizeWhatsAppNumber(null))
    }
}
