package com.pro.foodorder.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.pro.foodorder.fragment.AccountFragment
import com.pro.foodorder.fragment.CartFragment
import com.pro.foodorder.fragment.ContactFragment
import com.pro.foodorder.fragment.FeedbackFragment
import com.pro.foodorder.fragment.HomeFragment

class MainViewPagerAdapter(
    fragmentActivity: FragmentActivity
) : FragmentStateAdapter(fragmentActivity) {

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()
            1 -> CartFragment()
            2 -> FeedbackFragment()
            3 -> ContactFragment()
            4 -> AccountFragment()
            else -> HomeFragment()
        }
    }

    override fun getItemCount(): Int {
        return 5
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun containsItem(itemId: Long): Boolean {
        return itemId in 0..4
    }
}