package com.example.balehong.ui.common

import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.example.balehong.R
import com.example.balehong.data.FavoriteStore
import com.example.balehong.data.Room

/** Dipakai bersama oleh halaman Rooms dan Favorite agar kartu kamar tampil konsisten. */
object RoomCardBinder {

    fun bind(
        card: View,
        room: Room,
        store: FavoriteStore,
        onFavoriteToggled: () -> Unit = {},
        onClick: (Room) -> Unit
    ) {
        card.findViewById<ImageView>(R.id.room_image).apply {
            loadRoomImage(room.imageUrl)
            contentDescription = "Foto ${room.name}"
        }
        card.findViewById<TextView>(R.id.room_name).text = room.name
        card.findViewById<TextView>(R.id.room_bed_type).text = room.bedType
        card.findViewById<TextView>(R.id.room_capacity).text = room.capacity.toString()

        updateHeart(card, store.isFavorite(room.id))

        card.findViewById<FrameLayout>(R.id.favorite_button).setOnClickListener {
            val nowFavorite = store.toggle(room.id)
            updateHeart(card, nowFavorite)
            onFavoriteToggled()
        }
        card.setOnClickListener { onClick(room) }
    }

    private fun updateHeart(card: View, favorite: Boolean) {
        card.findViewById<ImageView>(R.id.favorite_heart).setImageResource(
            if (favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline
        )
    }
}
