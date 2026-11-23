package com.example.balehong.ui.common

import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.balehong.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Mengumpulkan Flow hanya saat layar terlihat (STARTED) dan berhenti otomatis saat tidak terlihat.
 * Memakai viewLifecycleOwner agar collector ikut mati ketika view fragment dihancurkan.
 */
fun Fragment.collectWhenStarted(block: suspend CoroutineScope.() -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED, block)
    }
}

/** Memuat gambar kamar dari URL dengan placeholder warna brand selama loading / bila gagal. */
fun ImageView.loadRoomImage(url: String?) {
    val placeholder = ColorDrawable(ContextCompat.getColor(context, R.color.bale_green))
    load(url) {
        crossfade(true)
        placeholder(placeholder)
        error(placeholder)
        fallback(placeholder)
    }
}

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
