package com.example.balehong

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.balehong.ui.book.BookFragment
import com.example.balehong.ui.detail.RoomDetailFragment
import com.example.balehong.ui.favorite.FavoriteFragment
import com.example.balehong.ui.home.HomeFragment
import com.example.balehong.ui.rooms.RoomsFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<LinearLayout>(R.id.nav_home)
            .setOnClickListener { openHomePage() }

        findViewById<LinearLayout>(R.id.nav_rooms)
            .setOnClickListener { openRoomsPage() }

        findViewById<LinearLayout>(R.id.nav_review)
            .setOnClickListener {
                Toast.makeText(
                    this,
                    "Halaman Review belum dihubungkan.",
                    Toast.LENGTH_SHORT
                ).show()
            }

        findViewById<LinearLayout>(R.id.nav_book)
            .setOnClickListener { openBookPage() }

        if (savedInstanceState == null) {
            openHomePage()
        }
    }

    fun openHomePage() {
        showRootFragment(HomeFragment(), "home")
    }

    fun openRoomsPage() {
        showRootFragment(RoomsFragment(), "rooms")
    }

    fun openFavoritePage() {
        showRootFragment(FavoriteFragment(), "favorite")
    }

    fun openBookPage() {
        showRootFragment(BookFragment(), "book")
    }

    fun openRoomDetail(roomId: String) {
        supportFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                RoomDetailFragment.newInstance(roomId)
            )
            .addToBackStack("room_detail")
            .commit()
    }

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

            for (i in 0 until nav.childCount) {
                val child = nav.getChildAt(i)

                if (child is TextView) {
                    child.setTextColor(
                        getColor(
                            if (active) R.color.gold
                            else R.color.white
                        )
                    )
                }
            }
        }
    }
}