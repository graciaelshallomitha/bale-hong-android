package com.example.balehong.data

/** Model yang dipakai UI. Sengaja dipisah dari DTO agar UI tidak ikut berubah bila format JSON berubah. */
data class Room(
    val id: Int,
    val name: String,
    val bedType: String,
    val capacity: Int,
    val imageUrl: String?,
    val dailyPrice: Long,
    val weeklyPrice: Long,
    val monthlyPrice: Long,
    val facilities: List<String>,
    val isAvailable: Boolean
)

data class Rule(
    val title: String,
    val description: String
)
