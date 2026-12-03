package com.example.balehong.ui.rooms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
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

class RoomsFragment : Fragment() {

    private val catalog: CatalogViewModel by activityViewModels()

    private lateinit var roomList: LinearLayout
    private lateinit var favorites: FavoriteStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_rooms, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        roomList = view.findViewById(R.id.room_list_container)
        favorites = FavoriteStore.get(requireContext())

        catalog.ensureRoomsLoaded()

        collectWhenStarted {
            catalog.rooms.collect { render(it) }
        }
    }

    private fun render(state: UiState<List<Room>>) {
        when (state) {
            UiState.Loading -> StatusView.show(roomList, "Memuat daftar kamar…")

            is UiState.Error -> StatusView.show(roomList, state.message) { catalog.loadRooms() }

            is UiState.Success -> {
                roomList.removeAllViews()

                if (state.data.isEmpty()) {
                    StatusView.show(roomList, "Belum ada kamar yang tersedia.")
                    return
                }

                state.data.forEach { room ->
                    val card = layoutInflater.inflate(R.layout.item_room, roomList, false)
                    RoomCardBinder.bind(card, room, favorites) { selected ->
                        Navigator.openRoomDetail(requireContext(), selected.id)
                    }
                    roomList.addView(card)
                }
            }
        }
    }
}
