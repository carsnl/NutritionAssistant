package com.fit2081.lai_32238436_nutritrack.viewmodels

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.lai_32238436_nutritrack.network.ResponseModel
import com.fit2081.lai_32238436_nutritrack.repositories.FruityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// View model for Fruity Vice API
class FruityViewModel() : ViewModel() {
    private val repository: FruityRepository = FruityRepository()

    // All states observable by views
    // The fruit user provided
    private val _fruit = MutableStateFlow<ResponseModel?>(null)
    val fruit: StateFlow<ResponseModel?> = _fruit
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    fun getFruit(fruitName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _fruit.value = repository.getFruit(fruitName)
            if (_fruit.value == null) {
                _isError.value = true
            } else {
                _isError.value = false
            }
            _isLoading.value = false
        }
    }

    class FruityViewModelFactory() : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FruityViewModel() as T
    }
}