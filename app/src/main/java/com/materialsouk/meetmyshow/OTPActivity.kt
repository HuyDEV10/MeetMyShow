package com.materialsouk.meetmyshow

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.materialsouk.meetmyshow.databinding.ActivityOtpactivityBinding
import com.materialsouk.meetmyshow.viewmodel.OTPViewModel

class OTPActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpactivityBinding
    private lateinit var loadingDialog: Dialog

    // ✅ Đính kèm OTPViewModel
    private val viewModel: OTPViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ✅ Hoàn thiện logic thiết lập binding từ file md mục 6.2
        binding = DataBindingUtil.setContentView(this, R.layout.activity_otpactivity)

        setupLoadingDialog()
        setupUI()
        observeViewModel()

        // ✅ Gửi OTP ngay khi mở màn hình thông qua ViewModel
        val phoneNumber = intent.getStringExtra("phone_no").orEmpty()
        viewModel.sendOtp(phoneNumber, this)
    }

    private fun setupLoadingDialog() {
        loadingDialog = Dialog(this).apply {
            setContentView(R.layout.loading_layout)
            setCancelable(false)
        }
    }

    private fun setupUI() {
        binding.verifyOTPBtn.setOnClickListener {
            val code = binding.edOtp.text.toString().trim()
            if (code.isEmpty()) {
                showToast("Please enter OTP")
            } else {
                verifyOtp(code)
            }
        }
    }

    private fun observeViewModel() {
        // Quan sát trạng thái Loading
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) loadingDialog.show() else loadingDialog.dismiss()
        }

        // Báo lỗi nếu có từ tầng Repository/ViewModel
        viewModel.errorMessage.observe(this) { message ->
            message?.let { showToast(it) }
        }

        // Chuyển sang MainActivity sau khi chuỗi đăng ký (Auth + Firestore) hoàn tất thành công
        viewModel.navigateToMain.observe(this) { shouldNavigate ->
            if (shouldNavigate == true) {
                navigateToMainActivity()
            }
        }

        // Tự động điền mã nếu SMS Broadcast Receiver nhận được code (Credential auto-retrieval)
        viewModel.otpAutoFill.observe(this) { code ->
            code?.let {
                binding.edOtp.setText(it)
                verifyOtp(it)
            }
        }
    }

    private fun verifyOtp(code: String) {
        // ✅ Truyền mã OTP cùng các thông tin đăng ký nhận từ Intent vào ViewModel để xử lý liên hoàn
        viewModel.verifyOtp(
            code = code,
            email = intent.getStringExtra("email").orEmpty(),
            password = intent.getStringExtra("password").orEmpty(),
            username = intent.getStringExtra("username").orEmpty(),
            phone = intent.getStringExtra("phone_no").orEmpty()
        )
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}