package com.pro.foodorder.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.firebase.auth.FirebaseAuth
import com.pro.foodorder.R
import com.pro.foodorder.activity.AdminMainActivity
import com.pro.foodorder.activity.ChangePasswordActivity
import com.pro.foodorder.activity.MainActivity
import com.pro.foodorder.activity.OrderHistoryActivity
import com.pro.foodorder.activity.SignInActivity
import com.pro.foodorder.constant.GlobalFunction.startActivity
import com.pro.foodorder.databinding.FragmentAccountBinding
import com.pro.foodorder.prefs.DataStoreManager.Companion.user

class AccountFragment : BaseFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val fragmentAccountBinding = FragmentAccountBinding.inflate(inflater, container, false)
        fragmentAccountBinding.tvEmail.text = user?.email
        fragmentAccountBinding.layoutSignOut.setOnClickListener { onClickSignOut() }
        fragmentAccountBinding.layoutChangePassword.setOnClickListener { onClickChangePassword() }
        
        // Ẩn lịch sử đơn hàng nếu là Admin (Admin quản lý đơn hàng ở tab riêng)
        if (user != null && user!!.isAdmin) {
            fragmentAccountBinding.layoutOrderHistory.visibility = View.GONE
        } else {
            fragmentAccountBinding.layoutOrderHistory.visibility = View.VISIBLE
            fragmentAccountBinding.layoutOrderHistory.setOnClickListener { onClickOrderHistory() }
        }
        
        return fragmentAccountBinding.root
    }

    override fun initToolbar() {
        if (activity != null) {
            if (activity is MainActivity) {
                (activity as MainActivity).setToolBar(false, getString(R.string.account))
            } else if (activity is AdminMainActivity) {
                (activity as AdminMainActivity).setToolBar(getString(R.string.account))
            }
        }
    }

    private fun onClickOrderHistory() {
        startActivity(requireActivity(), OrderHistoryActivity::class.java)
    }

    private fun onClickChangePassword() {
        startActivity(requireActivity(), ChangePasswordActivity::class.java)
    }

    private fun onClickSignOut() {
        FirebaseAuth.getInstance().signOut()
        user = null
        val intent = android.content.Intent(requireActivity(), SignInActivity::class.java)
        intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        requireActivity().finish()
    }
}