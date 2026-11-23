package com.example.balehong.ui.common

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.example.balehong.R

/**
 * Tampilan sederhana untuk kondisi loading / error / kosong di dalam container list.
 * Mengikuti font dan warna yang sudah dipakai desain (Jost + hijau Bale Hong).
 */
object StatusView {

    fun create(
        context: Context,
        message: String,
        onRetry: (() -> Unit)? = null
    ): View {
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, context.dp(24), 0, context.dp(24))
        }

        root.addView(
            TextView(context).apply {
                text = message
                gravity = Gravity.CENTER
                textSize = 14f
                setTextColor(ContextCompat.getColor(context, R.color.bale_green_dark))
                typeface = ResourcesCompat.getFont(context, R.font.jost_regular)
            }
        )

        if (onRetry != null) {
            root.addView(
                TextView(context).apply {
                    text = "Coba lagi"
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                    typeface = ResourcesCompat.getFont(context, R.font.jost_medium)
                    setBackgroundResource(R.drawable.bg_price_active)
                    setPadding(context.dp(20), context.dp(8), context.dp(20), context.dp(8))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { onRetry() }
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = context.dp(12) }
                }
            )
        }

        return root
    }

    /** Mengganti seluruh isi container dengan satu pesan status. */
    fun show(
        container: ViewGroup,
        message: String,
        onRetry: (() -> Unit)? = null
    ) {
        container.removeAllViews()
        container.addView(create(container.context, message, onRetry))
    }
}
