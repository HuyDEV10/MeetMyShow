// viewmodel/LoginViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.materialsouk.meetmyshow.repository.AuthRepository

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    // Trạng thái loading
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Kết quả: true = thành công, false + message = lỗi
    private val _loginResult = MutableLiveData<Pair<Boolean, String?>>()
    val loginResult: LiveData<Pair<Boolean, String?>> = _loginResult

    fun signIn(email: String, password: String) {
        _isLoading.value = true
        repository.signIn(email, password) { success, errorMsg ->
            _isLoading.value = false
            _loginResult.value = Pair(success, errorMsg)
        }
    }
}