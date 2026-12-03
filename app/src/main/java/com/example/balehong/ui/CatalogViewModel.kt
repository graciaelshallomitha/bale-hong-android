package com.example.balehong.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.balehong.data.BaleHongRepository
import com.example.balehong.data.Room
import com.example.balehong.data.Rule
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Data katalog yang dipakai beberapa layar (Home, Rooms, Favorite, Book).
 * Di-scope ke Activity sehingga data dimuat sekali dan tidak diunduh ulang
 * setiap pengguna berpindah halaman.
 */
class CatalogViewModel : ViewModel() {

    private val repository = BaleHongRepository()

    private val _rooms = MutableStateFlow<UiState<List<Room>>>(UiState.Loading)
    val rooms: StateFlow<UiState<List<Room>>> = _rooms.asStateFlow()

    private val _sharedFacilities = MutableStateFlow<UiState<List<String>>>(UiState.Loading)
    val sharedFacilities: StateFlow<UiState<List<String>>> = _sharedFacilities.asStateFlow()

    private val _rules = MutableStateFlow<UiState<List<Rule>>>(UiState.Loading)
    val rules: StateFlow<UiState<List<Rule>>> = _rules.asStateFlow()

    /** Nomor WhatsApp pengelola (format internasional); null bila belum tersedia. */
    private val _contactNumber = MutableStateFlow<String?>(null)
    val contactNumber: StateFlow<String?> = _contactNumber.asStateFlow()

    // Setiap Activity punya instance sendiri, jadi data hanya dimuat bila layar tersebut membutuhkannya.
    private var roomsRequested = false
    private var sharedFacilitiesRequested = false
    private var rulesRequested = false
    private var contactRequested = false

    /** Memuat kamar bila belum pernah diminta, atau mengulang bila sebelumnya gagal. */
    fun ensureRoomsLoaded() {
        if (!roomsRequested || _rooms.value is UiState.Error) loadRooms()
    }

    fun ensureSharedFacilitiesLoaded() {
        if (!sharedFacilitiesRequested || _sharedFacilities.value is UiState.Error) loadSharedFacilities()
    }

    fun ensureRulesLoaded() {
        if (!rulesRequested || _rules.value is UiState.Error) loadRules()
    }

    fun ensureContactNumberLoaded() {
        if (!contactRequested) loadContactNumber()
    }

    fun loadRooms() {
        roomsRequested = true
        _rooms.value = UiState.Loading
        viewModelScope.launch { _rooms.value = repository.getRooms().toUiState() }
    }

    fun loadSharedFacilities() {
        sharedFacilitiesRequested = true
        _sharedFacilities.value = UiState.Loading
        viewModelScope.launch {
            _sharedFacilities.value = repository.getSharedFacilities().toUiState()
        }
    }

    fun loadRules() {
        rulesRequested = true
        _rules.value = UiState.Loading
        viewModelScope.launch { _rules.value = repository.getRules().toUiState() }
    }

    fun loadContactNumber() {
        contactRequested = true
        viewModelScope.launch {
            repository.getContactNumber().onSuccess { _contactNumber.value = it }
        }
    }
}
