package com.example.balehong.data

import androidx.annotation.DrawableRes
import com.example.balehong.R

data class Room(
    val id: String,
    val name: String,
    val bedType: String,
    val capacity: Int,
    @DrawableRes val imageResId: Int,
    val dailyPrice: Int,
    val weeklyPrice: Int,
    val monthlyPrice: Int,
    val facilities: List<String>
)

object RoomRepository {
    val rooms: List<Room> = listOf(
        Room(
            id = "signature",
            name = "Signature",
            bedType = "Single Bed",
            capacity = 1,
            imageResId = R.drawable.room_signature,
            dailyPrice = 250_000,
            weeklyPrice = 750_000,
            monthlyPrice = 1_500_000,
            facilities = listOf("Token", "Meja Kursi", "AC", "TV", "Water Heater", "Closet Duduk", "Lemari")
        ),
        Room(
            id = "deluxe",
            name = "Deluxe",
            bedType = "Queen Size",
            capacity = 2,
            imageResId = R.drawable.room_deluxe,
            dailyPrice = 275_000,
            weeklyPrice = 1_000_000,
            monthlyPrice = 1_750_000,
            facilities = listOf("Token", "Meja Kursi", "AC", "TV", "Water Heater", "Closet Duduk", "Lemari")
        ),
        Room(
            id = "double_deluxe",
            name = "Double Deluxe",
            bedType = "Twin Bed",
            capacity = 2,
            imageResId = R.drawable.room_doubledeluxe,
            dailyPrice = 300_000,
            weeklyPrice = 1_250_000,
            monthlyPrice = 2_000_000,
            facilities = listOf("Token", "Meja Kursi", "AC", "TV", "Water Heater", "Closet Duduk", "Lemari")
        )
    )

    private val favoriteRoomIds = linkedSetOf<String>()

    fun isFavorite(roomId: String): Boolean = favoriteRoomIds.contains(roomId)

    fun toggleFavorite(roomId: String): Boolean {
        if (!favoriteRoomIds.add(roomId)) {
            favoriteRoomIds.remove(roomId)
        }
        return isFavorite(roomId)
    }

    fun getRoom(roomId: String): Room? = rooms.firstOrNull { it.id == roomId }

    fun getFavoriteRooms(): List<Room> = rooms.filter { isFavorite(it.id) }
}