package com.example.balehong.ui.book

import androidx.lifecycle.ViewModel

class BookViewModel : ViewModel() {

    var name: String = ""

    /** ID kamar yang dipilih (dari API); null berarti belum memilih. */
    var selectedRoomId: Int? = null

    var checkInDate: String = ""
    var checkOutDate: String = ""
    var additionalQuestion: String = ""

}
