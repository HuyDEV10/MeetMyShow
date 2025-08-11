package com.materialsouk.meetmyshow

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.materialsouk.meetmyshow.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var loadingDialog: Dialog
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_register)

        // Loading dialog
        loadingDialog = Dialog(this)
        loadingDialog.setContentView(R.layout.loading_layout)
        loadingDialog.window!!.setLayout(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        loadingDialog.setCancelable(false)

        binding.signUpBtn.setOnClickListener {
            if (validateInputs()) {
                registerUser()
            }
        }
    }

    private fun validateInputs(): Boolean {
        val username = binding.edUserName.text.toString().trim()
        val email = binding.edEmailId.text.toString().trim()
        val phone = binding.edPhoneNum.text.toString().trim()
        val password = binding.edPassword.text.toString().trim()
        val confirmPassword = binding.edConPassword.text.toString().trim()

        when {
            username.isEmpty() -> {
                binding.edUserName.error = "Required"
                return false
            }
            email.isEmpty() -> {
                binding.edEmailId.error = "Required"
                return false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.edEmailId.error = "Enter valid e-mail!"
                return false
            }
            phone.isEmpty() -> {
                binding.edPhoneNum.error = "Required"
                return false
            }
            !validPhoneNo(phone) -> {
                binding.edPhoneNum.error = "Enter valid phone number!"
                return false
            }
            password.isEmpty() -> {
                binding.txtPasswordL.error = "Required"
                return false
            }
            password.length < 8 -> {
                binding.txtPasswordL.error = "Password must be at least 8 characters!"
                return false
            }
            confirmPassword.isEmpty() -> {
                binding.txtConPasswordL.error = "Required"
                return false
            }
            confirmPassword != password -> {
                binding.txtConPasswordL.error = "Passwords do not match!"
                return false
            }
            else -> {
                binding.txtPasswordL.error = null
                binding.txtConPasswordL.error = null
                return true
            }
        }
    }

    private fun registerUser() {
        val email = binding.edEmailId.text.toString().trim()
        val password = binding.edPassword.text.toString().trim()
        val username = binding.edUserName.text.toString().trim()
        val phone = binding.edPhoneNum.text.toString().trim()

        loadingDialog.show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser!!.uid
                    val userMap = hashMapOf(
                        "id" to userId,
                        "username" to username,
                        "email_id" to email,
                        "phone_no" to phone
                    )

                    // Lưu vào Firestore
                    db.collection("Users").document(userId)
                        .set(userMap)
                        .addOnSuccessListener {
                            sendEmailVerification()
                        }
                        .addOnFailureListener { e ->
                            loadingDialog.dismiss()
                            Toast.makeText(this, e.localizedMessage, Toast.LENGTH_SHORT).show()
                        }
                } else {
                    loadingDialog.dismiss()
                    Toast.makeText(this, task.exception?.localizedMessage ?: "Error", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun sendEmailVerification() {
        auth.currentUser?.sendEmailVerification()
            ?.addOnCompleteListener { task ->
                loadingDialog.dismiss()
                if (task.isSuccessful) {
                    Toast.makeText(this, "Verification email sent. Please check your inbox.", Toast.LENGTH_LONG).show()
                    auth.signOut()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Failed to send verification email.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun validPhoneNo(phoneNo: String): Boolean {
        val regex = Regex("^(03|05|07|08|09)\\d{8}$") // Số Việt Nam
        return phoneNo.matches(regex)
    }
}
