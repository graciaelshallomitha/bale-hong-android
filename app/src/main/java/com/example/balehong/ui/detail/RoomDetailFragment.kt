package com.example.balehong.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.balehong.MainActivity
import com.example.balehong.R
import com.example.balehong.data.FavoriteStore
import com.example.balehong.data.Room
import com.example.balehong.ui.common.FacilityUi
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.collectWhenStarted
import com.example.balehong.ui.common.loadRoomImage
import java.text.NumberFormat
import java.util.Locale

class RoomDetailFragment : Fragment() {

    private val viewModel: RoomDetailViewModel by viewModels()

    private var roomId: Int = INVALID_ID
    private var room: Room? = null
    private var selectedPeriod: PricePeriod = PricePeriod.DAILY

    private lateinit var favorites: FavoriteStore
    private lateinit var statusText: TextView
    private lateinit var panel: View
    private lateinit var reserveButton: TextView
    private lateinit var roomImage: ImageView
    private lateinit var favoriteIcon: ImageButton
    private lateinit var nameText: TextView
    private lateinit var bedTypeText: TextView
    private lateinit var capacityText: TextView
    private lateinit var priceText: TextView
    private lateinit var dailyChip: TextView
    private lateinit var weeklyChip: TextView
    private lateinit var monthlyChip: TextView
    private lateinit var facilitiesContainer: LinearLayout

    private enum class PricePeriod { DAILY, WEEKLY, MONTHLY }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        roomId = arguments?.getInt(ARG_ROOM_ID, INVALID_ID) ?: INVALID_ID
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_room_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        favorites = FavoriteStore.get(requireContext())

        statusText = view.findViewById(R.id.detail_status)
        panel = view.findViewById(R.id.detail_panel)
        reserveButton = view.findViewById(R.id.reserve_button)
        roomImage = view.findViewById(R.id.detail_room_image)
        favoriteIcon = view.findViewById(R.id.detail_favorite_button)
        nameText = view.findViewById(R.id.detail_room_name)
        bedTypeText = view.findViewById(R.id.detail_bed_type)
        capacityText = view.findViewById(R.id.detail_capacity)
        priceText = view.findViewById(R.id.detail_price)
        dailyChip = view.findViewById(R.id.price_daily)
        weeklyChip = view.findViewById(R.id.price_weekly)
        monthlyChip = view.findViewById(R.id.price_monthly)
        facilitiesContainer = view.findViewById(R.id.detail_facilities_container)

        view.findViewById<View>(R.id.button_back).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        favoriteIcon.setOnClickListener {
            room?.let {
                favorites.toggle(it.id)
                updateFavoriteIcon(it)
            }
        }

        dailyChip.setOnClickListener { selectPeriod(PricePeriod.DAILY) }
        weeklyChip.setOnClickListener { selectPeriod(PricePeriod.WEEKLY) }
        monthlyChip.setOnClickListener { selectPeriod(PricePeriod.MONTHLY) }

        reserveButton.setOnClickListener {
            // Kamar yang dilihat langsung terpilih di formulir reservasi.
            (activity as? MainActivity)?.openBookPage(roomId.takeIf { it != INVALID_ID })
        }

        if (roomId == INVALID_ID) {
            showStatus("Kamar tidak ditemukan.", retry = null)
            return
        }

        viewModel.load(roomId)

        collectWhenStarted {
            viewModel.room.collect { state ->
                when (state) {
                    UiState.Loading -> showStatus("Memuat detail kamar…", retry = null)
                    is UiState.Error -> showStatus(state.message) { viewModel.load(roomId, force = true) }
                    is UiState.Success -> showRoom(state.data)
                }
            }
        }
    }

    private fun showStatus(message: String, retry: (() -> Unit)?) {
        panel.visibility = View.GONE
        reserveButton.visibility = View.GONE
        statusText.visibility = View.VISIBLE
        statusText.text = if (retry != null) "$message\n\nKetuk untuk mencoba lagi" else message
        statusText.setOnClickListener { retry?.invoke() }
        statusText.isClickable = retry != null
    }

    private fun showRoom(data: Room) {
        room = data

        statusText.visibility = View.GONE
        panel.visibility = View.VISIBLE
        reserveButton.visibility = View.VISIBLE

        roomImage.loadRoomImage(data.imageUrl)
        nameText.text = data.name
        bedTypeText.text = data.bedType
        capacityText.text = data.capacity.toString()

        // Kamar yang sedang tidak tersedia tetap bisa ditanyakan lewat WhatsApp.
        reserveButton.text =
            if (data.isAvailable) "Reservasi Sekarang" else "Tanya Ketersediaan"

        FacilityUi.render(facilitiesContainer, data.facilities)

        updateFavoriteIcon(data)
        updatePrice(data)
    }

    private fun selectPeriod(period: PricePeriod) {
        selectedPeriod = period
        room?.let { updatePrice(it) }
    }

    private fun updateFavoriteIcon(data: Room) {
        val isFavorite = favorites.isFavorite(data.id)

        favoriteIcon.setImageResource(
            if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline
        )
        favoriteIcon.contentDescription =
            if (isFavorite) "Hapus dari kamar favorit" else "Tambahkan ke kamar favorit"
    }

    private fun updatePrice(data: Room) {
        val price = when (selectedPeriod) {
            PricePeriod.DAILY -> data.dailyPrice
            PricePeriod.WEEKLY -> data.weeklyPrice
            PricePeriod.MONTHLY -> data.monthlyPrice
        }

        priceText.text = if (price > 0) {
            "Rp${NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(price)}"
        } else {
            "Harga belum tersedia"
        }

        setChipState(dailyChip, selectedPeriod == PricePeriod.DAILY)
        setChipState(weeklyChip, selectedPeriod == PricePeriod.WEEKLY)
        setChipState(monthlyChip, selectedPeriod == PricePeriod.MONTHLY)
    }

    private fun setChipState(chip: TextView, active: Boolean) {
        chip.setBackgroundResource(
            if (active) R.drawable.bg_price_active else R.drawable.bg_price_inactive
        )
        chip.setTextColor(
            resources.getColor(if (active) R.color.white else R.color.bale_green, null)
        )
    }

    companion object {
        private const val ARG_ROOM_ID = "room_id"
        private const val INVALID_ID = -1

        fun newInstance(roomId: Int): RoomDetailFragment = RoomDetailFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ROOM_ID, roomId) }
        }
    }
}
