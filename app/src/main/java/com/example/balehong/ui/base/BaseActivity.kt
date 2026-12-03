package com.example.balehong.ui.base

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import com.example.balehong.R
import com.example.balehong.ui.navigation.Navigator

/** Empat tab pada bottom navigation. */
enum class Tab { HOME, ROOMS, REVIEW, BOOK }

/**
 * Kerangka bersama semua layar: wadah Fragment + bottom navigation.
 * Setiap layar adalah Activity tersendiri yang hanya menentukan Fragment-nya
 * dan tab mana yang aktif.
 */
abstract class BaseActivity : AppCompatActivity() {

    /** Fragment isi layar ini. */
    protected abstract fun createFragment(): Fragment

    /** Tab yang disorot pada bottom navigation; null bila layar ini bukan salah satu tab. */
    protected open val activeTab: Tab? = null

    /** Layar form dan detail menyembunyikan bottom navigation. */
    protected open val showBottomNavigation: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupBottomNavigation()

        // Saat Activity dibuat ulang (rotasi), Fragment dipulihkan otomatis oleh sistem.
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, createFragment())
                .commit()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNavigation = findViewById<View>(R.id.bottom_navigation)

        if (!showBottomNavigation) {
            bottomNavigation.visibility = View.GONE
            return
        }

        bindTab(R.id.nav_home, Tab.HOME)
        bindTab(R.id.nav_rooms, Tab.ROOMS)
        bindTab(R.id.nav_review, Tab.REVIEW)
        bindTab(R.id.nav_book, Tab.BOOK)
    }

    private fun bindTab(navId: Int, tab: Tab) {
        val nav = findViewById<LinearLayout>(navId)
        val active = tab == activeTab

        val color = getColor(if (active) R.color.gold else R.color.white)
        for (i in 0 until nav.childCount) {
            when (val child = nav.getChildAt(i)) {
                is TextView -> child.setTextColor(color)
                is ImageView -> ImageViewCompat.setImageTintList(child, ColorStateList.valueOf(color))
            }
        }

        nav.setOnClickListener { switchTab(tab) }
    }

    private fun switchTab(tab: Tab) {
        if (tab == activeTab) return

        // CLEAR_TOP + SINGLE_TOP: bila tujuan sudah ada di back stack, layar di atasnya
        // ditutup dan instance lama dipakai ulang, sehingga back stack tidak menumpuk.
        startActivity(Navigator.intentFor(this, tab))

        // Home selalu berada di dasar back stack, jadi tidak ditutup.
        if (activeTab != Tab.HOME) finish()

        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
