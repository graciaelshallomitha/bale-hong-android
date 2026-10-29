package com.example.balehong.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.balehong.MainActivity
import com.example.balehong.R
import com.example.balehong.data.Room
import com.example.balehong.data.RoomRepository
import java.text.NumberFormat
import java.util.Locale

class RoomDetailFragment : Fragment() {
    private var roomId: String = "signature"
    private var selectedPeriod: PricePeriod = PricePeriod.DAILY
    private lateinit var room: Room
    private lateinit var favoriteIcon: TextView
    private lateinit var priceText: TextView
    private lateinit var dailyChip: TextView
    private lateinit var weeklyChip: TextView
    private lateinit var monthlyChip: TextView

    private enum class PricePeriod { DAILY, WEEKLY, MONTHLY }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        roomId = arguments?.getString(ARG_ROOM_ID) ?: "signature"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_room_detail, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val selectedRoom = RoomRepository.getRoom(roomId)
        if (selectedRoom == null) {
            (activity as? MainActivity)?.openRoomsPage()
            return
        }
        room = selectedRoom

        view.findViewById<ImageView>(R.id.detail_room_image).setImageResource(room.imageResId)
        view.findViewById<TextView>(R.id.detail_room_name).text = room.name
        view.findViewById<TextView>(R.id.detail_bed_type).text = room.bedType
        view.findViewById<TextView>(R.id.detail_capacity).text = room.capacity.toString()

        favoriteIcon = view.findViewById(R.id.detail_favorite_heart)
        priceText = view.findViewById(R.id.detail_price)
        dailyChip = view.findViewById(R.id.price_daily)
        weeklyChip = view.findViewById(R.id.price_weekly)
        monthlyChip = view.findViewById(R.id.price_monthly)

        view.findViewById<View>(R.id.detail_back_button).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
        view.findViewById<View>(R.id.detail_favorite_button).setOnClickListener {
            RoomRepository.toggleFavorite(room.id)
            updateFavoriteIcon()
        }
        view.findViewById<View>(R.id.price_daily).setOnClickListener {
            selectedPeriod = PricePeriod.DAILY
            updatePrice()
        }
        view.findViewById<View>(R.id.price_weekly).setOnClickListener {
            selectedPeriod = PricePeriod.WEEKLY
            updatePrice()
        }
        view.findViewById<View>(R.id.price_monthly).setOnClickListener {
            selectedPeriod = PricePeriod.MONTHLY
            updatePrice()
        }
        view.findViewById<View>(R.id.reserve_button).setOnClickListener {
            (activity as? MainActivity)?.openBookPage()
        }

        val facilitiesContainer = view.findViewById<LinearLayout>(R.id.detail_facilities_container)
        var currentRow = newFacilityRow()
        facilitiesContainer.addView(currentRow)
        room.facilities.forEachIndexed { index, facility ->
            if (index == 4) {
                currentRow = newFacilityRow()
                facilitiesContainer.addView(currentRow)
            }
            val chip = TextView(requireContext()).apply {
                text = facility
                setTextColor(resources.getColor(R.color.white, null))
                textSize = 12f
                setPadding(dp(12), dp(8), dp(12), dp(8))
                background = resources.getDrawable(R.drawable.bg_facility_chip, null)
                isSingleLine = true
            }
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, dp(8), dp(8))
            currentRow.addView(chip, params)
        }

        updateFavoriteIcon()
        updatePrice()
    }

    private fun updateFavoriteIcon() {
        val isFavorite = RoomRepository.isFavorite(room.id)
        favoriteIcon.text = if (isFavorite) "♥" else "♡"
        favoriteIcon.setTextColor(
            resources.getColor(if (isFavorite) R.color.favorite_red else R.color.bale_green, null)
        )
        view?.findViewById<View>(R.id.detail_favorite_button)?.contentDescription =
            if (isFavorite) "Hapus dari kamar favorite" else "Tambahkan ke kamar favorite"
    }

    private fun updatePrice() {
        val price = when (selectedPeriod) {
            PricePeriod.DAILY -> room.dailyPrice
            PricePeriod.WEEKLY -> room.weeklyPrice
            PricePeriod.MONTHLY -> room.monthlyPrice
        }
        priceText.text = "Rp. ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(price)}"
        setChipState(dailyChip, selectedPeriod == PricePeriod.DAILY)
        setChipState(weeklyChip, selectedPeriod == PricePeriod.WEEKLY)
        setChipState(monthlyChip, selectedPeriod == PricePeriod.MONTHLY)
    }

    private fun setChipState(chip: TextView, active: Boolean) {
        chip.setBackgroundResource(if (active) R.drawable.bg_price_active else R.drawable.bg_price_inactive)
        chip.setTextColor(resources.getColor(if (active) R.color.white else R.color.bale_green, null))
    }

    private fun newFacilityRow(): LinearLayout = LinearLayout(requireContext()).apply {
        orientation = LinearLayout.HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val ARG_ROOM_ID = "room_id"

        fun newInstance(roomId: String) = RoomDetailFragment().apply {
            arguments = Bundle().apply { putString(ARG_ROOM_ID, roomId) }
        }
    }
}