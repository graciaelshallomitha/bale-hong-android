package com.example.balehong.ui.book

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.balehong.R
import com.example.balehong.databinding.FragmentBookBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.view.Gravity
import android.widget.TextView
import android.graphics.Color
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import androidx.fragment.app.activityViewModels
import com.example.balehong.data.Room
import com.example.balehong.ui.CatalogViewModel
import com.example.balehong.ui.common.UiState
import com.example.balehong.ui.common.collectWhenStarted
import com.example.balehong.ui.navigation.Navigator
import android.text.Editable
import android.text.TextWatcher
class BookFragment : Fragment() {

    private val viewModel: BookViewModel by activityViewModels()
    private val catalog: CatalogViewModel by activityViewModels()

    /** Daftar kamar dari API yang sedang menjadi isi dropdown (indeks dropdown = indeks + 1). */
    private var rooms: List<Room> = emptyList()
    private var _binding: FragmentBookBinding? = null
    private val binding get() = _binding!!

    private var checkInDate: Calendar? = null
    private var checkOutDate: Calendar? = null

    private val dateFormatter =
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Dari Detail Kamar, ID kamar dikirim lewat Intent agar langsung terpilih di dropdown.
        // Hanya dibaca saat pertama dibuat, supaya pilihan pengguna tidak tertimpa setelah rotasi.
        if (savedInstanceState == null) {
            val roomId = requireActivity().intent.getIntExtra(Navigator.EXTRA_ROOM_ID, -1)
            if (roomId != -1) viewModel.selectedRoomId = roomId
        }

        setupRoomTypeDropdown()
        restoreFormData()
        catalog.ensureRoomsLoaded()
        catalog.ensureContactNumberLoaded()

        collectWhenStarted {
            catalog.rooms.collect { state ->
                when (state) {
                    is UiState.Success -> {
                        rooms = state.data
                        setupRoomTypeDropdown()
                    }
                    is UiState.Error -> Toast.makeText(
                        requireContext(), state.message, Toast.LENGTH_LONG
                    ).show()
                    UiState.Loading -> Unit
                }
            }
        }
        setupDatePickers()
        setupSubmitButton()
        setupFormListeners()
    }

    private fun setupRoomTypeDropdown() {
        val roomTypes = listOf("Pilih tipe kamar") + rooms.map { it.name }

        val adapter = object : ArrayAdapter<String>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            roomTypes
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                return createSpinnerTextView(position)
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val textView = createSpinnerTextView(position)

                textView.setPadding(12, 12, 12, 12)

                if (position == 0) {
                    textView.setTextColor(Color.GRAY)
                }

                return textView
            }

            override fun isEnabled(position: Int): Boolean {
                return position != 0
            }

            private fun createSpinnerTextView(position: Int): TextView {
                return TextView(requireContext()).apply {
                    text = roomTypes[position]
                    textSize = 14f
                    typeface = resources.getFont(R.font.jost_light)
                    setTextColor(
                        if (position == 0) {
                            Color.parseColor("#A9A9A9")
                        } else {
                            Color.parseColor("#29332E")
                        }
                    )
                    gravity = Gravity.CENTER_VERTICAL
                }
            }
        }

        binding.spinnerRoomType.adapter = adapter

        // Pulihkan pilihan SEBELUM listener dipasang agar pilihan tidak tertimpa posisi 0.
        val selectedIndex = rooms.indexOfFirst { it.id == viewModel.selectedRoomId }
        binding.spinnerRoomType.setSelection(if (selectedIndex >= 0) selectedIndex + 1 else 0, false)

        binding.spinnerRoomType.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.selectedRoomId = rooms.getOrNull(position - 1)?.id
                }

                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
    }

    private fun setupDatePickers() {
        binding.fieldCheckIn.setOnClickListener {
            showDatePicker(isCheckIn = true)
        }

        binding.fieldCheckOut.setOnClickListener {
            showDatePicker(isCheckIn = false)
        }
    }

    private fun showDatePicker(isCheckIn: Boolean) {
        val initialDate = if (isCheckIn) {
            checkInDate ?: Calendar.getInstance()
        } else {
            checkOutDate ?: Calendar.getInstance()
        }

        val year = initialDate.get(Calendar.YEAR)
        val month = initialDate.get(Calendar.MONTH)
        val day = initialDate.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->

                val selectedDate = Calendar.getInstance().apply {
                    set(selectedYear, selectedMonth, selectedDay, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (isCheckIn) {
                    if (checkOutDate != null &&
                        selectedDate.after(checkOutDate)
                    ) {
                        Toast.makeText(
                            requireContext(),
                            "Check-in tidak boleh setelah check-out",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@DatePickerDialog
                    }

                    checkInDate = selectedDate
                    viewModel.checkInDate =
                        dateFormatter.format(selectedDate.time)
                    binding.textCheckIn.text =
                        dateFormatter.format(selectedDate.time)

                } else {
                    if (checkInDate != null &&
                        selectedDate.before(checkInDate)
                    ) {
                        Toast.makeText(
                            requireContext(),
                            "Check-out tidak boleh sebelum check-in",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@DatePickerDialog
                    }

                    checkOutDate = selectedDate
                    viewModel.checkOutDate =
                        dateFormatter.format(selectedDate.time)
                    binding.textCheckOut.text =
                        dateFormatter.format(selectedDate.time)
                }
            },
            year,
            month,
            day
        )

        datePicker.datePicker.minDate = if (isCheckIn) {
            System.currentTimeMillis()
        } else {
            checkInDate?.timeInMillis ?: System.currentTimeMillis()
        }

        datePicker.show()
    }

    private fun setupSubmitButton() {
        binding.btnSubmitBooking.setOnClickListener {
            submitBooking()
        }
    }

    private fun submitBooking() {
        // Mengambil data formulir
        val name = binding.inputBookingName.text
            .toString()
            .trim()

        val selectedRoomType =
            binding.spinnerRoomType.selectedItemPosition

        val roomType = rooms.getOrNull(selectedRoomType - 1)?.name

        val checkIn = checkInDate?.let {
            dateFormatter.format(it.time)
        }

        val checkOut = checkOutDate?.let {
            dateFormatter.format(it.time)
        }

        val additionalQuestion = binding.inputBookingQuestion.text
            .toString()
            .trim()

        // Validasi nama
        if (name.isEmpty()) {
            binding.inputBookingName.error = "Nama wajib diisi"
            binding.inputBookingName.requestFocus()
            return
        }

        // Nomor WhatsApp pengelola berasal dari profil brand di backend.
        val whatsappNumber = catalog.contactNumber.value
        if (whatsappNumber == null) {
            catalog.loadContactNumber()
            Toast.makeText(
                requireContext(),
                "Nomor WhatsApp pengelola belum tersedia. Periksa koneksi lalu coba lagi.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Menyusun pesan WhatsApp
        val message = buildString {
            appendLine("Halo, Bale Hong!")
            appendLine()
            appendLine("Saya ingin mengajukan reservasi dengan informasi berikut:")
            appendLine()
            appendLine("Nama: $name")

            roomType?.let {
                appendLine("Tipe Kamar: $it")
            }

            checkIn?.let {
                appendLine("Check-in: $it")
            }

            checkOut?.let {
                appendLine("Check-out: $it")
            }

            if (additionalQuestion.isNotEmpty()) {
                appendLine()
                appendLine("Pertanyaan Tambahan:")
                appendLine(additionalQuestion)
            }

            appendLine()
            append("Terima kasih.")
        }

        // Encode pesan agar aman digunakan dalam URL
        val encodedMessage = URLEncoder.encode(
            message,
            StandardCharsets.UTF_8.toString()
        )

        // Membuka WhatsApp
        val whatsappUrl =
            "https://wa.me/$whatsappNumber?text=$encodedMessage"

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(whatsappUrl)
        )

        try {
            startActivity(intent)
        } catch (e: android.content.ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                "Tidak dapat membuka aplikasi atau browser untuk WhatsApp.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun restoreFormData() {
        binding.inputBookingName.setText(viewModel.name)

        binding.textCheckIn.text =
            viewModel.checkInDate.ifEmpty { "Pilih tanggal" }

        binding.textCheckOut.text =
            viewModel.checkOutDate.ifEmpty { "Pilih tanggal" }

        binding.inputBookingQuestion.setText(
            viewModel.additionalQuestion
        )

        checkInDate = parseDate(viewModel.checkInDate)
        checkOutDate = parseDate(viewModel.checkOutDate)
    }

    private fun parseDate(date: String): Calendar? {
        if (date.isEmpty()) return null

        val parsedDate = dateFormatter.parse(date) ?: return null

        return Calendar.getInstance().apply {
            time = parsedDate
        }
    }

    private fun saveFormData() {
        viewModel.name =
            binding.inputBookingName.text.toString()

        viewModel.selectedRoomId =
            rooms.getOrNull(binding.spinnerRoomType.selectedItemPosition - 1)?.id

        viewModel.checkInDate =
            checkInDate?.let { dateFormatter.format(it.time) } ?: ""

        viewModel.checkOutDate =
            checkOutDate?.let { dateFormatter.format(it.time) } ?: ""

        viewModel.additionalQuestion =
            binding.inputBookingQuestion.text.toString()
    }

    private fun setupFormListeners() {

        binding.inputBookingName.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?, start: Int, before: Int, count: Int
                ) {
                    viewModel.name = s.toString()
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

        binding.inputBookingQuestion.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?, start: Int, before: Int, count: Int
                ) {
                    viewModel.additionalQuestion = s.toString()
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

    }

}