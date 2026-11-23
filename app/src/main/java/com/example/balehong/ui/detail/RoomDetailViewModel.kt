package com.example.balehong.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.balehong.data.BaleHongRepository
import com.example.balehong.data.Room
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoomDetailViewModel : ViewModel() {

    private val repository = BaleHongRepository()

    private val _room = MutableStateFlow<UiState<Room>>(UiState.Loading)
    val room: StateFlow<UiState<Room>> = _room.asStateFlow()

    private var requestedId: Int? = null

    /** Aman dipanggil berulang (mis. setelah rotasi layar): hanya memuat bila ID baru atau sebelumnya gagal. */
    fun load(roomId: Int, force: Boolean = false) {
        if (!force && requestedId == roomId && _room.value !is UiState.Error) return

        requestedId = roomId
        _room.value = UiState.Loading
        viewModelScope.launch { _room.value = repository.getRoom(roomId).toUiState() }
    }
}