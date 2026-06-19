// viewmodel/ProfileViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.materialsouk.meetmyshow.repository.UserRepository

class ProfileViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _userData = MutableLiveData<Map<String, Any>?>()
    val userData: LiveData<Map<String, Any>?> = _userData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _notLoggedIn = MutableLiveData<Boolean>()
    val notLoggedIn: LiveData<Boolean> = _notLoggedIn

    fun loadProfile() {
        _isLoading.value = true
        repository.getUserProfile(
            onSuccess = { data ->
                _isLoading.value = false
                _userData.value = data
            },
            onError = { msg ->
                _isLoading.value = false
                _errorMessage.value = msg
            },
            onNotLoggedIn = {
                _isLoading.value = false
                _notLoggedIn.value = true
            }
        )
    }
}