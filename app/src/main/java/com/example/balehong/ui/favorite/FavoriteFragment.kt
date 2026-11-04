package com.example.balehong.ui.favorite

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.balehong.MainActivity
import com.example.balehong.R
import com.example.balehong.data.Room
import com.example.balehong.data.RoomRepository

class FavoriteFragment : Fragment() {
    private lateinit var roomList: LinearLayout
    private lateinit var emptyState: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_favorite, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        roomList = view.findViewById(R.id.favorite_room_list)
        emptyState = view.findViewById(R.id.favorite_empty_state)
        renderFavorites()
    }

    override fun onResume() {
        super.onResume()
        if (::roomList.isInitialized) renderFavorites()
    }

    private fun renderFavorites() {
        roomList.removeAllViews()
        val favorites = RoomRepository.getFavoriteRooms()
        emptyState.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
        roomList.visibility = if (favorites.isEmpty()) View.GONE else View.VISIBLE

        favorites.forEach { room ->
            val card = layoutInflater.inflate(R.layout.item_room, roomList, false)
            bindRoomCard(card, room)
            roomList.addView(card)
        }
    }

    private fun bindRoomCard(card: View, room: Room) {
        card.findViewById<ImageView>(R.id.room_image).setImageResource(room.imageResId)
        card.findViewById<TextView>(R.id.room_name).text = room.name
        card.findViewById<TextView>(R.id.room_bed_type).text = room.bedType
        card.findViewById<TextView>(R.id.room_capacity).text = room.capacity.toString()
        updateFavoriteIcon(card, room.id)

        card.findViewById<FrameLayout>(R.id.favorite_button).setOnClickListener {
            RoomRepository.toggleFavorite(room.id)
            renderFavorites()
        }
        card.setOnClickListener {
            (activity as? MainActivity)?.openRoomDetail(room.id)
        }
    }

    private fun updateFavoriteIcon(card: View, roomId: String) {
        val heart = card.findViewById<ImageView>(R.id.favorite_heart)
        val favorite = RoomRepository.isFavorite(roomId)

        heart.setImageResource(
            if (favorite) {
                R.drawable.ic_favorite_filled
            } else {
                R.drawable.ic_favorite_outline
            }
        )
    }
}