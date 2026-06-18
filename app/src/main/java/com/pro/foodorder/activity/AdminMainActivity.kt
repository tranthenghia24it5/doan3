package com.pro.foodorder.activity

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import com.pro.foodorder.adapter.AdminViewPagerAdapter
import com.afollestad.materialdialogs.DialogAction
import com.afollestad.materialdialogs.MaterialDialog
import com.pro.foodorder.R
import com.pro.foodorder.databinding.ActivityAdminMainBinding

class AdminMainActivity : BaseActivity() {

    private var mActivityAdminMainBinding: ActivityAdminMainBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mActivityAdminMainBinding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(mActivityAdminMainBinding!!.root)

        // Sử dụng OnBackPressedDispatcher
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    showConfirmExitApp()
                }
            })

        // Khóa tính năng vuốt màn hình bằng tay
        mActivityAdminMainBinding!!.viewpager2.isUserInputEnabled = false

        // Thiết lập Adapter cho Admin
        val adminViewPagerAdapter = AdminViewPagerAdapter(this)
        mActivityAdminMainBinding!!.viewpager2.adapter = adminViewPagerAdapter

        // Giữ các tab Admin luôn trong bộ nhớ
        mActivityAdminMainBinding!!.viewpager2.offscreenPageLimit = 4

        // Đặt tab mặc định hiển thị ban đầu là Home
        mActivityAdminMainBinding!!.bottomNavigation.selectedItemId = R.id.nav_home

        // Xử lý sự kiện click menu dưới cho Admin
        mActivityAdminMainBinding!!.bottomNavigation.setOnItemSelectedListener { item ->
            // Ép menu đánh dấu là đã chọn icon đó trên giao diện giao diện
            item.isChecked = true

            when (item.itemId) {
                R.id.nav_home -> {
                    mActivityAdminMainBinding!!.viewpager2.currentItem = 0
                    true
                }
                R.id.nav_feedback -> {
                    mActivityAdminMainBinding!!.viewpager2.currentItem = 1
                    true
                }
                R.id.nav_order -> {
                    // Chuyển tab ViewPager sang vị trí Đơn hàng (Vị trí số 2)
                    mActivityAdminMainBinding!!.viewpager2.currentItem = 2
                    true
                }
                R.id.nav_account -> {
                    mActivityAdminMainBinding!!.viewpager2.currentItem = 3
                    true
                }
                else -> false
            }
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

    fun setToolBar(title: String?) {
        mActivityAdminMainBinding!!.toolbar.layoutToolbar.visibility = View.VISIBLE
        mActivityAdminMainBinding!!.toolbar.tvTitle.text = title
    }

    override fun onDestroy() {
        super.onDestroy()
        mActivityAdminMainBinding = null
    }
}