package com.example.balehong.ui.review

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity



/** Activity 7: form tambah ulasan (tanpa bottom navigation). */
class AddReviewActivity : BaseActivity() {

    override val showBottomNavigation: Boolean = false
    override fun createFragment(): Fragment = AddReviewFragment()
}
