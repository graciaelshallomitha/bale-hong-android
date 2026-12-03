package com.example.balehong.ui.book

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity
import com.example.balehong.ui.base.Tab


/** Activity 4: formulir reservasi (tab Book). */
class BookActivity : BaseActivity() {
    override val activeTab: Tab? = Tab.BOOK

    override fun createFragment(): Fragment = BookFragment()
}
