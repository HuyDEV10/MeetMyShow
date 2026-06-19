// viewmodel/OTPViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.materialsouk.meetmyshow.repository.AuthRepository

class OTPViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _navigateToMain = MutableLiveData<Boolean>()
    val navigateToMain: LiveData<Boolean> = _navigateToMain

    private val _otpAutoFill = MutableLiveData<String?>()
    val otpAutoFill: LiveData<String?> = _otpAutoFill

    var verificationId: String? = null

    fun sendOtp(phoneNumber: String, activity: FragmentActivity) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                _otpAutoFill.postValue(credential.smsCode)
                signInWithCredential(credential)
            }
            override fun onVerificationFailed(e: FirebaseException) {
                _errorMessage.postValue(e.message ?: "Phone verification failed")
            }
            override fun onCodeSent(vId: String, token: PhoneAuthProvider.ForceResendingToken) {
                verificationId = vId
            }
        }
        repository.sendOtp(phoneNumber, activity, callbacks)
    }

    fun verifyOtp(code: String, email: String, password: String, username: String, phone: String) {
        val vId = verificationId ?: run {
            _errorMessage.value = "Verification code is invalid"
            return
        }
        _isLoading.value = true
        repository.verifyOtp(vId, code) { success, error ->
            if (success) registerUser(email, password, username, phone)
            else {
                _isLoading.value = false
                _errorMessage.value = error
            }
        }
    }

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        repository.signInWithCredential(credential) { _, _ -> /* auto-fill case */ }
    }

    private fun registerUser(email: String, password: String, username: String, phone: String) {
        repository.createUserWithEmail(email, password) { success, error ->
            if (success) {
                val uid = repository.getCurrentUserId() ?: run {
                    _isLoading.value = false
                    _errorMessage.value = "User ID not available"
                    return@createUserWithEmail
                }
                repository.saveUserToFirestore(uid, username, email, phone) { saved, saveError ->
                    _isLoading.value = false
                    if (saved) _navigateToMain.value = true
                    else _errorMessage.value = saveError
                }
            } else {
                _isLoading.value = false
                _errorMessage.value = error
            }
        }
    }
}