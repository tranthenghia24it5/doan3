package com.pro.foodorder.activity

import android.os.Bundle
import android.widget.Toast
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.pro.foodorder.R
import com.pro.foodorder.constant.Constant
import com.pro.foodorder.constant.GlobalFunction.gotoMainActivity
import com.pro.foodorder.databinding.ActivitySignUpBinding
import com.pro.foodorder.model.User
import com.pro.foodorder.prefs.DataStoreManager
import com.pro.foodorder.utils.StringUtil.isEmpty
import com.pro.foodorder.utils.StringUtil.isValidEmail

class SignUpActivity : BaseActivity() {

    private var mActivitySignUpBinding: ActivitySignUpBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mActivitySignUpBinding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(mActivitySignUpBinding!!.root)

        // Đã xóa dòng setChecked cho rdbUser vì giao diện không còn chứa nút này
        // Đã xóa dòng imgBack.setOnClickListener vì giao diện mới đã bỏ nút Back độc lập

        mActivitySignUpBinding!!.layoutSignIn.setOnClickListener { finish() }
        mActivitySignUpBinding!!.btnSignUp.setOnClickListener { onClickValidateSignUp() }
    }

    private fun onClickValidateSignUp() {
        val strEmail = mActivitySignUpBinding!!.edtEmail.text.toString().trim { it <= ' ' }
        val strPassword = mActivitySignUpBinding!!.edtPassword.text.toString().trim { it <= ' ' }

        // 1. Kiểm tra các điều kiện nhập liệu cơ bản
        if (isEmpty(strEmail)) {
            Toast.makeText(this@SignUpActivity, getString(R.string.msg_email_require), Toast.LENGTH_SHORT).show()
        } else if (isEmpty(strPassword)) {
            Toast.makeText(this@SignUpActivity, getString(R.string.msg_password_require), Toast.LENGTH_SHORT).show()
        } else if (!isValidEmail(strEmail)) {
            Toast.makeText(this@SignUpActivity, getString(R.string.msg_email_invalid), Toast.LENGTH_SHORT).show()
        } else {
            // 2. Hợp lệ hoàn toàn -> Tiến hành đăng ký luôn
            // Hệ thống sẽ tự động check email đuôi admin hay user ở hàm signUpUser bên dưới
            signUpUser(strEmail, strPassword)
        }
    }

    private fun signUpUser(email: String, password: String) {
        showProgressDialog(true)
        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task: Task<AuthResult?> ->
                showProgressDialog(false)
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    if (user != null) {
                        val userObject = User(user.email, password)

                        // Tự động phân quyền thông minh:
                        // Nếu email chứa định dạng admin (Ví dụ: @admin.com), gán quyền Admin là true
                        if (user.email != null && user.email!!.contains(Constant.ADMIN_EMAIL_FORMAT)) {
                            userObject.isAdmin = true
                        }

                        DataStoreManager.user = userObject
                        gotoMainActivity(this)
                        finishAffinity()
                    }
                } else {
                    Toast.makeText(this@SignUpActivity, getString(R.string.msg_sign_up_error),
                        Toast.LENGTH_SHORT).show()
                }
            }
    }
}