package com.example.balehong

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity
import com.example.balehong.ui.base.Tab
import com.example.balehong.ui.home.HomeFragment

/** Activity 1: Home (halaman awal aplikasi). */
class MainActivity : BaseActivity() {

    override val activeTab: Tab? = Tab.HOME

    override fun createFragment(): Fragment = HomeFragment()
}
