package com.fit2081.lai_32238436_nutritrack.repositories

import android.content.Context
import com.fit2081.lai_32238436_nutritrack.daos.AITipDao
import com.fit2081.lai_32238436_nutritrack.database.NutricoachDatabase
import com.fit2081.lai_32238436_nutritrack.entities.AITip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AITipRepository(context: Context) {
    private val dao = NutricoachDatabase.getDatabase(context).aiTipDao()

    suspend fun insertTip(userId: String, prompt: String, response: String) {
        withContext(Dispatchers.IO) {
            dao.insertTip(AITip(userId = userId, prompt = prompt, response = response))
        }
    }

    fun getAllTips(userId: String) = dao.getAllTips(userId)
}