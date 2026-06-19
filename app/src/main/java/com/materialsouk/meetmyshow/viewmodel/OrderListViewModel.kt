// viewmodel/OrderListViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.materialsouk.meetmyshow.models.OrderItem
import com.materialsouk.meetmyshow.repository.OrderRepository

class OrderListViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _orders = MutableLiveData<List<OrderItem>>()
    val orders: LiveData<List<OrderItem>> = _orders

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadOrders() {
        _isLoading.value = true
        repository.getUserOrders(
            onSuccess = { list ->
                _isLoading.value = false
                _orders.value = list
            },
            onError = {
                _isLoading.value = false
            }
        )
    }
}