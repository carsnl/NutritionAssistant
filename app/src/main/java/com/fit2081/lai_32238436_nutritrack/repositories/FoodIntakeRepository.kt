package com.fit2081.lai_32238436_nutritrack.repositories

import android.content.Context
import com.fit2081.lai_32238436_nutritrack.daos.FoodIntakeDao
import com.fit2081.lai_32238436_nutritrack.database.NutricoachDatabase
import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake
import com.fit2081.lai_32238436_nutritrack.network.ResponseModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

class FoodIntakeRepository(context: Context) {
    private val dao = NutricoachDatabase.getDatabase(context).foodIntakeDao()

    suspend fun insert(foodIntake: FoodIntake) {
        withContext(Dispatchers.IO) {
            dao.insertFoodIntake(foodIntake)
        }
    }

    suspend fun update(foodIntake: FoodIntake) {
        withContext(Dispatchers.IO) {
            dao.updateFoodIntake(foodIntake)
        }
    }

    fun getByUserId(userId: String): Flow<FoodIntake?> {
        return dao.getFoodIntakeByUserId(userId)
    }
}