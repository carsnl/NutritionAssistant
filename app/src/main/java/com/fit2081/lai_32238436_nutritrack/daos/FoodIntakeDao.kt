package com.fit2081.lai_32238436_nutritrack.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.fit2081.lai_32238436_nutritrack.entities.FoodIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodIntakeDao {
    @Insert
    suspend fun insertFoodIntake(foodIntake: FoodIntake)

    @Update
    suspend fun updateFoodIntake(foodIntake: FoodIntake)

    @Query("SELECT * FROM food_intake WHERE userId = :userId LIMIT 1")
    fun getFoodIntakeByUserId(userId: String): Flow<FoodIntake?>

    @Query("DELETE FROM food_intake WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)
}