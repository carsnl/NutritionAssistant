package com.fit2081.lai_32238436_nutritrack.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.lai_32238436_nutritrack.states.FoodIntakeState
import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake
import com.fit2081.lai_32238436_nutritrack.repositories.FoodIntakeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FoodIntakeViewModel(context: Context) : ViewModel() {
    private val repository: FoodIntakeRepository = FoodIntakeRepository(context)

    // All states observable by views
    // Food intake for patient
    private val _foodIntake = MutableStateFlow<FoodIntake?>(null)
    val foodIntake: StateFlow<FoodIntake?> = _foodIntake.asStateFlow()
    private val _foodIntakeState: MutableStateFlow<FoodIntakeState> = MutableStateFlow(FoodIntakeState.Initial)
    val foodIntakeState: StateFlow<FoodIntakeState> = _foodIntakeState.asStateFlow()

    fun insertFoodIntake(foodIntake: FoodIntake) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insert(foodIntake)
        }
    }

    fun updateFoodIntake(foodIntake: FoodIntake) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.update(foodIntake)
        }
    }

    fun getFoodIntakeByUserId(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.getByUserId(userId)
            res.collect {
                _foodIntake.value = it
            }
        }
    }

    class FoodIntakeViewModelFactory(context : Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FoodIntakeViewModel(context) as T
    }
}