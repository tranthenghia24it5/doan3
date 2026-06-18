package com.pro.foodorder.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import com.afollestad.materialdialogs.DialogAction
import com.afollestad.materialdialogs.MaterialDialog
import com.pro.foodorder.R
import com.pro.foodorder.adapter.MainViewPagerAdapter
import com.pro.foodorder.databinding.ActivityMainBinding

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Xử lý nút quay lại (Back)
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showConfirmExitApp()
                }
            })

        // Cấu hình ViewPager2
        val adapter = MainViewPagerAdapter(this)
        binding.viewpager2.adapter = adapter

        // Khóa vuốt màn hình, chỉ cho chuyển tab bằng cách bấm menu dưới
        binding.viewpager2.isUserInputEnabled = false

        // Giữ cả 5 tab trong bộ nhớ để không bị load lại từ đầu khi chuyển tab
        binding.viewpager2.offscreenPageLimit = 5

        // Đặt mặc định chọn Tab Home khi vào App
        binding.bottomNavigation.selectedItemId = R.id.nav_home

        // Xử lý sự kiện khi bấm vào các icon ở Menu dưới
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            item.isChecked = true

            when (item.itemId) {
                R.id.nav_home -> {
                    binding.viewpager2.currentItem = 0
                    true
                }
                R.id.nav_order -> {
                    binding.viewpager2.currentItem = 1
                    true
                }
                R.id.nav_feedback -> {
                    binding.viewpager2.currentItem = 2
                    true
                }
                R.id.nav_contact -> {
                    binding.viewpager2.currentItem = 3
                    true
                }
                R.id.nav_account -> {
                    binding.viewpager2.currentItem = 4
                    true
                }
                else -> false
            }
        }

        // Bấm nút Chat AI
        binding.fabChatAi.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }
    }

    private fun showConfirmExitApp() {
        MaterialDialog.Builder(this)
            .title(getString(R.string.app_name))
            .content(getString(R.string.msg_exit_app))
            .positiveText(getString(R.string.action_ok))
            .onPositive { _: MaterialDialog?, _: DialogAction? ->
                finishAffinity()
            }
            .negativeText(getString(R.string.action_cancel))
            .cancelable(false)
            .show()
    }

    // Hàm quản lý ẩn/hiện Toolbar từ Fragment
    fun setToolBar(isHome: Boolean, title: String?) {
        if (isHome) {
            binding.toolbar.layoutToolbar.visibility = View.GONE
            return
        }
        binding.toolbar.layoutToolbar.visibility = View.VISIBLE
        binding.toolbar.tvTitle.text = title
    }
}