package com.example.balehong.ui.favorite

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.balehong.R
import com.example.balehong.data.FavoriteStore
import com.example.balehong.data.Room
import com.example.balehong.ui.CatalogViewModel
import com.example.balehong.ui.common.RoomCardBinder
import com.example.balehong.ui.common.StatusView
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.collectWhenStarted
import com.example.balehong.ui.navigation.Navigator

class FavoriteFragment : Fragment() {

    private val catalog: CatalogViewModel by activityViewModels()

    private lateinit var roomList: LinearLayout
    private lateinit var emptyState: TextView
    private lateinit var store: FavoriteStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_favorite, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        roomList = view.findViewById(R.id.favorite_room_list)
        emptyState = view.findViewById(R.id.favorite_empty_state)
        store = FavoriteStore.get(requireContext())

        catalog.ensureRoomsLoaded()

        collectWhenStarted {
            catalog.rooms.collect { render(it) }
        }
    }

    private fun render(state: UiState<List<Room>>) {
        when (state) {
            UiState.Loading -> {
                emptyState.visibility = View.GONE
                roomList.visibility = View.VISIBLE
                StatusView.show(roomList, "Memuat kamar favorit…")
            }

            is UiState.Error -> {
                emptyState.visibility = View.GONE
                roomList.visibility = View.VISIBLE
                StatusView.show(roomList, state.message) { catalog.loadRooms() }
            }

            is UiState.Success -> renderFavorites(state.data)
        }
    }

    private fun renderFavorites(rooms: List<Room>) {
        roomList.removeAllViews()

        // Favorit disimpan sebagai ID; data kamar selalu segar dari API.
        // Kamar yang sudah dihapus admin otomatis tidak tampil.
        val favoriteIds = store.ids()
        val favorites = rooms.filter { it.id in favoriteIds }

        emptyState.visibility = if (favorites.isEmpty()) View.VISIBLE else View.GONE
        roomList.visibility = if (favorites.isEmpty()) View.GONE else View.VISIBLE

        favorites.forEach { room ->
            val card = layoutInflater.inflate(R.layout.item_room, roomList, false)
            RoomCardBinder.bind(
                card = card,
                room = room,
                store = store,
                onFavoriteToggled = { renderFavorites(rooms) },
                onClick = { selected ->
                    Navigator.openRoomDetail(requireContext(), selected.id)
                }
            )
            roomList.addView(card)
        }
    }
}
