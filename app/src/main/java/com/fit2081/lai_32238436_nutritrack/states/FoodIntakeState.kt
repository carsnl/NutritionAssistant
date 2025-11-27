package com.fit2081.lai_32238436_nutritrack.states

import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake

// Legal states of all food intake
sealed interface FoodIntakeState {
    object Initial: FoodIntakeState
    object Loading: FoodIntakeState
    data class Success(val foodIntake: FoodIntake): FoodIntakeState
    data class Error(val errorMessage: String): FoodIntakeState
}