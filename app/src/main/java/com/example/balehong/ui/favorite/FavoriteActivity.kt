package com.example.balehong.ui.favorite

import androidx.fragment.app.Fragment
import com.example.balehong.ui.base.BaseActivity



/** Activity 5: kamar favorit (dibuka dari shortcut Home; bukan salah satu tab). */
class FavoriteActivity : BaseActivity() {


    override fun createFragment(): Fragment = FavoriteFragment()
}
