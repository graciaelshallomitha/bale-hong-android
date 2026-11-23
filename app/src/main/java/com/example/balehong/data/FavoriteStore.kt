package com.example.balehong.data

import android.content.Context

/**
 * Penyimpanan kamar favorit yang persisten di memori perangkat (SharedPreferences).
 * Hanya ID kamar yang disimpan; data kamar selalu diambil dari API sehingga
 * harga dan ketersediaan tetap terbaru.
 */
class FavoriteStore private constructor(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun ids(): Set<Int> =
        prefs.getStringSet(KEY_IDS, emptySet()).orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()

    fun isFavorite(roomId: Int): Boolean = roomId in ids()

    /** @return true bila kamar sekarang menjadi favorit, false bila dihapus dari favorit. */
    fun toggle(roomId: Int): Boolean {
        // getStringSet() tidak boleh dimodifikasi langsung, jadi selalu bekerja pada salinan.
        val updated = ids().toMutableSet()
        val nowFavorite = updated.add(roomId)
        if (!nowFavorite) updated.remove(roomId)

        prefs.edit()
            .putStringSet(KEY_IDS, updated.map { it.toString() }.toSet())
            .apply()

        return nowFavorite
    }

    companion object {
        private const val PREFS_NAME = "balehong_favorites"
        private const val KEY_IDS = "favorite_room_ids"

        @Volatile
        private var instance: FavoriteStore? = null

        fun get(context: Context): FavoriteStore =
            instance ?: synchronized(this) {
                instance ?: FavoriteStore(context).also { instance = it }
            }
    }
}
