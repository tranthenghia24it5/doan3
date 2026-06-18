package com.pro.foodorder.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.pro.foodorder.ControllerApplication
import com.pro.foodorder.R
import com.pro.foodorder.activity.AdminMainActivity
import com.pro.foodorder.activity.BaseActivity
import com.pro.foodorder.activity.MainActivity
import com.pro.foodorder.constant.GlobalFunction.hideSoftKeyboard
import com.pro.foodorder.constant.GlobalFunction.showToastMessage
import com.pro.foodorder.databinding.FragmentFeedbackBinding
import com.pro.foodorder.model.Feedback
import com.pro.foodorder.prefs.DataStoreManager.Companion.user
import com.pro.foodorder.utils.StringUtil.isEmpty

class FeedbackFragment : BaseFragment() {

    private var mFragmentFeedbackBinding: FragmentFeedbackBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mFragmentFeedbackBinding = FragmentFeedbackBinding.inflate(inflater, container, false)
        mFragmentFeedbackBinding?.edtEmail?.setText(user?.email ?: "")
        mFragmentFeedbackBinding?.tvSendFeedback?.setOnClickListener { onClickSendFeedback() }
        return mFragmentFeedbackBinding!!.root
    }

    private fun onClickSendFeedback() {
        val currentActivity = activity ?: return

        val strName = mFragmentFeedbackBinding?.edtName?.text.toString()
        val strPhone = mFragmentFeedbackBinding?.edtPhone?.text.toString()
        val strEmail = mFragmentFeedbackBinding?.edtEmail?.text.toString()
        val strComment = mFragmentFeedbackBinding?.edtComment?.text.toString()

        when {
            isEmpty(strName) -> {
                showToastMessage(currentActivity, getString(R.string.name_require))
            }
            isEmpty(strComment) -> {
                showToastMessage(currentActivity, getString(R.string.comment_require))
            }
            else -> {
                if (currentActivity is BaseActivity) {
                    currentActivity.showProgressDialog(true)
                }
                
                val feedback = Feedback(strName, strPhone, strEmail, strComment)
                ControllerApplication[currentActivity].feedbackDatabaseReference
                        .child(System.currentTimeMillis().toString())
                        .setValue(feedback) { _: DatabaseError?, _: DatabaseReference? ->
                            if (currentActivity is BaseActivity) {
                                (currentActivity as BaseActivity).showProgressDialog(false)
                            }
                            sendFeedbackSuccess()
                        }
            }
        }
    }

    private fun sendFeedbackSuccess() {
        val currentActivity = activity ?: return
        hideSoftKeyboard(currentActivity)
        showToastMessage(currentActivity, getString(R.string.send_feedback_success))
        
        mFragmentFeedbackBinding?.edtName?.setText("")
        mFragmentFeedbackBinding?.edtPhone?.setText("")
        mFragmentFeedbackBinding?.edtComment?.setText("")
    }

    override fun initToolbar() {
        val currentActivity = activity ?: return
        if (currentActivity is MainActivity) {
            currentActivity.setToolBar(false, getString(R.string.feedback))
        } else if (currentActivity is AdminMainActivity) {
            currentActivity.setToolBar(getString(R.string.feedback))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mFragmentFeedbackBinding = null
    }
}