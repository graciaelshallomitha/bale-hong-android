package com.example.balehong.ui.rooms

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity
import com.example.balehong.ui.base.Tab


/** Activity 2: daftar kamar (tab Rooms). */
class RoomsActivity : BaseActivity() {
    override val activeTab: Tab? = Tab.ROOMS

    override fun createFragment(): Fragment = RoomsFragment()
}