package com.example.balehong.ui.home

import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.graphics.Typeface
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.balehong.R
import com.example.balehong.data.Room
import com.example.balehong.data.Rule
import com.example.balehong.databinding.FragmentHomeBinding
import com.example.balehong.ui.CatalogViewModel
import com.example.balehong.ui.common.FacilityUi
import com.example.balehong.ui.common.StatusView
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.dp
import com.example.balehong.ui.base.Tab
import com.example.balehong.ui.common.collectWhenStarted
import com.example.balehong.ui.navigation.Navigator
import com.example.balehong.ui.common.loadRoomImage

class HomeFragment : Fragment() {

    private val catalog: CatalogViewModel by activityViewModels()

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupNavigation()

        catalog.ensureRoomsLoaded()
        catalog.ensureSharedFacilitiesLoaded()
        catalog.ensureRulesLoaded()

        collectWhenStarted {
            catalog.rooms.collect { renderRooms(it) }
        }
        collectWhenStarted {
            catalog.sharedFacilities.collect { renderSharedFacilities(it) }
        }
        collectWhenStarted {
            catalog.rules.collect { renderRules(it) }
        }
    }

    private fun setupNavigation() {
        val context = requireContext()

        binding.shortcutRooms.setOnClickListener { Navigator.openTab(context, Tab.ROOMS) }
        binding.shortcutReview.setOnClickListener { Navigator.openTab(context, Tab.REVIEW) }
        binding.shortcutFavorite.setOnClickListener { Navigator.openFavorite(context) }
        binding.shortcutBooking.setOnClickListener { Navigator.openTab(context, Tab.BOOK) }
        binding.actionAllRooms.setOnClickListener { Navigator.openTab(context, Tab.ROOMS) }
    }

    // ---------- Pilihan kamar (dua kamar pertama dari API) ----------

    private fun renderRooms(state: UiState<List<Room>>) {
        when (state) {
            UiState.Loading -> {
                setCardsVisible(first = false, second = false)
                showRoomsStatus("Memuat kamar…", retry = null)
            }

            is UiState.Error -> {
                setCardsVisible(first = false, second = false)
                showRoomsStatus("${state.message}\n\nKetuk untuk mencoba lagi") { catalog.loadRooms() }
            }

            is UiState.Success -> {
                val preview = state.data.take(2)

                if (preview.isEmpty()) {
                    setCardsVisible(first = false, second = false)
                    showRoomsStatus("Belum ada kamar yang tersedia.", retry = null)
                    return
                }

                binding.homeRoomsStatus.visibility = View.GONE

                bindPreview(
                    room = preview[0],
                    card = binding.cardSignature,
                    image = binding.homeRoom1Image,
                    name = binding.homeRoom1Name,
                    bed = binding.homeRoom1Bed,
                    capacity = binding.homeRoom1Capacity
                )

                val second = preview.getOrNull(1)
                if (second != null) {
                    bindPreview(
                        room = second,
                        card = binding.cardDeluxe,
                        image = binding.homeRoom2Image,
                        name = binding.homeRoom2Name,
                        bed = binding.homeRoom2Bed,
                        capacity = binding.homeRoom2Capacity
                    )
                }

                setCardsVisible(first = true, second = second != null)
            }
        }
    }

    private fun bindPreview(
        room: Room,
        card: View,
        image: android.widget.ImageView,
        name: TextView,
        bed: TextView,
        capacity: TextView
    ) {
        image.loadRoomImage(room.imageUrl)
        image.contentDescription = "Kamar ${room.name}"
        name.text = room.name
        bed.text = room.bedType
        capacity.text = room.capacity.toString()
        card.setOnClickListener { Navigator.openRoomDetail(requireContext(), room.id) }
    }

    /** INVISIBLE (bukan GONE) agar lebar kartu tetap separuh layar saat hanya ada satu kamar. */
    private fun setCardsVisible(first: Boolean, second: Boolean) {
        binding.cardSignature.visibility = if (first) View.VISIBLE else View.INVISIBLE
        binding.cardDeluxe.visibility = if (second) View.VISIBLE else View.INVISIBLE
    }

    private fun showRoomsStatus(message: String, retry: (() -> Unit)?) {
        binding.homeRoomsStatus.apply {
            visibility = View.VISIBLE
            text = message
            isClickable = retry != null
            setOnClickListener { retry?.invoke() }
        }
    }

    // ---------- Fasilitas bersama ----------

    private fun renderSharedFacilities(state: UiState<List<String>>) {
        val container = binding.sharedFacilitiesContainer

        when (state) {
            UiState.Loading -> {
                setSectionVisible(binding.sharedFacilitiesTitle, container, true)
                StatusView.show(container, "Memuat fasilitas…")
            }

            is UiState.Error -> {
                setSectionVisible(binding.sharedFacilitiesTitle, container, true)
                StatusView.show(container, state.message) { catalog.loadSharedFacilities() }
            }

            is UiState.Success -> {
                // Tanpa data, seluruh bagian disembunyikan agar tidak menampilkan judul kosong.
                setSectionVisible(binding.sharedFacilitiesTitle, container, state.data.isNotEmpty())
                if (state.data.isNotEmpty()) FacilityUi.render(container, state.data)
            }
        }
    }

    // ---------- Peraturan ----------

    private fun renderRules(state: UiState<List<Rule>>) {
        val container = binding.rulesContainer

        when (state) {
            UiState.Loading -> {
                setSectionVisible(binding.rulesTitle, container, true)
                StatusView.show(container, "Memuat peraturan…")
            }

            is UiState.Error -> {
                setSectionVisible(binding.rulesTitle, container, true)
                StatusView.show(container, state.message) { catalog.loadRules() }
            }

            is UiState.Success -> {
                setSectionVisible(binding.rulesTitle, container, state.data.isNotEmpty())
                container.removeAllViews()
                state.data.forEach { container.addView(ruleRow(it)) }
            }
        }
    }

    private fun setSectionVisible(title: View, content: View, visible: Boolean) {
        val v = if (visible) View.VISIBLE else View.GONE
        title.visibility = v
        content.visibility = v
    }

    /** Baris peraturan mengikuti desain sebelumnya: bullet hijau + teks. */
    private fun ruleRow(rule: Rule): View {
        val context = requireContext()

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = context.dp(4) }
        }

        row.addView(
            TextView(context).apply {
                text = "•"
                gravity = Gravity.CENTER
                textSize = 30f
                setTextColor(android.graphics.Color.parseColor("#86BCA0"))
                layoutParams = LinearLayout.LayoutParams(
                    context.dp(22),
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        )

        row.addView(
            TextView(context).apply {
                // Judul ditebalkan, deskripsi di baris berikutnya (bila keduanya ada).
                text = SpannableStringBuilder().apply {
                    if (rule.title.isNotEmpty()) {
                        append(rule.title)
                        setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                    if (rule.title.isNotEmpty() && rule.description.isNotEmpty()) append("\n")
                    append(rule.description)
                }
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.bale_green_dark))
                typeface = ResourcesCompat.getFont(context, R.font.jost_regular)
                setLineSpacing(context.dp(3).toFloat(), 1f)
                setPadding(0, 0, 0, context.dp(4))
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply { marginStart = context.dp(3) }
            }
        )

        return row
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
