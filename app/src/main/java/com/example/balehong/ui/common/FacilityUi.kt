package com.example.balehong.ui.common

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.example.balehong.R
import com.google.android.material.chip.ChipGroup

/** Membangun chip fasilitas dari nama fasilitas yang dikirim backend. */
object FacilityUi {

    /**
     * Nama fasilitas dibuat admin (bebas), jadi ikon dicocokkan lewat kata kunci.
     * Fasilitas tanpa ikon yang cocok tetap tampil sebagai chip teks.
     */
    @DrawableRes
    fun iconFor(name: String): Int? {
        val n = name.lowercase()
        return when {
            "token" in n || "listrik" in n -> R.drawable.ic_token
            "meja" in n || "kursi" in n -> R.drawable.ic_rooms
            n == "ac" || "air conditioner" in n -> R.drawable.ic_ac
            "tv" in n || "televisi" in n -> R.drawable.ic_tv
            "water heater" in n || "pemanas" in n -> R.drawable.ic_water_heater
            "closet" in n || "toilet" in n || "kamar mandi" in n -> R.drawable.ic_toilet
            "lemari" in n -> R.drawable.ic_wardrobe
            "kasur" in n || "bed" in n -> R.drawable.ic_bed
            "ruang tamu" in n -> R.drawable.ic_living
            "wifi" in n || "wi-fi" in n -> R.drawable.ic_wifi
            "dapur" in n -> R.drawable.ic_kitchen
            "parkir" in n -> R.drawable.ic_parking
            "cctv" in n -> R.drawable.ic_cctv
            "mushola" in n || "musholla" in n || "masjid" in n -> R.drawable.ic_mosque
            else -> null
        }
    }

    /**
     * Mengisi container dengan chip yang otomatis berpindah baris bila tidak muat
     * (ChipGroup berperan sebagai flow layout).
     */
    fun render(container: ViewGroup, names: List<String>) {
        val context = container.context
        container.removeAllViews()

        val group = ChipGroup(context).apply {
            chipSpacingHorizontal = context.dp(8)
            chipSpacingVertical = context.dp(8)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        names.forEach { group.addView(chip(context, it)) }
        container.addView(group)
    }

    private fun chip(context: Context, name: String): View {
        val white = ContextCompat.getColor(context, R.color.white)

        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_facility_chip)
            setPadding(context.dp(10), context.dp(8), context.dp(10), context.dp(8))

            val iconRes = iconFor(name)
            if (iconRes != null) {
                addView(
                    ImageView(context).apply {
                        layoutParams = LinearLayout.LayoutParams(context.dp(16), context.dp(16))
                        setImageResource(iconRes)
                        setColorFilter(white)
                        contentDescription = null
                    }
                )
            }

            addView(
                TextView(context).apply {
                    text = name
                    textSize = 12f
                    setTextColor(white)
                    typeface = ResourcesCompat.getFont(context, R.font.jost_medium)
                    includeFontPadding = false
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { marginStart = if (iconRes != null) context.dp(6) else 0 }
                }
            )
        }
    }
}
