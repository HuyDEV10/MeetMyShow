// viewmodel/RegisterViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class RegisterViewModel : ViewModel() {

    // Chỉ giữ state UI (isValidPassword, isValidConPassword)
    // Logic validate giữ nguyên ở Activity vì nó là UI logic thuần túy

    private val _navigateToOtp = MutableLiveData<Map<String, String>?>()
    val navigateToOtp: LiveData<Map<String, String>?> = _navigateToOtp

    fun onValidationPassed(email: String, username: String, phone: String) {
        _navigateToOtp.value = mapOf(
            "email" to email,
            "username" to username,
            "phone_no" to phone
        )
    }

    fun onNavigationDone() {
        _navigateToOtp.value = null
    }
}