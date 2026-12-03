package com.example.balehong.ui.navigation

import android.content.Context
import android.content.Intent
import com.example.balehong.MainActivity
import com.example.balehong.ui.base.Tab
import com.example.balehong.ui.book.BookActivity
import com.example.balehong.ui.detail.RoomDetailActivity
import com.example.balehong.ui.favorite.FavoriteActivity
import com.example.balehong.ui.review.AddReviewActivity
import com.example.balehong.ui.review.ReviewActivity
import com.example.balehong.ui.rooms.RoomsActivity

/** Satu tempat untuk seluruh perpindahan antar-Activity, agar Fragment tidak tahu kelas Activity tujuan. */
object Navigator {

    const val EXTRA_ROOM_ID = "extra_room_id"

    /** Intent untuk berpindah ke sebuah tab (dipakai bottom navigation dan shortcut Home). */
    fun intentFor(context: Context, tab: Tab): Intent {
        val target = when (tab) {
            Tab.HOME -> MainActivity::class.java
            Tab.ROOMS -> RoomsActivity::class.java
            Tab.REVIEW -> ReviewActivity::class.java
            Tab.BOOK -> BookActivity::class.java
        }
        return Intent(context, target).addFlags(
            Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        )
    }

    fun openTab(context: Context, tab: Tab) {
        context.startActivity(intentFor(context, tab))
    }

    fun openFavorite(context: Context) {
        context.startActivity(Intent(context, FavoriteActivity::class.java))
    }

    fun openRoomDetail(context: Context, roomId: Int) {
        context.startActivity(
            Intent(context, RoomDetailActivity::class.java).putExtra(EXTRA_ROOM_ID, roomId)
        )
    }

    /** Bila roomId diberikan (mis. dari Detail Kamar), kamar itu langsung terpilih di formulir. */
    fun openBook(context: Context, roomId: Int? = null) {
        val intent = Intent(context, BookActivity::class.java)
        if (roomId != null) intent.putExtra(EXTRA_ROOM_ID, roomId)
        context.startActivity(intent)
    }

    /** Dibuka dengan startActivityForResult agar halaman Review tahu kapan harus memuat ulang. */
    fun addReviewIntent(context: Context): Intent =
        Intent(context, AddReviewActivity::class.java)
}
