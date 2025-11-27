package com.fit2081.lai_32238436_nutritrack.repositories

import com.fit2081.lai_32238436_nutritrack.network.APIService
import com.fit2081.lai_32238436_nutritrack.network.ResponseModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FruityRepository {
    private val apiService = APIService.create()

    suspend fun getFruit(fruitName: String): ResponseModel? {
        val res = withContext(Dispatchers.IO) { apiService.getFruit(fruitName) }
        return if (res.isSuccessful) {
            res.body()
        } else {
            null
        }
    }
}