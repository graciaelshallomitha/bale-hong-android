package com.example.balehong.ui.review

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity
import com.example.balehong.ui.base.Tab


/** Activity 3: daftar ulasan (tab Review). */
class ReviewActivity : BaseActivity() {
    override val activeTab: Tab? = Tab.REVIEW

    override fun createFragment(): Fragment = ReviewFragment()
}
