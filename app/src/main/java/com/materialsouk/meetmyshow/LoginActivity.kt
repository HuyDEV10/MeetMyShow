package com.materialsouk.meetmyshow

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.materialsouk.meetmyshow.databinding.ActivityLoginBinding
import com.materialsouk.meetmyshow.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var loadingDialog: Dialog

    // ✅ Sử dụng ViewModel thay cho FirebaseAuth trực tiếp
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)

        setupLoadingDialog()
        setupListeners()
        observeViewModel()
    }

    private fun setupLoadingDialog() {
        loadingDialog = Dialog(this).apply {
            setContentView(R.layout.loading_layout) // Đảm bảo bạn có layout này
            setCancelable(false)
        }
    }

    private fun setupListeners() {
        binding.signInBtn.setOnClickListener {
            val email = binding.edEmailId.text.toString().trim()
            val password = binding.edPassword.text.toString().trim()

            if (validateInputs(email, password)) {
                // ✅ Gọi qua ViewModel thay vì Firebase trực tiếp
                signIn(email, password)
            }
        }

        binding.createAccBtn.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun observeViewModel() {
        // Lắng nghe trạng thái loading để ẩn/hiện Dialog
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) loadingDialog.show() else loadingDialog.dismiss()
        }

        // Lắng nghe kết quả Đăng nhập
        viewModel.loginResult.observe(this) { (success, errorMsg) ->
            if (success) {
                navigateToMainActivity()
            } else {
                showErrorMessage(errorMsg ?: "Authentication failed")
            }
        }
    }

    // Đồng bộ tham số và gọi sang ViewModel theo đúng tài liệu mục 6.1
    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.edEmailId.error = "Email cannot be empty"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.edEmailId.error = "Invalid email format"
            return false
        }
        if (password.isEmpty() || password.length < 6) {
            binding.edPassword.error = "Password must be at least 6 characters"
            return false
        }
        return true
    }

    // ✅ Gọi ViewModel và xóa sạch logic Firebase cũ tại đây
    private fun signIn(email: String, password: String) {
        viewModel.signIn(email, password)
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun showErrorMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}