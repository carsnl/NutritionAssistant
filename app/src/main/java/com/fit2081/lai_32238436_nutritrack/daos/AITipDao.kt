package com.fit2081.lai_32238436_nutritrack.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fit2081.lai_32238436_nutritrack.entities.AITip
import kotlinx.coroutines.flow.Flow

@Dao
interface AITipDao {
    @Insert
    suspend fun insertTip(response: AITip)

    @Query("SELECT * FROM ai_tips WHERE userId = :userId ORDER BY id DESC")
    fun getAllTips(userId: String): Flow<List<AITip>>
}