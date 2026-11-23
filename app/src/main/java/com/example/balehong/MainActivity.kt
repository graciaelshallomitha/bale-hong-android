package com.example.balehong

import android.view.View
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ImageView
import android.content.res.ColorStateList

import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager

import com.example.balehong.ui.book.BookFragment
import com.example.balehong.ui.book.BookViewModel
import com.example.balehong.ui.detail.RoomDetailFragment
import com.example.balehong.ui.favorite.FavoriteFragment
import com.example.balehong.ui.home.HomeFragment
import com.example.balehong.ui.rooms.RoomsFragment
import com.example.balehong.ui.review.ReviewFragment
import com.example.balehong.ui.review.AddReviewFragment

class MainActivity : AppCompatActivity() {

    private val bookViewModel: BookViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Bottom Navigation
        findViewById<LinearLayout>(R.id.nav_home)
            .setOnClickListener { openHomePage() }

        findViewById<LinearLayout>(R.id.nav_rooms)
            .setOnClickListener { openRoomsPage() }

        findViewById<LinearLayout>(R.id.nav_review)
            .setOnClickListener { openReviewPage() }

        findViewById<LinearLayout>(R.id.nav_book)
            .setOnClickListener { openBookPage() }

        // Halaman awal aplikasi
        if (savedInstanceState == null) {
            openHomePage()
        }

        supportFragmentManager.addOnBackStackChangedListener {
            updateBottomNavigationVisibility()
        }
    }

    // =========================
    // ROOT NAVIGATION
    // =========================

    fun openHomePage() {
        showRootFragment(HomeFragment(), "home")
    }

    fun openRoomsPage() {
        showRootFragment(RoomsFragment(), "rooms")
    }

    fun openFavoritePage() {
        showRootFragment(FavoriteFragment(), "favorite")
    }

    fun openReviewPage() {
        showRootFragment(ReviewFragment(), "review")
    }

    /** Bila roomId diberikan (mis. dari Detail Kamar), kamar itu langsung terpilih di formulir. */
    fun openBookPage(roomId: Int? = null) {
        if (roomId != null) bookViewModel.selectedRoomId = roomId
        showRootFragment(BookFragment(), "book")
    }

    // =========================
    // DETAIL NAVIGATION
    // =========================

    fun openRoomDetail(roomId: Int) {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                RoomDetailFragment.newInstance(roomId)
            )
            .addToBackStack("room_detail")
            .commit()

        findViewById<View>(R.id.nav_home).post {
            updateBottomNavigationVisibility()
        }
    }

    fun openAddReviewPage() {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                AddReviewFragment()
            )
            .addToBackStack("add_review")
            .commit()
    }

    // =========================
    // FRAGMENT MANAGEMENT
    // =========================

    private fun showRootFragment(
        fragment: Fragment,
        destination: String
    ) {
        supportFragmentManager.popBackStack(
            null,
            FragmentManager.POP_BACK_STACK_INCLUSIVE
        )

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()

        updateNavigationState(destination)
    }

    // =========================
    // BOTTOM NAVIGATION STATE
    // =========================

    private fun updateNavigationState(destination: String) {

        val navIds = listOf(
            R.id.nav_home,
            R.id.nav_rooms,
            R.id.nav_review,
            R.id.nav_book
        )

        val destinations = listOf(
            "home",
            "rooms",
            "review",
            "book"
        )

        navIds.forEachIndexed { index, id ->

            val nav = findViewById<LinearLayout>(id)
            val active = destinations[index] == destination

            val color = getColor(
                if (active) R.color.gold
                else R.color.white
            )

            for (i in 0 until nav.childCount) {
                val child = nav.getChildAt(i)

                when (child) {
                    is TextView -> {
                        child.setTextColor(color)
                    }

                    is ImageView -> {
                        ImageViewCompat.setImageTintList(
                            child,
                            ColorStateList.valueOf(color)
                        )
                    }
                }
            }
        }
    }

    // =========================
    // BOTTOM NAVIGATION VISIBILITY
    // =========================

    private fun updateBottomNavigationVisibility() {

        val isDetailPage =
            supportFragmentManager.findFragmentById(
                R.id.fragment_container
            ) is RoomDetailFragment

        val navHome = findViewById<LinearLayout>(R.id.nav_home)

        // Container yang menaungi semua item bottom navigation
        val bottomNavigation = navHome.parent as? View

        bottomNavigation?.visibility = if (isDetailPage) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }
}