// viewmodel/SeatingViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.materialsouk.meetmyshow.repository.OrderRepository

class SeatingViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _bookedSeats = MutableLiveData<List<String>>()
    val bookedSeats: LiveData<List<String>> = _bookedSeats

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _ticketSaved = MutableLiveData<Boolean>()
    val ticketSaved: LiveData<Boolean> = _ticketSaved

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun checkBookedSeats(movieName: String, date: String, time: String, cinemaName: String) {
        _isLoading.value = true
        repository.getBookedSeats(movieName, date, time, cinemaName) { seats ->
            _isLoading.value = false
            _bookedSeats.value = seats
        }
    }

    fun saveTicket(data: HashMap<String, Any>, movieName: String) {
        _isLoading.value = true
        repository.saveTicket(
            data, movieName,
            onSuccess = {
                _isLoading.value = false
                _ticketSaved.value = true
            },
            onError = { msg ->
                _isLoading.value = false
                _errorMessage.value = msg
            }
        )
    }
}