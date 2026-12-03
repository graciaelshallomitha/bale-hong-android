package com.example.balehong.ui.detail

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity
import com.example.balehong.ui.navigation.Navigator

/** Activity 6: detail kamar (tanpa bottom navigation). */
class RoomDetailActivity : BaseActivity() {

    override val showBottomNavigation: Boolean = false

    override fun createFragment(): Fragment =
        RoomDetailFragment.newInstance(intent.getIntExtra(Navigator.EXTRA_ROOM_ID, -1))
}
