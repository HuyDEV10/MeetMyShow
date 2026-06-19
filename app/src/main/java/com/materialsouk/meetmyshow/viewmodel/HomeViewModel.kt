// viewmodel/HomeViewModel.kt
package com.materialsouk.meetmyshow.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.materialsouk.meetmyshow.models.MoviesItem
import com.materialsouk.meetmyshow.repository.MovieRepository

class HomeViewModel : ViewModel() {

    private val repository = MovieRepository()

    private val _movies = MutableLiveData<List<MoviesItem>>()
    val movies: LiveData<List<MoviesItem>> = _movies

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadMovies() {
        _isLoading.value = true
        repository.getMovies(
            onSuccess = { list ->
                _isLoading.value = false
                _movies.value = list
            },
            onError = { msg ->
                _isLoading.value = false
                _errorMessage.value = msg
            }
        )
    }
}